package com.echo.entities;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.echo.graphics.EchoVision;
import com.echo.world.World;

/**
 * Subject 09 — the player. Movement + collision + noise emission + battery.
 * Pure simulation (no GL), unit-testable.
 */
public class Player {
    public static final float WALK_SPEED = 56f;
    public static final float RUN_SPEED = 100f;
    public static final float CROUCH_SPEED = 28f;
    public static final float SIZE = 10f;         // collision half-extent
    public static final float BATTERY_DRAIN = 0.35f; // passive per second

    public final Vector2 pos = new Vector2();
    public final Vector2 vel = new Vector2();
    public Direction facing = Direction.DOWN;

    public float health = 100f;
    public float stamina = 100f;
    public float battery = 100f;
    public boolean crouching;
    public boolean moving;
    public boolean running;

    // Footstep accumulator — every N px walked, emit a footstep sound.
    private float stepDistance;
    public float footstepInterval = 22f; // px between steps (reduced when running)

    public enum Direction { DOWN, UP, LEFT, RIGHT }

    public enum MoveMode { WALK, RUN, CROUCH }

    public void update(float dt, Vector2 inputDir, MoveMode mode, World world, EchoVision vision) {
        crouching = mode == MoveMode.CROUCH;
        running = mode == MoveMode.RUN && stamina > 1f && inputDir.len2() > 0.01f;

        float speed = crouching ? CROUCH_SPEED : running ? RUN_SPEED : WALK_SPEED;
        if (battery <= 0f) speed *= 0.85f; // device offline — slower, desperate

        if (inputDir.len2() > 0.01f) {
            inputDir.nor();
            vel.set(inputDir).scl(speed);
            facing = dominantDirection(inputDir);
        } else {
            vel.setZero();
        }

        // Axis-separated collision (allows sliding along walls).
        float nx = pos.x + vel.x * dt;
        if (!collides(nx, pos.y, world)) pos.x = nx; else vel.x = 0;
        float ny = pos.y + vel.y * dt;
        if (!collides(pos.x, ny, world)) pos.y = ny; else vel.y = 0;

        moving = vel.len2() > 1f;

        // Stamina
        if (running) stamina = Math.max(0f, stamina - dt * 16f);
        else stamina = Math.min(100f, stamina + dt * (crouching ? 14f : 8f));

        // Passive battery drain (device standby)
        battery = Math.max(0f, battery - dt * BATTERY_DRAIN);

        // Footsteps — real sound events + pulses
        if (moving) {
            stepDistance += vel.len() * dt;
            float interval = crouching ? footstepInterval * 1.6f
                          : running ? footstepInterval * 0.7f
                          : footstepInterval;
            if (stepDistance >= interval) {
                stepDistance = 0f;
                vision.emit(EchoVision.PulseKind.FOOTSTEP, pos.x, pos.y);
            }
        }
    }

    /** Attempt an emission; returns false if battery insufficient. */
    public boolean emit(EchoVision.PulseKind kind, EchoVision vision) {
        if (battery < kind.batteryCost) return false;
        battery -= kind.batteryCost;
        vision.emit(kind, pos.x, pos.y);
        return true;
    }

    private boolean collides(float px, float py, World world) {
        float r = SIZE;
        return world.blocksMovement(px - r, py - r) || world.blocksMovement(px + r, py - r)
            || world.blocksMovement(px - r, py + r) || world.blocksMovement(px + r, py + r);
    }

    private Direction dominantDirection(Vector2 d) {
        if (Math.abs(d.x) > Math.abs(d.y)) return d.x > 0 ? Direction.RIGHT : Direction.LEFT;
        return d.y > 0 ? Direction.UP : Direction.DOWN;
    }

    public void damage(float amount) {
        health = Math.max(0f, health - amount);
    }
}
