package com.echo.graphics;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Pool;
import com.echo.world.Tile;
import com.echo.world.TileType;
import com.echo.world.World;

/**
 * Echolocation system — pure simulation, no GL resources, safe for unit tests.
 * Pulses expand radially at PULSE_SPEED px/s, attenuate with distance, are
 * blocked by walls (raycast per tile), and write per-tile reveal/memory
 * into the World. Rendering reads that state; nothing GL lives here.
 */
public class EchoVision {
    public static final float PULSE_SPEED = 240f;   // px/s expansion
    public static final float REVEAL_DECAY = 0.8f;  // per second
    public static final float MEMORY_DECAY = 0.045f;

    public enum PulseKind {
        FINGER_SNAP(64f, 0.45f, 1f),
        FOOTSTEP(48f, 0.35f, 0f),
        WHISTLE(160f, 0.7f, 4f),
        ELECTRONIC(256f, 1.0f, 12f),
        SCREAM(400f, 1.0f, 25f),
        THROWN(80f, 0.6f, 0f),
        AMPLIFIED(640f, 1.2f, 40f);

        public final float maxRadius, intensity, batteryCost;
        PulseKind(float maxRadius, float intensity, float batteryCost) {
            this.maxRadius = maxRadius; this.intensity = intensity; this.batteryCost = batteryCost;
        }
    }

    public static class Pulse {
        public final Vector2 origin = new Vector2();
        public float radius, maxRadius, intensity;
        public float age;
        public PulseKind kind;
        public boolean alive = true;
    }

    private final Array<Pulse> active = new Array<>();
    private final Pool<Pulse> pulsePool = new Pool<Pulse>(16, 64) {
        @Override protected Pulse newObject() { return new Pulse(); }
    };

    private final World world;

    public EchoVision(World world) {
        if (world == null) throw new IllegalArgumentException("world is required");
        this.world = world;
    }

    /** Emits a pulse and publishes a matching AI sound event. */
    public Pulse emit(PulseKind kind, float x, float y) {
        return emit(kind, x, y, kind == null ? 0f : kind.intensity);
    }

    /** Emits with a custom loudness (crouch/run footsteps, wet floors, ...). */
    public Pulse emit(PulseKind kind, float x, float y, float loudness) {
        if (kind == null || !Float.isFinite(x) || !Float.isFinite(y)) return null;
        Pulse p = pulsePool.obtain();
        p.origin.set(x, y);
        p.kind = kind;
        p.maxRadius = kind.maxRadius;
        p.intensity = kind.intensity;
        p.radius = 0;
        p.age = 0;
        p.alive = true;
        active.add(p);
        world.emitSound(x, y, Math.max(0f, loudness), kind);
        return p;
    }

    public void update(float dt) {
        if (!Float.isFinite(dt) || dt <= 0f) return;
        for (int i = active.size - 1; i >= 0; i--) {
            Pulse p = active.get(i);
            p.age += dt;
            float newRadius = Math.min(p.maxRadius, p.radius + PULSE_SPEED * dt);

            // Reveal tiles newly covered by the expanding ring front. The
            // band is capped at maxRadius: beyond it attenuation would go
            // negative and a pulse would *erase* reveal at slow frame rates.
            revealBand(p, p.radius, newRadius);
            p.radius = newRadius;

            if (p.radius >= p.maxRadius) {
                p.alive = false;
                active.removeIndex(i);
                pulsePool.free(p);
            }
        }
    }

    /** Writes reveal into tiles in the [from,to] radius band, with occlusion. */
    private void revealBand(Pulse p, float from, float to) {
        int tx = (int) Math.floor(p.origin.x / World.TILE);
        int ty = (int) Math.floor(p.origin.y / World.TILE);
        int r = MathUtils.ceil(to / World.TILE) + 1;

        for (int y = ty - r; y <= ty + r; y++) {
            for (int x = tx - r; x <= tx + r; x++) {
                float cx = x * World.TILE + World.TILE / 2f;
                float cy = y * World.TILE + World.TILE / 2f;
                float d = Vector2.dst(p.origin.x, p.origin.y, cx, cy);
                if (d < from || d > to) continue;

                Tile tile = world.get(x, y);
                if (tile == null || tile.type == TileType.EMPTY) continue;
                if (world.soundBlocked(tx, ty, x, y)) continue;

                float att = Math.max(0f, 1f - d / p.maxRadius);
                float strength = p.intensity * att * tile.material.echoFactor;
                tile.reveal = Math.min(1f, tile.reveal + strength);
                if (tile.type != TileType.WALL) {
                    tile.memory = Math.min(1f, tile.memory + strength * 0.5f);
                }
            }
        }
    }

    public Array<Pulse> getActive() { return active; }
    public int activeCount() { return active.size; }

    public void reset() {
        pulsePool.freeAll(active);
        active.clear();
    }
}
