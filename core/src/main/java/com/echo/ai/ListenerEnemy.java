package com.echo.ai;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.echo.entities.Player;
import com.echo.graphics.EchoVision;
import com.echo.world.World;

public class ListenerEnemy extends Enemy {
    private float listenTimer;

    public ListenerEnemy(World world, float x, float y) {
        super(world, x, y);
        detectionRange = 280f;
        health = 40f;
        changeState(State.LISTENING);
    }

    @Override
    public void update(float dt, EchoVision vision, Player player) {
        stateTimer += dt;

        // Hear sound events from echo pulses
        for (EchoVision.Pulse p : vision.getActive()) {
            if (p.age < 0.05f) hearSound(p.origin, p.intensity);
        }

        // State machine
        switch (state) {
            case LISTENING -> {
                if (alertness < 0.15f) {
                    // Slowly turn head (visual only), stay still
                } else {
                    changeState(State.SUSPICIOUS);
                }
            }
            case SUSPICIOUS -> {
                if (stateTimer > 1.5f) changeState(State.INVESTIGATING);
            }
            case INVESTIGATING -> {
                if (target != null) {
                    Vector2 dir = target.cpy().sub(pos).nor();
                    vel.set(dir.scl(18f));
                }
                if (pos.dst(target != null ? target : pos) < 8f) {
                    changeState(State.SEARCHING);
                }
            }
            case SEARCHING -> {
                vel.setZero();
                if (stateTimer > 4f) { alertness *= 0.5f; changeState(State.LISTENING); }
            }
            case HUNTING -> {
                if (player != null) {
                    Vector2 dir = player.pos.cpy().sub(pos).nor();
                    vel.set(dir.scl(30f));
                }
            }
            default -> vel.setZero();
        }

        pos.add(vel.x * dt, vel.y * dt);
        alertness = Math.max(0f, alertness - dt * 0.03f);
    }
}