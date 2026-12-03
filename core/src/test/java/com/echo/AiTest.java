package com.echo;

import com.echo.ai.Enemy;
import com.echo.ai.EnemyManager;
import com.echo.ai.ListenerEnemy;
import com.echo.ai.StalkerEnemy;
import com.echo.entities.Player;
import com.echo.graphics.EchoVision;
import com.echo.world.Material;
import com.echo.world.Tile;
import com.echo.world.TileType;
import com.echo.world.World;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Enemy AI: state transitions driven by real sound events. */
public class AiTest {
    private World world;
    private Player player;
    private EchoVision vision;
    private EnemyManager enemies;

    @BeforeEach
    void setup() {
        world = new World(48, 48);
        for (int y = 0; y < 48; y++)
            for (int x = 0; x < 48; x++) {
                Tile t = world.get(x, y);
                t.type = TileType.FLOOR; t.material = Material.CONCRETE;
            }
        player = new Player();
        player.pos.set(24 * 16f, 24 * 16f);
        vision = new EchoVision(world);
        enemies = new EnemyManager(world);
    }

    @Test
    @DisplayName("Listener goes INVESTIGATING after hearing a pulse")
    void listenerInvestigates() {
        ListenerEnemy e = new ListenerEnemy(world, 20 * 16f, 20 * 16f);
        enemies.add(e);
        // Keep the sound inside the whistle's effective hearing radius.
        vision.emit(EchoVision.PulseKind.WHISTLE, 28 * 16f, 28 * 16f);
        enemies.update(0.05f, player, vision);
        assertEquals(Enemy.State.INVESTIGATING, e.state, "must investigate the whistle");
        enemies.update(1f, player, vision);
        float moved = e.pos.dst(20 * 16f, 20 * 16f);
        assertTrue(moved > 2f, "must physically move toward the sound (moved " + moved + ")");
    }

    @Test
    @DisplayName("Listener ignores sounds beyond its hearing range")
    void listenerIgnoresFar() {
        ListenerEnemy e = new ListenerEnemy(world, 4 * 16f, 4 * 16f);
        enemies.add(e);
        // ~600px away — beyond 320px range even at full loudness
        vision.emit(EchoVision.PulseKind.FINGER_SNAP, 40 * 16f, 40 * 16f);
        enemies.update(0.05f, player, vision);
        assertEquals(Enemy.State.LISTENING, e.state, "far quiet sound must not trigger");
    }

    @Test
    @DisplayName("Listener calms down after silence")
    void listenerCalms() {
        ListenerEnemy e = new ListenerEnemy(world, 20 * 16f, 20 * 16f);
        enemies.add(e);
        vision.emit(EchoVision.PulseKind.WHISTLE, 24 * 16f, 24 * 16f);
        enemies.update(0.05f, player, vision);
        assertNotEquals(Enemy.State.LISTENING, e.state);
        // long silence — simulate 60s of searching without new sounds
        for (int i = 0; i < 1200; i++) enemies.update(0.05f, player, vision);
        assertTrue(e.alertness < 0.05f, "alertness should have decayed after a minute of silence");
        assertTrue(e.state == Enemy.State.LISTENING || e.state == Enemy.State.IDLE
                        || e.state == Enemy.State.PATROL,
                "after silence the Listener should be in a calm state, got " + e.state);
    }

    @Test
    @DisplayName("Stalker tracks toward heard sound but keeps distance")
    void stalkerKeepsDistance() {
        StalkerEnemy e = new StalkerEnemy(world, 10 * 16f, 10 * 16f);
        enemies.add(e);
        // A close electronic pulse crosses the Stalker's acquisition threshold.
        vision.emit(EchoVision.PulseKind.ELECTRONIC, 15 * 16f, 10 * 16f);
        enemies.update(0.05f, player, vision);
        assertEquals(Enemy.State.TRACKING, e.state);
        for (int i = 0; i < 20; i++) enemies.update(0.05f, player, vision);
        float dist = e.pos.dst(15 * 16f, 10 * 16f);
        assertTrue(dist > 20f, "stalker should not hug the sound source (dist=" + dist + ")");
    }

    @Test
    @DisplayName("Two enemy types have different hearing ranges and damage")
    void enemiesDiffer() {
        ListenerEnemy l = new ListenerEnemy(world, 10, 10);
        StalkerEnemy s = new StalkerEnemy(world, 10, 10);
        assertTrue(l.hearingRange != s.hearingRange, "hearing must differ");
        assertTrue(l.attackDamage != s.attackDamage, "damage must differ");
        assertNotSame(l.getClass(), s.getClass());
    }
}
