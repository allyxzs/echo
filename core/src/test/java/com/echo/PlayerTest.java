package com.echo;

import com.badlogic.gdx.math.Vector2;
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

/** Movement, collision, stamina, battery and emission cost tests. */
public class PlayerTest {
    private World world;
    private Player player;
    private EchoVision vision;

    @BeforeEach
    void setup() {
        world = new World(32, 32);
        for (int y = 0; y < 32; y++)
            for (int x = 0; x < 32; x++) {
                Tile t = world.get(x, y);
                t.type = TileType.FLOOR; t.material = Material.METAL;
            }
        player = new Player();
        player.pos.set(16 * 16f, 16 * 16f);
        vision = new EchoVision(world);
    }

    @Test
    @DisplayName("Player walks at WALK_SPEED")
    void walkSpeed() {
        float startX = player.pos.x;
        player.update(1f, new Vector2(1, 0), Player.MoveMode.WALK, world, vision);
        assertEquals(Player.WALK_SPEED, player.pos.x - startX, 1f);
    }

    @Test
    @DisplayName("Running is faster than walking and drains stamina")
    void runFasterAndDrainsStamina() {
        float startX = player.pos.x;
        player.update(0.5f, new Vector2(1, 0), Player.MoveMode.RUN, world, vision);
        float dist = player.pos.x - startX;
        assertTrue(dist > Player.WALK_SPEED * 0.5f, "run must beat walk");
        assertTrue(player.stamina < 100f, "stamina must drop while running");
    }

    @Test
    @DisplayName("Crouching restores stamina and moves slowly")
    void crouchRegens() {
        player.stamina = 50f;
        player.update(1f, new Vector2(1, 0), Player.MoveMode.CROUCH, world, vision);
        assertTrue(player.pos.x - 16 * 16f < Player.WALK_SPEED, "crouch slower than walk");
        assertTrue(player.stamina > 50f, "crouch regenerates stamina");
    }

    @Test
    @DisplayName("Player cannot walk through walls (collision)")
    void wallCollision() {
        for (int y = 0; y < 32; y++) world.get(18, y).type = TileType.WALL;
        float startX = player.pos.x; // 16*16=256; wall at x=18*16=288
        for (int i = 0; i < 60; i++)
            player.update(0.1f, new Vector2(1, 0), Player.MoveMode.RUN, world, vision);
        assertTrue(player.pos.x < 18 * 16f - Player.SIZE,
            "player must stop before the wall (ended at " + player.pos.x + ")");
    }

    @Test
    @DisplayName("Battery drains passively over time")
    void batteryDrains() {
        float b0 = player.battery;
        for (int i = 0; i < 100; i++)
            player.update(0.1f, new Vector2(0, 0), Player.MoveMode.WALK, world, vision);
        assertTrue(player.battery < b0, "passive drain must reduce battery");
    }

    @Test
    @DisplayName("Electronic pulse costs battery; fail when empty")
    void emissionCosts() {
        player.battery = 5f;
        assertTrue(player.emit(EchoVision.PulseKind.WHISTLE, vision), "whistle affordable");
        assertTrue(player.battery < 5f, "whistle consumed battery");
        assertFalse(player.emit(EchoVision.PulseKind.SCREAM, vision), "scream unaffordable at 5");
    }

    @Test
    @DisplayName("Footsteps emit real pulses while moving")
    void footstepsEmit() {
        int before = vision.activeCount();
        for (int i = 0; i < 30; i++)
            player.update(0.1f, new Vector2(1, 0), Player.MoveMode.WALK, world, vision);
        assertTrue(vision.activeCount() > before, "walking should generate footstep pulses");
    }

    @Test
    @DisplayName("Damage reduces health and clamps at zero")
    void damageClamps() {
        player.damage(30);
        assertEquals(70f, player.health, 1e-4);
        player.damage(500);
        assertEquals(0f, player.health, 1e-4);
    }
}
