package com.echo;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.echo.ai.Enemy;
import com.echo.ai.EnemyManager;
import com.echo.ai.ListenerEnemy;
import com.echo.ai.StalkerEnemy;
import com.echo.entities.Player;
import com.echo.graphics.EchoVision;
import com.echo.items.Inventory;
import com.echo.world.Tile;
import com.echo.world.TileType;
import com.echo.world.World;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/**
 * One test per bug reproduced against 2.5.0 before fixing it in 3.0.0.
 */
public class RegressionTest {

    private static World openWorld(int w, int h) {
        World world = new World(w, h);
        for (int y = 0; y < h; y++)
            for (int x = 0; x < w; x++) world.get(x, y).type = TileType.FLOOR;
        return world;
    }

    @Test
    @DisplayName("Listener never hunts toward (0,0) on a mid-strength sound")
    void listenerNoCornerRush() {
        World w = openWorld(40, 40);
        EchoVision v = new EchoVision(w);
        ListenerEnemy e = new ListenerEnemy(w, 320, 320, new Random(7));
        EnemyManager m = new EnemyManager(w);
        m.add(e);
        Player p = new Player();
        p.pos.set(320, 320);
        // strength ~0.42: above the old hunt threshold, below the old locate one
        v.emit(EchoVision.PulseKind.WHISTLE, 410, 320);
        m.update(0.016f, p, v);
        v.emit(EchoVision.PulseKind.WHISTLE, 410, 320);
        m.update(0.016f, p, v);
        assertEquals(Enemy.State.HUNTING, e.state);
        assertTrue(e.vel.x > 0, "must rush the heard position (east), not (0,0): vel=" + e.vel);
    }

    @Test
    @DisplayName("Stalker strikes the heard position, not the live player")
    void stalkerNoTelepathy() {
        World w = openWorld(60, 60);
        EchoVision v = new EchoVision(w);
        StalkerEnemy s = new StalkerEnemy(w, 480, 480, new Random(3));
        EnemyManager m = new EnemyManager(w);
        m.add(s);
        Player p = new Player();
        p.pos.set(560, 480);
        v.emit(EchoVision.PulseKind.SCREAM, 560, 480);
        for (int i = 0; i < 60 * 10 && s.state != Enemy.State.HUNTING; i++) {
            m.update(1 / 60f, p, v);
        }
        assertEquals(Enemy.State.HUNTING, s.state);
        Vector2 before = new Vector2(s.pos);
        p.pos.set(80, 880); // silent teleport far away
        for (int i = 0; i < 30; i++) m.update(1 / 60f, p, v);
        float towardHeard = s.pos.dst(560, 480);
        float towardPlayer = s.pos.dst(80, 880);
        assertTrue(s.pos.dst(before) > 5f, "stalker lunged");
        assertTrue(towardHeard < before.dst(560, 480) + 30f,
                "lunge stays around the heard position");
        assertTrue(towardPlayer > 550f, "did not chase the teleported player");
        assertEquals(100f, p.health, 0.001f, "no contact, no damage");
    }

    @Test
    @DisplayName("Walls muffle hearing: snap through a solid wall is ignored")
    void wallsMuffleHearing() {
        World w = openWorld(40, 40);
        for (int y = 0; y < 40; y++) w.get(20, y).type = TileType.WALL;
        EchoVision v = new EchoVision(w);
        ListenerEnemy e = new ListenerEnemy(w, 16 * 18, 320, new Random(1));
        EnemyManager m = new EnemyManager(w);
        m.add(e);
        Player p = new Player();
        p.pos.set(16 * 22, 320);
        v.emit(EchoVision.PulseKind.FINGER_SNAP, 16 * 22, 320);
        m.update(0.016f, p, v);
        assertEquals(Enemy.State.LISTENING, e.state,
                "muffled snap must not trigger investigation, alertness=" + e.alertness);
        assertTrue(e.alertness < 0.1f);
    }

    @Test
    @DisplayName("Drained sound events are not mutated by later emits")
    void drainedEventsStable() {
        World w = openWorld(10, 10);
        w.emitSound(10, 10, 0.5f, EchoVision.PulseKind.WHISTLE);
        Array<World.SoundEvent> first = w.drainSoundEvents();
        w.emitSound(99, 99, 1f, EchoVision.PulseKind.SCREAM);
        assertEquals(10f, first.get(0).pos.x, 0.001f);
        assertEquals(EchoVision.PulseKind.WHISTLE, first.get(0).kind);
        w.recycleSoundEvents(first);
        assertEquals(0, first.size);
    }

    @Test
    @DisplayName("Inventory rejects negative add/remove; use() spends consumables")
    void inventoryGuards() {
        Inventory inv = new Inventory();
        inv.add(Inventory.Item.MEDKIT, -3);
        assertEquals(0, inv.count(Inventory.Item.MEDKIT));
        inv.add(Inventory.Item.FUSE, 1);
        assertFalse(inv.remove(Inventory.Item.FUSE, -5));
        assertEquals(1, inv.count(Inventory.Item.FUSE));

        Player p = new Player();
        p.health = 50f;
        inv.add(Inventory.Item.MEDKIT, 1);
        assertTrue(inv.use(Inventory.Item.MEDKIT, p));
        assertEquals(85f, p.health, 0.001f);
        assertEquals(0, inv.count(Inventory.Item.MEDKIT));
        p.health = 100f;
        inv.add(Inventory.Item.MEDKIT, 1);
        assertFalse(inv.use(Inventory.Item.MEDKIT, p), "full health: do not waste it");
        assertEquals(1, inv.count(Inventory.Item.MEDKIT));

        // snapshot is a copy
        inv.snapshot().put("medkit", 99);
        assertEquals(1, inv.count(Inventory.Item.MEDKIT));
    }

    @Test
    @DisplayName("Negative damage never heals; heal/charge clamp at max")
    void damageGuards() {
        Player p = new Player();
        p.health = 90f;
        p.damage(-50f);
        assertEquals(90f, p.health, 0.001f);
        p.damage(Float.NaN);
        assertEquals(90f, p.health, 0.001f);
        p.heal(50f);
        assertEquals(100f, p.health, 0.001f);
        p.battery = 90f;
        p.chargeBattery(40f);
        assertEquals(100f, p.battery, 0.001f);
    }

    @Test
    @DisplayName("Dead battery: footsteps still make sound, paint no echo")
    void footstepsWithoutBattery() {
        World w = openWorld(20, 20);
        EchoVision v = new EchoVision(w);
        Player p = new Player();
        p.pos.set(160, 160);
        p.battery = 0f;
        Vector2 dir = new Vector2(3, 0);
        for (int i = 0; i < 120; i++) p.update(1 / 60f, dir, Player.MoveMode.WALK, w, v);
        assertEquals(0, v.activeCount(), "no device pulse without charge");
        assertTrue(w.drainSoundEvents().size > 0, "creatures still hear the steps");
        assertEquals(3f, dir.x, 0.001f, "caller vector must not be mutated");
    }

    @Test
    @DisplayName("Pulse never erases reveal beyond its max radius (slow frames)")
    void revealNeverNegative() {
        World w = openWorld(80, 80);
        EchoVision v = new EchoVision(w);
        Tile edge = w.get(44, 40);
        edge.reveal = 0.5f;
        v.emit(EchoVision.PulseKind.FINGER_SNAP, 644, 648); // tile center 68px > 64 max
        for (int i = 0; i < 10; i++) v.update(0.05f);
        assertTrue(edge.reveal >= 0.5f, "reveal must not decrease, got " + edge.reveal);
    }

    @Test
    @DisplayName("EMPTY void blocks movement and sound")
    void emptyBlocks() {
        World w = new World(10, 10); // all EMPTY
        assertTrue(w.blocksMovement(80, 80));
        assertTrue(w.blocksSound(5, 5));
    }

    @Test
    @DisplayName("Sound does not leak diagonally through wall corners")
    void cornerLeak() {
        World w = openWorld(10, 10);
        w.get(5, 4).type = TileType.WALL;
        w.get(4, 5).type = TileType.WALL;
        assertTrue(w.soundBlocked(4, 4, 5, 5), "diagonal pinch must block");
        assertFalse(w.soundBlocked(1, 1, 3, 1), "open line stays open");
    }

    @Test
    @DisplayName("World rejects non-positive sizes; bad dt is ignored")
    void worldGuards() {
        assertThrows(IllegalArgumentException.class, () -> new World(0, 10));
        assertThrows(IllegalArgumentException.class, () -> new World(10, -1));
        World w = openWorld(5, 5);
        w.get(2, 2).reveal = 0.5f;
        w.update(-1f);
        w.update(Float.NaN);
        assertEquals(0.5f, w.get(2, 2).reveal, 0.001f);
    }
}
