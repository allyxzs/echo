package com.echo.desktop;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.echo.EchoGame;
import com.echo.world.ChapterOne;
import com.echo.world.Pickup;
import com.echo.world.TileType;
import com.echo.world.World;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;

/**
 * Desktop entrypoint. Assets ship inside the fat jar (desktop:dist) and are
 * also resolved from the project root when running via Gradle.
 *
 *   --smoke   headless check: builds Chapter 1 and proves spawn → fuse →
 *             generator → exit are connected on foot, then exits 0/1.
 *   --version prints the version and exits.
 */
public class DesktopLauncher {
    public static void main(String[] args) {
        for (String arg : args) {
            if ("--version".equals(arg)) {
                System.out.println("ECHO " + EchoGame.VERSION);
                return;
            }
            if ("--smoke".equals(arg)) {
                System.exit(smoke() ? 0 : 1);
            }
        }
        Lwjgl3ApplicationConfiguration cfg = new Lwjgl3ApplicationConfiguration();
        cfg.setTitle("ECHO " + EchoGame.VERSION + " — The Sound of Darkness");
        cfg.setWindowedMode(1280, 720);
        cfg.setResizable(true);
        cfg.useVsync(true);
        cfg.setForegroundFPS(60);
        new Lwjgl3Application(new EchoGame(), cfg);
    }

    static boolean smoke() {
        ChapterOne.Layout layout = ChapterOne.build();
        World world = layout.world;
        Set<Long> seen = new HashSet<>();
        ArrayDeque<int[]> queue = new ArrayDeque<>();
        int sx = (int) (layout.spawnX / World.TILE);
        int sy = (int) (layout.spawnY / World.TILE);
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
        boolean fuse = false;
        for (Pickup p : world.getPickups()) {
            if ("storage-fuse".equals(p.id)) {
                fuse = seen.contains(key((int) (p.x / World.TILE), (int) (p.y / World.TILE)));
            }
        }
        boolean generator = seen.contains(key(
                (int) (layout.generator.x / World.TILE) - 1,
                (int) (layout.generator.y / World.TILE)));
        boolean exitHall = seen.contains(key(28, 39));
        System.out.printf("ECHO %s smoke: reachable=%d fuse=%s generator=%s exitHall=%s%n",
                EchoGame.VERSION, seen.size(), fuse, generator, exitHall);
        return fuse && generator && exitHall;
    }

    private static long key(int x, int y) { return ((long) x << 32) | (y & 0xffffffffL); }
}
