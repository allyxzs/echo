package com.echo.world;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.echo.props.Prop;

/**
 * Tile grid for Chapter 1 plus hand-placed props and pickups. Owns all reveal
 * state (per-tile echo reveal and memory decay) and the sound-event queue
 * consumed by the AI.
 */
public class World {
    public final int width, height;
    public static final int TILE = 16;

    private final Tile[] tiles;
    private final Array<Prop> props = new Array<>();
    private final Array<Pickup> pickups = new Array<>();

    // Sound events consumed by AI. Instances are pooled, but an event is only
    // recycled after the consumer hands it back via recycleSoundEvents() —
    // draining alone must never let a later emit mutate an event somebody
    // is still holding (that was a real bug: drained events changed identity).
    private final Array<SoundEvent> soundEvents = new Array<>();
    private final Array<SoundEvent> eventPool = new Array<>();

    public World(int width, int height) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("world size must be positive: " + width + "x" + height);
        }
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

    public Tile tileAtPx(float px, float py) {
        if (!Float.isFinite(px) || !Float.isFinite(py)) return null;
        return get((int) Math.floor(px / TILE), (int) Math.floor(py / TILE));
    }

    /** Point collision: tile solidity plus solid props (crates, beds, ...). */
    public boolean blocksMovement(float px, float py) {
        if (!Float.isFinite(px) || !Float.isFinite(py)
                || px < 0f || py < 0f
                || px >= width * TILE || py >= height * TILE) return true;
        Tile t = get((int) (px / TILE), (int) (py / TILE));
        if (t == null || t.blocksMovement()) return true;
        for (Prop p : props) {
            if (p.solid && Math.abs(px - p.x) < p.halfW && Math.abs(py - p.y) < p.halfH) return true;
        }
        return false;
    }

    /** Circle-ish body collision: four corners of a square body of half-extent r. */
    public boolean bodyBlocked(float px, float py, float r) {
        return blocksMovement(px - r, py - r) || blocksMovement(px + r, py - r)
            || blocksMovement(px - r, py + r) || blocksMovement(px + r, py + r);
    }

    public boolean blocksSound(int x, int y) {
        Tile t = get(x, y);
        return t == null || t.blocksSound();
    }

    /**
     * Line-of-sight style sound block test between two tile coords (Bresenham).
     * The start tile never blocks (you hear your own emission); intermediate
     * tiles do. A diagonal step is also blocked when either orthogonal
     * neighbour is solid, so sound does not leak through wall corners.
     */
    public boolean soundBlocked(int x0, int y0, int x1, int y1) {
        int dx = Math.abs(x1 - x0), dy = Math.abs(y1 - y0);
        int sx = x0 < x1 ? 1 : -1, sy = y0 < y1 ? 1 : -1;
        int err = dx - dy;
        int x = x0, y = y0;
        while (x != x1 || y != y1) {
            if (!(x == x0 && y == y0) && blocksSound(x, y)) return true;
            int e2 = 2 * err;
            boolean stepX = e2 > -dy;
            boolean stepY = e2 < dx;
            if (stepX && stepY && (blocksSound(x + sx, y) || blocksSound(x, y + sy))) return true;
            if (stepX) { err -= dy; x += sx; }
            if (stepY) { err += dx; y += sy; }
        }
        return false;
    }

    /** Sound occlusion between two pixel positions (tile resolution). */
    public boolean soundBlockedPx(float x0, float y0, float x1, float y1) {
        return soundBlocked((int) Math.floor(x0 / TILE), (int) Math.floor(y0 / TILE),
                            (int) Math.floor(x1 / TILE), (int) Math.floor(y1 / TILE));
    }

    public Array<Prop> getProps() { return props; }
    public void addProp(Prop p) { props.add(p); }
    public Array<Pickup> getPickups() { return pickups; }
    public void addPickup(Pickup p) { pickups.add(p); }

    /** Publish a gameplay sound event for AI consumption. */
    public void emitSound(float x, float y, float loudness,
                          com.echo.graphics.EchoVision.PulseKind kind) {
        if (!Float.isFinite(x) || !Float.isFinite(y) || kind == null) return;
        SoundEvent e = eventPool.size > 0 ? eventPool.removeIndex(eventPool.size - 1)
                                          : new SoundEvent();
        e.set(x, y, Math.max(0f, loudness), kind);
        soundEvents.add(e);
    }

    /** Take this frame's events. Call recycleSoundEvents() when done with them. */
    public Array<SoundEvent> drainSoundEvents() {
        Array<SoundEvent> out = new Array<>(soundEvents);
        soundEvents.clear();
        return out;
    }

    /** Return drained events to the pool. Only safe once nobody reads them. */
    public void recycleSoundEvents(Array<SoundEvent> events) {
        if (events == null) return;
        eventPool.addAll(events);
        events.clear();
    }

    /** Update reveal/memory decay for all tiles. Called once per frame. */
    public void update(float dt) {
        if (!Float.isFinite(dt) || dt <= 0f) return;
        for (Tile t : tiles) {
            if (t.reveal > 0)  t.reveal  = Math.max(0, t.reveal - dt * 0.8f);
            if (t.memory > 0)  t.memory  = Math.max(0, t.memory - dt * 0.045f);
        }
    }

    public static class SoundEvent {
        public final Vector2 pos = new Vector2();
        public float loudness;
        public com.echo.graphics.EchoVision.PulseKind kind;
        public void set(float x, float y, float loudness,
                        com.echo.graphics.EchoVision.PulseKind kind) {
            this.pos.set(x, y); this.loudness = loudness; this.kind = kind;
        }
    }
}
