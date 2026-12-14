package com.echo;

import com.echo.items.Inventory;
import com.echo.props.Prop;
import com.echo.world.ChapterOne;
import com.echo.world.Pickup;
import com.echo.world.TileType;
import com.echo.world.World;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The chapter must be completable on foot. In 2.5.0 the rooms were carved
 * as isolated boxes with no doorways: the player reached 80 of 551 floor
 * tiles and could never leave the ward, find a fuse (none existed) or open
 * the exit. These tests pin the whole route.
 */
public class ChapterOneTest {

    private static Set<Long> reachable(World world, float px, float py) {
        Set<Long> seen = new HashSet<>();
        ArrayDeque<int[]> queue = new ArrayDeque<>();
        int sx = (int) (px / World.TILE), sy = (int) (py / World.TILE);
        queue.add(new int[]{sx, sy});
        seen.add(key(sx, sy));
        while (!queue.isEmpty()) {
            int[] c = queue.poll();
            for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                int nx = c[0] + d[0], ny = c[1] + d[1];
                TileType t = world.typeAt(nx, ny);
                boolean walkable = t == TileType.FLOOR || t == TileType.DOOR_OPEN
                        || t == TileType.EXIT;
                if (walkable && seen.add(key(nx, ny))) queue.add(new int[]{nx, ny});
            }
        }
        return seen;
    }

    private static long key(int x, int y) { return ((long) x << 32) | (y & 0xffffffffL); }
    private static boolean at(Set<Long> seen, float px, float py) {
        return seen.contains(key((int) (px / World.TILE), (int) (py / World.TILE)));
    }

    @Test
    @DisplayName("Spawn reaches fuse, generator, every room and the exit hall")
    void chapterIsConnected() {
        ChapterOne.Layout layout = ChapterOne.build();
        World world = layout.world;
        Set<Long> seen = reachable(world, layout.spawnX, layout.spawnY);

        assertTrue(seen.size() > 500, "most of the map reachable, got " + seen.size());

        Pickup fuse = null;
        for (Pickup p : world.getPickups()) if (p.item == Inventory.Item.FUSE) fuse = p;
        assertNotNull(fuse, "a fuse must exist in the world");
        assertTrue(at(seen, fuse.x, fuse.y), "fuse reachable from spawn");

        // Generator is solid: reach a tile next to it.
        assertTrue(at(seen, layout.generator.x - World.TILE, layout.generator.y),
                "generator reachable");
        assertTrue(seen.contains(key(28, 39)), "exit hall reachable");
        assertTrue(seen.contains(key(20, 8)), "lab reachable");
        assertTrue(seen.contains(key(20, 19)), "security reachable");
        assertTrue(seen.contains(key(20, 28)), "maintenance reachable");
        assertTrue(seen.contains(key(7, 24)), "storage reachable");
        assertTrue(seen.contains(key(14, 38)), "secret passage reachable");

        for (Pickup p : world.getPickups()) {
            assertTrue(at(seen, p.x, p.y), "pickup reachable: " + p.id);
            assertFalse(world.bodyBlocked(p.x, p.y, 6f), "pickup not inside a solid: " + p.id);
        }
    }

    @Test
    @DisplayName("Exit door blocks until unlocked, then EXIT is reachable")
    void exitDoorFlow() {
        ChapterOne.Layout layout = ChapterOne.build();
        World world = layout.world;
        assertEquals(TileType.DOOR_CLOSED, world.typeAt(layout.exitDoorX, layout.exitDoorY));
        Set<Long> before = reachable(world, layout.spawnX, layout.spawnY);
        assertFalse(before.contains(key(30, 39)), "EXIT sealed while door closed");

        ChapterOne.unlockExit(world);
        assertEquals(TileType.DOOR_OPEN, world.typeAt(layout.exitDoorX, layout.exitDoorY));
        Set<Long> after = reachable(world, layout.spawnX, layout.spawnY);
        assertTrue(after.contains(key(30, 39)), "EXIT reachable after unlock");
    }

    @Test
    @DisplayName("Actors spawn on open floor, not inside walls or solid props")
    void spawnsAreClear() {
        ChapterOne.Layout layout = ChapterOne.build();
        World world = layout.world;
        assertFalse(world.bodyBlocked(layout.spawnX, layout.spawnY, 6f));
        assertFalse(world.bodyBlocked(layout.stalkerX, layout.stalkerY, 6f));
        assertFalse(world.bodyBlocked(layout.listenerX, layout.listenerY, 6f));
        for (Prop p : world.getProps()) {
            assertNotEquals(TileType.EMPTY, world.typeAt(
                    (int) (p.x / World.TILE), (int) (p.y / World.TILE)),
                    "prop inside solid rock: " + p.kind);
        }
    }

    @Test
    @DisplayName("Solid props block movement (crates are not ghosts)")
    void solidPropsBlock() {
        ChapterOne.Layout layout = ChapterOne.build();
        World world = layout.world;
        Prop crate = null;
        for (Prop p : world.getProps()) if (p.kind == Prop.Kind.CRATE) { crate = p; break; }
        assertNotNull(crate);
        assertTrue(world.blocksMovement(crate.x, crate.y));
        assertTrue(world.bodyBlocked(crate.x, crate.y, 6f));
    }
}
