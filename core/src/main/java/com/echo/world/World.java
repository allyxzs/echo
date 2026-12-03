package com.echo.world;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.echo.props.Prop;

/**
 * Tile grid for Chapter 1 plus hand-placed props. Owns all reveal state
 * (per-tile echo reveal and memory decay) and pulse propagation.
 */
public class World {
    public final int width, height;
    public static final int TILE = 16;

    private final Tile[] tiles;
    private final Array<Prop> props = new Array<>();

    // Sound events consumed by AI. Reused pooled instances to avoid per-frame allocs.
    private final Array<SoundEvent> soundEvents = new Array<>();
    private final Array<SoundEvent> eventPool = new Array<>();

    public World(int width, int height) {
        this.width = width;
        this.height = height;
        tiles = new Tile[width * height];
        for (int i = 0; i < tiles.length; i++) tiles[i] = new Tile();
    }

    public Tile get(int x, int y) {
        if (x < 0 || x >= width || y < 0 || y >= height) return null;
        return tiles[y * width + x];
    }

    public TileType typeAt(int x, int y) {
        Tile t = get(x, y);
        return t == null ? TileType.EMPTY : t.type;
    }

    public boolean blocksMovement(float px, float py) {
        if (!Float.isFinite(px) || !Float.isFinite(py)
                || px < 0f || py < 0f
                || px >= width * TILE || py >= height * TILE) return true;
        Tile t = get((int) (px / TILE), (int) (py / TILE));
        return t == null || t.blocksMovement();
    }

    public boolean blocksSound(int x, int y) {
        Tile t = get(x, y);
        return t == null || t.blocksSound();
    }

    /** Line-of-sight style sound block test between two tile coords (Bresenham). */
    public boolean soundBlocked(int x0, int y0, int x1, int y1) {
        int dx = Math.abs(x1 - x0), dy = Math.abs(y1 - y0);
        int sx = x0 < x1 ? 1 : -1, sy = y0 < y1 ? 1 : -1;
        int err = dx - dy;
        int x = x0, y = y0;
        while (x != x1 || y != y1) {
            if (!(x == x0 && y == y0) && blocksSound(x, y)) return true;
            int e2 = 2 * err;
            if (e2 > -dy) { err -= dy; x += sx; }
            if (e2 < dx)  { err += dx; y += sy; }
        }
        return false;
    }

    public Array<Prop> getProps() { return props; }
    public void addProp(Prop p) { props.add(p); }

    /** Publish a gameplay sound event for AI consumption. */
    public void emitSound(float x, float y, float loudness, com.echo.graphics.EchoVision.PulseKind kind) {
        SoundEvent e = eventPool.size > 0 ? eventPool.removeIndex(eventPool.size - 1)
                                          : new SoundEvent();
        e.set(x, y, loudness, kind);
        soundEvents.add(e);
    }

    public Array<SoundEvent> drainSoundEvents() {
        Array<SoundEvent> out = new Array<>(soundEvents);
        eventPool.addAll(soundEvents);
        soundEvents.clear();
        return out;
    }

    /** Update reveal/memory decay for all tiles. Called once per frame. */
    public void update(float dt) {
        for (Tile t : tiles) {
            if (t.reveal > 0)  t.reveal  = Math.max(0, t.reveal - dt * 0.8f);
            if (t.memory > 0)  t.memory  = Math.max(0, t.memory - dt * 0.045f);
        }
    }

    public static class SoundEvent {
        public final Vector2 pos = new Vector2();
        public float loudness;
        public com.echo.graphics.EchoVision.PulseKind kind;
        public void set(float x, float y, float loudness, com.echo.graphics.EchoVision.PulseKind kind) {
            this.pos.set(x, y); this.loudness = loudness; this.kind = kind;
        }
    }
}
