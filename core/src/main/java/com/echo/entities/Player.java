package com.echo.entities;

import com.badlogic.gdx.math.Vector2;
import com.echo.graphics.EchoVision;
import com.echo.world.Material;
import com.echo.world.Tile;
import com.echo.world.World;

/**
 * Subject 09 — the player. Movement + collision + noise emission + battery.
 * Pure simulation (no GL), unit-testable.
 */
public class Player {
    public static final float WALK_SPEED = 56f;
    public static final float RUN_SPEED = 100f;
    public static final float CROUCH_SPEED = 28f;
    public static final float SIZE = 6f;           // collision half-extent (fits 1-tile doors)
    public static final float BATTERY_DRAIN = 0.35f; // passive per second
    public static final float MAX_HEALTH = 100f;
    public static final float MAX_STAMINA = 100f;
    public static final float MAX_BATTERY = 100f;

    public final Vector2 pos = new Vector2();
    public final Vector2 vel = new Vector2();
    public Direction facing = Direction.DOWN;

    public float health = MAX_HEALTH;
    public float stamina = MAX_STAMINA;
    public float battery = MAX_BATTERY;
    public boolean crouching;
    public boolean moving;
    public boolean running;

    // Footstep accumulator — every N px walked, emit a footstep sound.
    private float stepDistance;
    public float footstepInterval = 22f; // px between steps (reduced when running)

    public enum Direction { DOWN, UP, LEFT, RIGHT }

    public enum MoveMode { WALK, RUN, CROUCH }

    public void update(float dt, Vector2 inputDir, MoveMode mode, World world, EchoVision vision) {
        if (!Float.isFinite(dt) || dt <= 0f || inputDir == null || world == null || vision == null) {
            vel.setZero();
            moving = false;
            return;
        }
        crouching = mode == MoveMode.CROUCH;
        boolean wantsMove = Float.isFinite(inputDir.x) && Float.isFinite(inputDir.y)
                && inputDir.len2() > 0.01f;
        running = mode == MoveMode.RUN && stamina > 1f && wantsMove;

        float speed = crouching ? CROUCH_SPEED : running ? RUN_SPEED : WALK_SPEED;
        if (battery <= 0f) speed *= 0.85f; // device offline — slower, desperate

        if (wantsMove) {
            // Never mutate the caller's vector (InputController reuses it).
            float len = inputDir.len();
            vel.set(inputDir.x / len * speed, inputDir.y / len * speed);
            facing = dominantDirection(inputDir);
        } else {
            vel.setZero();
        }

        // Axis-separated collision (allows sliding along walls).
        float nx = pos.x + vel.x * dt;
        if (!world.bodyBlocked(nx, pos.y, SIZE)) pos.x = nx; else vel.x = 0;
        float ny = pos.y + vel.y * dt;
        if (!world.bodyBlocked(pos.x, ny, SIZE)) pos.y = ny; else vel.y = 0;

        moving = vel.len2() > 1f;

        // Stamina
        if (running) stamina = Math.max(0f, stamina - dt * 16f);
        else stamina = Math.min(MAX_STAMINA, stamina + dt * (crouching ? 14f : 8f));

        // Passive battery drain (device standby)
        battery = Math.max(0f, battery - dt * BATTERY_DRAIN);

        // Footsteps: the sound is real even with a dead battery (creatures
        // hear it), but the device only paints the echo while it has charge.
        if (moving) {
            stepDistance += vel.len() * dt;
            float interval = crouching ? footstepInterval * 1.6f
                          : running ? footstepInterval * 0.7f
                          : footstepInterval;
            while (stepDistance >= interval) {
                stepDistance -= interval;
                footstep(world, vision);
            }
        }
    }

    private void footstep(World world, EchoVision vision) {
        Tile tile = world.tileAtPx(pos.x, pos.y);
        Material material = tile != null ? tile.material : Material.CONCRETE;
        float loudness = EchoVision.PulseKind.FOOTSTEP.intensity * material.echoFactor
                * (crouching ? 0.45f : running ? 1.5f : 1f);
        if (battery > 0f) {
            vision.emit(EchoVision.PulseKind.FOOTSTEP, pos.x, pos.y, loudness);
        } else {
            world.emitSound(pos.x, pos.y, loudness, EchoVision.PulseKind.FOOTSTEP);
        }
    }

    /** Attempt an emission; returns false if battery insufficient. */
    public boolean emit(EchoVision.PulseKind kind, EchoVision vision) {
        if (kind == null || vision == null) return false;
        if (!Float.isFinite(battery) || battery < kind.batteryCost) return false;
        battery -= kind.batteryCost;
        vision.emit(kind, pos.x, pos.y);
        return true;
    }

    private Direction dominantDirection(Vector2 d) {
        if (Math.abs(d.x) > Math.abs(d.y)) return d.x > 0 ? Direction.RIGHT : Direction.LEFT;
        return d.y > 0 ? Direction.UP : Direction.DOWN;
    }

    /** Damage only ever hurts: negative/NaN amounts are ignored, health clamps. */
    public void damage(float amount) {
        if (!Float.isFinite(amount) || amount <= 0f) return;
        health = Math.max(0f, health - amount);
    }

    public void heal(float amount) {
        if (!Float.isFinite(amount) || amount <= 0f) return;
        health = Math.min(MAX_HEALTH, health + amount);
    }

    public void chargeBattery(float amount) {
        if (!Float.isFinite(amount) || amount <= 0f) return;
        battery = Math.min(MAX_BATTERY, battery + amount);
    }

    public boolean isDead() { return health <= 0f; }
}
