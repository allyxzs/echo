package com.echo.world;

import com.echo.items.Inventory;
import com.echo.props.Prop;

/**
 * Chapter 1 — The Awakening. Hand-built map: abandoned hospital ward,
 * corridors, destroyed lab, security room, storage, maintenance, generator
 * room, secret passage, sector exit.
 *
 * Pure construction (no GL): the layout is unit-tested for connectivity —
 * ward → storage (fuse) → generator → exit must all be reachable on foot.
 * The 2.5.0 layout carved isolated rooms with no doorways, so the player
 * could never leave the ward; every connector below is deliberate.
 *
 * Coordinates are tile coords, y up. room(x0,y0,x1,y1) floors the rect and
 * walls its border; doorways/corridors are carved afterwards.
 */
public final class ChapterOne {
    public static final int WIDTH = 64;
    public static final int HEIGHT = 48;

    /** Everything GameScreen needs to place actors and objectives. */
    public static final class Layout {
        public final World world;
        public final float spawnX, spawnY;
        public final float stalkerX, stalkerY;
        public final float listenerX, listenerY;
        public final Prop generator;
        public final int exitDoorX, exitDoorY; // first door tile (two tall)

        Layout(World world, Prop generator) {
            this.world = world;
            this.generator = generator;
            spawnX = center(3); spawnY = center(3);
            stalkerX = center(27); stalkerY = center(5);
            listenerX = center(22); listenerY = center(19);
            exitDoorX = 29; exitDoorY = 39;
        }
    }

    private ChapterOne() {}

    private static float center(int tile) { return tile * World.TILE + World.TILE / 2f; }

    public static Layout build() {
        World world = new World(WIDTH, HEIGHT);
        Builder b = new Builder(world);

        // Solid rock everywhere, then carve rooms.
        b.fillRect(0, 0, WIDTH, HEIGHT, TileType.EMPTY, Material.CONCRETE);
        b.border(0, 0, WIDTH, HEIGHT);

        // Room 1: Hospital ward (start) — x 2..13, y 2..11
        b.room(2, 2, 14, 12, Material.CONCRETE);
        b.prop(Prop.Kind.HOSPITAL_BED, 4, 4, true, 0);
        b.prop(Prop.Kind.HOSPITAL_BED, 8, 4, true, 0);
        b.prop(Prop.Kind.HOSPITAL_BED, 12, 4, true, 0);
        b.prop(Prop.Kind.LIGHT_EMERGENCY, 12, 10, false, 60f);
        b.prop(Prop.Kind.DEBRIS, 6, 9, false, 0);

        // Room 2: Destroyed lab — x 16..29, y 2..13 (Stalker)
        b.room(16, 2, 30, 14, Material.GLASS);
        b.prop(Prop.Kind.MONITOR, 18, 3, false, 45f);
        b.prop(Prop.Kind.MONITOR, 24, 3, false, 0); // broken — no light
        b.prop(Prop.Kind.DEBRIS, 26, 10, false, 0);
        b.prop(Prop.Kind.WATER_PUDDLE, 20, 8, false, 0);
        b.prop(Prop.Kind.CRATE, 28, 12, true, 0);
        b.pickup("lab-medkit", Inventory.Item.MEDKIT, 1, 27, 12);

        // Room 3: Security room — x 16..25, y 16..21 (Listener)
        b.room(16, 16, 26, 22, Material.METAL);
        b.prop(Prop.Kind.TERMINAL, 20, 17, true, 0);
        b.prop(Prop.Kind.MONITOR, 24, 20, false, 40f);
        b.pickup("security-battery", Inventory.Item.BATTERY_PACK, 1, 17, 20);

        // Room 4: Storage — x 2..11, y 20..29 (the fuse lives here)
        b.room(2, 20, 12, 30, Material.CONCRETE);
        b.prop(Prop.Kind.CRATE, 4, 22, true, 0);
        b.prop(Prop.Kind.CRATE, 6, 22, true, 0);
        b.prop(Prop.Kind.CRATE, 4, 26, true, 0);
        b.prop(Prop.Kind.VEGETATION, 10, 28, false, 0);
        b.prop(Prop.Kind.VEGETATION, 10, 24, false, 0);
        b.pickup("storage-fuse", Inventory.Item.FUSE, 1, 5, 24);
        b.pickup("storage-noisemaker", Inventory.Item.NOISEMAKER, 2, 9, 21);

        // Room 5: Maintenance — x 16..29, y 24..31
        b.room(16, 24, 30, 32, Material.METAL);
        b.prop(Prop.Kind.WATER_PUDDLE, 22, 28, false, 0);
        b.prop(Prop.Kind.WATER_PUDDLE, 26, 30, false, 0);
        b.prop(Prop.Kind.DEBRIS, 18, 30, false, 0);
        b.prop(Prop.Kind.CRATE, 28, 25, true, 0);
        b.pickup("maintenance-battery", Inventory.Item.BATTERY_PACK, 1, 17, 25);

        // Room 6: Generator room — x 2..11, y 32..43
        b.room(2, 32, 12, 44, Material.METAL);
        Prop generator = new Prop(Prop.Kind.GENERATOR, center(6), center(38), true, 0);
        world.addProp(generator);
        b.prop(Prop.Kind.LIGHT_EMERGENCY, 3, 34, false, 50f);
        b.pickup("generator-medkit", Inventory.Item.MEDKIT, 1, 10, 42);

        // Exit hall — x 16..29, y 34..43, sector door on the east wall
        b.room(16, 34, 30, 44, Material.CONCRETE);
        b.prop(Prop.Kind.LIGHT_EMERGENCY, 28, 42, false, 55f);
        b.prop(Prop.Kind.DEBRIS, 20, 36, false, 0);
        // The sector door sits IN the hall's east wall (x=29); EXIT beyond it.
        // (2.5.0 put the door one tile outside the wall, unreachable either way.)
        world.get(29, 39).type = TileType.DOOR_CLOSED;
        world.get(29, 40).type = TileType.DOOR_CLOSED;
        world.get(30, 39).type = TileType.EXIT;
        world.get(30, 40).type = TileType.EXIT;
        world.get(30, 39).material = Material.METAL;
        world.get(30, 40).material = Material.METAL;

        // ---- Connectors: doorways + corridors (the part 2.5.0 lacked) ----
        // Ward east <-> lab west
        b.corridorH(13, 16, 6, Material.METAL);
        // Ward north <-> storage south (vertical shaft x=7)
        b.corridorV(7, 11, 20, Material.METAL);
        // Storage north <-> generator south
        b.corridorV(7, 29, 32, Material.METAL);
        // Lab north <-> security south
        b.corridorV(21, 13, 16, Material.METAL);
        // Security north <-> maintenance south
        b.corridorV(21, 21, 24, Material.METAL);
        // Maintenance north <-> exit hall south
        b.corridorV(23, 31, 34, Material.CONCRETE);
        // Storage east <-> maintenance west (loop route)
        b.corridorH(11, 16, 27, Material.CONCRETE);
        // Secret passage: generator east <-> exit hall west (lore inside)
        b.corridorH(11, 16, 38, Material.DIRT);
        b.pickup("secret-lore", Inventory.Item.LORE_DOCUMENT, 1, 14, 38);

        return new Layout(world, generator);
    }

    /** Opens the sector door (generator power restored). */
    public static void unlockExit(World world) {
        for (int y = 0; y < world.height; y++) {
            for (int x = 0; x < world.width; x++) {
                Tile t = world.get(x, y);
                if (t != null && t.type == TileType.DOOR_CLOSED) t.type = TileType.DOOR_OPEN;
            }
        }
    }

    private static final class Builder {
        private final World world;
        Builder(World world) { this.world = world; }

        void fillRect(int x0, int y0, int x1, int y1, TileType t, Material m) {
            for (int y = y0; y < y1; y++) {
                for (int x = x0; x < x1; x++) {
                    Tile tile = world.get(x, y);
                    if (tile != null) {
                        tile.type = t; tile.material = m; tile.variant = (x * 7 + y * 13) & 3;
                    }
                }
            }
        }

        void border(int x0, int y0, int x1, int y1) {
            for (int x = x0; x < x1; x++) { set(x, y0, TileType.WALL); set(x, y1 - 1, TileType.WALL); }
            for (int y = y0; y < y1; y++) { set(x0, y, TileType.WALL); set(x1 - 1, y, TileType.WALL); }
        }

        /** Carve a room: floor inside, walls around. */
        void room(int x0, int y0, int x1, int y1, Material m) {
            fillRect(x0, y0, x1, y1, TileType.FLOOR, m);
            border(x0, y0, x1, y1);
        }

        void set(int x, int y, TileType t) {
            Tile tile = world.get(x, y);
            if (tile != null) tile.type = t;
        }

        /** Horizontal 1-wide corridor from xFrom..xTo at row y, walls above/below. */
        void corridorH(int xFrom, int xTo, int y, Material m) {
            for (int x = xFrom; x <= xTo; x++) {
                Tile t = world.get(x, y);
                if (t != null) { t.type = TileType.FLOOR; t.material = m; }
                wallIfVoid(x, y - 1);
                wallIfVoid(x, y + 1);
            }
        }

        /** Vertical 1-wide corridor from yFrom..yTo at column x, walls beside. */
        void corridorV(int x, int yFrom, int yTo, Material m) {
            for (int y = yFrom; y <= yTo; y++) {
                Tile t = world.get(x, y);
                if (t != null) { t.type = TileType.FLOOR; t.material = m; }
                wallIfVoid(x - 1, y);
                wallIfVoid(x + 1, y);
            }
        }

        /** Corridor sides read as walls when revealed, without eating rooms. */
        private void wallIfVoid(int x, int y) {
            Tile t = world.get(x, y);
            if (t != null && t.type == TileType.EMPTY) t.type = TileType.WALL;
        }

        void prop(Prop.Kind kind, int tx, int ty, boolean solid, float light) {
            world.addProp(new Prop(kind, center(tx), center(ty), solid, light));
        }

        void pickup(String id, Inventory.Item item, int count, int tx, int ty) {
            world.addPickup(new Pickup(id, item, count, center(tx), center(ty)));
        }
    }
}
