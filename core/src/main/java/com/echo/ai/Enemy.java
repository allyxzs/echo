package com.echo.ai;

import com.badlogic.gdx.math.Vector2;
import com.echo.entities.Player;
import com.echo.graphics.EchoVision;
import com.echo.world.World;

/**
 * Base class for all creatures. State machine driven by real sound events
 * drained from the World — creatures never read the player position directly
 * unless they have legitimately acquired it (seen a pulse / attacked).
 */
public abstract class Enemy {
    public enum State {
        IDLE, PATROL, LISTENING, SUSPICIOUS, INVESTIGATING,
        TRACKING, HUNTING, SEARCHING, ATTACKING, RETREATING, STUNNED
    }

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
    protected float stateTimer;
    protected final Vector2 targetPos = new Vector2();
    protected boolean hasTarget;

    // True when the enemy has legitimately located the player (tracked position).
    protected boolean playerLocated;
    protected final Vector2 lastKnownPlayer = new Vector2();

    protected Enemy(World world, float x, float y) {
        this.world = world;
        pos.set(x, y);
    }

    public void update(float dt, Player player, EchoVision vision) {
        stateTimer += dt;
        attackCooldown = Math.max(0f, attackCooldown - dt);
        hearWorldSounds();
        think(dt, player, vision);
        moveWithCollision(dt);
    }

    protected abstract void think(float dt, Player player, EchoVision vision);

    /** Consume this frame's sound events. */
    private void hearWorldSounds() {
        for (World.SoundEvent e : pendingEvents) {
            float dist = pos.dst(e.pos);
            float range = hearingRange * e.loudness;
            if (dist <= range) {
                float strength = e.loudness * (1f - dist / range);
                onHeard(e, strength);
            }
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
        if (!world.blocksMovement(nx, pos.y)) pos.x = nx; else vel.x = 0;
        float ny = pos.y + vel.y * dt;
        if (!world.blocksMovement(pos.x, ny)) pos.y = ny; else vel.y = 0;
    }

    /** Standard alertness decay. */
    protected void decay(float dt, float rate) {
        alertness = Math.max(0f, alertness - dt * rate);
        if (alertness <= 0.01f && playerLocated && stateTimer > 5f) {
            playerLocated = false;
        }
    }

    // --- sound events plumbing (set by EnemyManager each frame) ---
    private com.badlogic.gdx.utils.Array<World.SoundEvent> pendingEvents =
        new com.badlogic.gdx.utils.Array<>();

    public void receiveEvents(com.badlogic.gdx.utils.Array<World.SoundEvent> events) {
        pendingEvents.clear();
        pendingEvents.addAll(events);
    }

    /** Deal contact damage if in range; returns true when damage dealt. */
    protected boolean tryAttack(Player player, float dt) {
        if (attackCooldown > 0f) return false;
        if (pos.dst(player.pos) <= attackRange) {
            player.damage(attackDamage);
            attackCooldown = 1.2f;
            return true;
        }
        return false;
    }
}
