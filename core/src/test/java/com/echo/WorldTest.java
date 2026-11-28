package com.echo;

import com.echo.world.Material;
import com.echo.world.Tile;
import com.echo.world.TileType;
import com.echo.world.World;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** World grid: queries, occlusion raycast, sound events. */
public class WorldTest {

    @Test
    @DisplayName("Out-of-bounds queries return null/EMPTY and block movement")
    void bounds() {
        World w = new World(10, 10);
        assertNull(w.get(-1, 5));
        assertNull(w.get(5, -1));
        assertNull(w.get(10, 5));
        assertTrue(w.blocksMovement(-4f, 40f), "out of bounds blocks movement");
    }

    @Test
    @DisplayName("Walls block sound, floors do not")
    void soundBlocking() {
        World w = new World(20, 20);
        for (int y = 0; y < 20; y++)
            for (int x = 0; x < 20; x++) w.get(x, y).type = TileType.FLOOR;
        w.get(10, 10).type = TileType.WALL;
        assertTrue(w.blocksSound(10, 10));
        assertFalse(w.blocksSound(9, 10));
        assertTrue(w.soundBlocked(8, 10, 12, 10), "raycast across a wall must report blocked");
        assertFalse(w.soundBlocked(8, 10, 9, 10), "clear straight path must not block");
    }

    @Test
    @DisplayName("Diagonal raycast respects walls")
    void diagonalRaycast() {
        World w = new World(20, 20);
        for (int y = 0; y < 20; y++)
            for (int x = 0; x < 20; x++) w.get(x, y).type = TileType.FLOOR;
        w.get(10, 10).type = TileType.WALL;
        assertTrue(w.soundBlocked(9, 9, 11, 11), "diagonal through a wall blocks");
    }

    @Test
    @DisplayName("Materials have distinct echo factors")
    void materialFactors() {
        assertNotEquals(Material.METAL.echoFactor, Material.CONCRETE.echoFactor, 1e-6);
        assertTrue(Material.WATER.echoFactor > Material.DIRT.echoFactor,
            "sound carries farther over water than dirt");
    }
}
