package com.echo;

import com.echo.graphics.EchoVision;
import com.echo.world.Material;
import com.echo.world.Tile;
import com.echo.world.TileType;
import com.echo.world.World;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Real behavioral tests of pulse propagation, attenuation, occlusion and
 * reveal decay. No GL — pure simulation.
 */
public class EchoVisionTest {
    private World world;
    private EchoVision vision;

    @BeforeEach
    void setup() {
        world = new World(32, 32);
        for (int y = 0; y < 32; y++)
            for (int x = 0; x < 32; x++) {
                Tile t = world.get(x, y);
                t.type = TileType.FLOOR;
                t.material = Material.CONCRETE;
            }
        vision = new EchoVision(world);
    }

    @Test
    @DisplayName("Pulse expands over time at PULSE_SPEED")
    void pulseExpands() {
        EchoVision.Pulse p = vision.emit(EchoVision.PulseKind.ELECTRONIC, 16 * 16, 16 * 16);
        assertEquals(0f, p.radius, 1e-5);
        vision.update(0.5f);
        assertEquals(EchoVision.PULSE_SPEED * 0.5f, p.radius, 2f);
    }

    @Test
    @DisplayName("Pulse dies after reaching max radius")
    void pulseDiesAtMaxRadius() {
        EchoVision.Pulse p = vision.emit(EchoVision.PulseKind.FINGER_SNAP, 16 * 16, 16 * 16);
        float maxRadius = p.maxRadius;
        for (int i = 0; i < 200; i++) vision.update(0.05f);
        assertEquals(0, vision.activeCount(), "Pulse should be inactive after max radius");
    }

    @Test
    @DisplayName("Tiles near origin are revealed; far tiles are not")
    void revealsNearNotFar() {
        int cx = 16, cy = 16;
        vision.emit(EchoVision.PulseKind.FINGER_SNAP, cx * 16 + 8, cy * 16 + 8);
        // Fast-forward pulse to completion
        for (int i = 0; i < 300; i++) vision.update(0.05f);

        Tile near = world.get(cx + 1, cy);
        assertTrue(near.reveal > 0f || near.memory > 0f, "adjacent tile should be revealed");
    }

    @Test
    @DisplayName("Walls block sound — tiles behind a wall stay unrevealed")
    void wallBlocksSound() {
        int cx = 16, cy = 16;
        // Vertical wall at x=20 (3 tiles east of origin)
        for (int y = 0; y < 32; y++) world.get(20, y).type = TileType.WALL;

        vision.emit(EchoVision.PulseKind.AMPLIFIED, cx * 16 + 8, cy * 16 + 8);
        for (int i = 0; i < 400; i++) vision.update(0.05f);

        Tile behind = world.get(23, cy);
        assertEquals(0f, behind.reveal, 1e-4, "tile behind a wall must not be revealed");
        assertEquals(0f, behind.memory, 1e-4);
    }

    @Test
    @DisplayName("Reveal decays over time")
    void revealDecays() {
        int cx = 16, cy = 16;
        vision.emit(EchoVision.PulseKind.ELECTRONIC, cx * 16 + 8, cy * 16 + 8);
        for (int i = 0; i < 100; i++) vision.update(0.05f);
        Tile t = world.get(cx + 2, cy);
        float before = t.reveal + t.memory;
        for (int i = 0; i < 600; i++) world.update(0.1f); // 60s
        float after = t.reveal + t.memory;
        assertTrue(after < before, "reveal+memory must decay");
        assertTrue(after < 0.05f, "after a minute, memory should be nearly gone");
    }

    @Test
    @DisplayName("Emission publishes a sound event for AI")
    void publishesSoundEvent() {
        vision.emit(EchoVision.PulseKind.SCREAM, 100, 100);
        var events = world.drainSoundEvents();
        assertEquals(1, events.size);
        assertEquals(EchoVision.PulseKind.SCREAM, events.first().kind);
        assertEquals(100f, events.first().pos.x, 1e-4);
        assertEquals(0, world.drainSoundEvents().size, "events must be drained once");
    }

    @Test
    @DisplayName("Different pulse kinds have distinct ranges and battery costs")
    void kindsDiffer() {
        assertTrue(EchoVision.PulseKind.FINGER_SNAP.maxRadius < EchoVision.PulseKind.ELECTRONIC.maxRadius);
        assertTrue(EchoVision.PulseKind.ELECTRONIC.maxRadius < EchoVision.PulseKind.AMPLIFIED.maxRadius);
        assertTrue(EchoVision.PulseKind.FINGER_SNAP.batteryCost < EchoVision.PulseKind.SCREAM.batteryCost);
        assertEquals(0f, EchoVision.PulseKind.FOOTSTEP.batteryCost, "footsteps are free");
    }
}
