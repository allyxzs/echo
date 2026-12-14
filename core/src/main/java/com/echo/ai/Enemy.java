package com.echo.ai;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.echo.entities.Player;
import com.echo.graphics.EchoVision;
import com.echo.world.World;

import java.util.Random;

/**
 * Base class for all creatures. State machine driven by real sound events
 * drained from the World — creatures never read the player position directly;
 * they only know positions a sound event legitimately revealed to them.
 */
public abstract class Enemy {
    public enum State {
        IDLE, PATROL, LISTENING, SUSPICIOUS, INVESTIGATING,
        TRACKING, HUNTING, SEARCHING, ATTACKING, RETREATING, STUNNED
    }

    /** Walls muffle sound: a blocked event arrives at this fraction. */
    public static final float WALL_MUFFLE = 0.25f;
    public static final float BODY_RADIUS = 6f;

    public final Vector2 pos = new Vector2();
    public final Vector2 vel = new Vector2();
    public State state = State.IDLE;
    public float health = 50f;
    public float hearingRange = 220f;
    public float alertness = 0f;          // 0..1
    public float attackDamage = 12f;
    public float attackRange = 12f;
    public float attackCooldown;

    protected final World world;
    protected final Random random;
    protected float stateTimer;
    protected final Vector2 targetPos = new Vector2();
    protected boolean hasTarget;

    // True when the enemy has legitimately located the player (heard a loud,
    // close sound). lastKnownPlayer is that heard position — never live data.
    protected boolean playerLocated;
    protected final Vector2 lastKnownPlayer = new Vector2();

    protected Enemy(World world, float x, float y) {
        this(world, x, y, new Random());
    }

    protected Enemy(World world, float x, float y, Random random) {
        this.world = world;
        this.random = random != null ? random : new Random();
        pos.set(x, y);
        lastKnownPlayer.set(x, y);
        targetPos.set(x, y);
    }

    public void update(float dt, Player player, EchoVision vision) {
        if (!Float.isFinite(dt) || dt <= 0f) return;
        stateTimer += dt;
        attackCooldown = Math.max(0f, attackCooldown - dt);
        hearWorldSounds();
        think(dt, player, vision);
        moveWithCollision(dt);
    }

    protected abstract void think(float dt, Player player, EchoVision vision);

    /**
     * Consume this frame's sound events. Distance attenuates, and a wall
     * between the source and the creature muffles the event hard — in 2.5.0
     * creatures heard snaps through solid walls at full strength.
     */
    private void hearWorldSounds() {
        for (World.SoundEvent e : pendingEvents) {
            float dist = pos.dst(e.pos);
            float range = hearingRange * e.loudness;
            if (range <= 0f || dist > range) continue;
            float strength = e.loudness * (1f - dist / range);
            if (world.soundBlockedPx(e.pos.x, e.pos.y, pos.x, pos.y)) {
                strength *= WALL_MUFFLE;
            }
            if (strength > 0.01f) onHeard(e, strength);
        }
    }

    /** Called when a sound event is heard. Subclasses decide how to react. */
    protected abstract void onHeard(World.SoundEvent e, float strength);

    protected void gotoState(State s) {
        if (state == s) return;
        state = s;
        stateTimer = 0f;
    }

    protected void moveToward(float tx, float ty, float speed, float dt) {
        float dx = tx - pos.x, dy = ty - pos.y;
        float len = (float) Math.sqrt(dx * dx + dy * dy);
        if (len < 1f) { vel.setZero(); return; }
        vel.set(dx / len * speed, dy / len * speed);
    }

    private void moveWithCollision(float dt) {
        float nx = pos.x + vel.x * dt;
        if (!world.bodyBlocked(nx, pos.y, BODY_RADIUS)) pos.x = nx; else vel.x = 0;
        float ny = pos.y + vel.y * dt;
        if (!world.bodyBlocked(pos.x, ny, BODY_RADIUS)) pos.y = ny; else vel.y = 0;
    }

    /** Standard alertness decay. */
    protected void decay(float dt, float rate) {
        alertness = Math.max(0f, alertness - dt * rate);
        if (alertness <= 0.01f && playerLocated && stateTimer > 5f) {
            playerLocated = false;
        }
    }

    // --- sound events plumbing (set by EnemyManager each frame) ---
    private final Array<World.SoundEvent> pendingEvents = new Array<>();

    public void receiveEvents(Array<World.SoundEvent> events) {
        pendingEvents.clear();
        if (events != null) pendingEvents.addAll(events);
    }

    /**
     * Contact damage: only when the player is physically in range. Knowing
     * where a sound came from is not enough — the body must really be there.
     */
    protected boolean tryAttack(Player player, float dt) {
        if (attackCooldown > 0f || player == null) return false;
        if (pos.dst(player.pos) <= attackRange) {
            player.damage(attackDamage);
            attackCooldown = 1.2f;
            return true;
        }
        return false;
    }
}
