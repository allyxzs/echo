package com.echo.ai;

import com.badlogic.gdx.math.Vector2;
import com.echo.entities.Player;
import com.echo.graphics.EchoVision;
import com.echo.world.World;

public abstract class Enemy {
    public final Vector2 pos = new Vector2();
    public final Vector2 vel = new Vector2();
    public State state = State.IDLE;
    public float health = 50f;
    public float detectionRange = 200f;
    public float alertness = 0f; // 0..1

    public enum State { IDLE, PATROL, LISTENING, SUSPICIOUS, INVESTIGATING, TRACKING, HUNTING, SEARCHING, ATTACKING, RETREATING, STUNNED }

    protected float stateTimer;
    protected Vector2 target;
    protected final World world;

    public Enemy(World world, float x, float y) {
        this.world = world;
        pos.set(x, y);
    }

    public abstract void update(float dt, EchoVision vision, Player player);

    protected void hearSound(Vector2 origin, float intensity) {
        float dist = pos.dst(origin);
        if (dist <= detectionRange * intensity) {
            float delta = intensity * (1f - dist / detectionRange);
            alertness = Math.min(1f, alertness + delta);
            if (state == State.IDLE || state == State.PATROL || state == State.LISTENING) {
                target = new Vector2(origin);
                state = State.INVESTIGATING;
                stateTimer = 0f;
            }
        }
    }

    protected boolean canSeePlayer(Player player, EchoVision vision) {
        // Simplified: if player is inside an active pulse, they are visible.
        for (EchoVision.Pulse p : vision.getActive()) {
            if (pos.dst(p.origin) < p.radius && player.pos.dst(p.origin) < p.radius)
                return true;
        }
        return false;
    }

    protected void changeState(State s) { state = s; stateTimer = 0f; }
}