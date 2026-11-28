package com.echo.ai;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.echo.entities.Player;
import com.echo.graphics.EchoVision;
import com.echo.world.World;

public class StalkerEnemy extends Enemy {
    private Vector2 lastSeen = new Vector2();
    private float stalkCooldown = 0f;

    public StalkerEnemy(World world, float x, float y) {
        super(world, x, y);
        detectionRange = 180f;
        health = 30f;
        changeState(State.PATROL);
    }

    @Override
    public void update(float dt, EchoVision vision, Player player) {
        stateTimer += dt;
        stalkCooldown = Math.max(0f, stalkCooldown - dt);

        for (EchoVision.Pulse p : vision.getActive()) {
            if (p.age < 0.05f) hearSound(p.origin, p.intensity * 0.6f);
        }

        boolean seen = canSeePlayer(player, vision);

        switch (state) {
            case PATROL -> {
                vel.x = MathUtils.sin(stateTimer * 0.5f) * 10f;
                vel.y = MathUtils.cos(stateTimer * 0.3f) * 10f;
                if (alertness > 0.3f) changeState(State.TRACKING);
            }
            case TRACKING -> {
                if (seen) { lastSeen.set(player.pos); }
                Vector2 dir = lastSeen.cpy().sub(pos).nor();
                vel.set(dir.scl(14f));
                if (stalkCooldown <= 0f && player.pos.dst(pos) < 60f) {
                    changeState(State.HUNTING);
                }
                if (alertness < 0.1f && stateTimer > 6f) changeState(State.PATROL);
            }
            case HUNTING -> {
                Vector2 dir = player.pos.cpy().sub(pos).nor();
                vel.set(dir.scl(28f));
                if (player.pos.dst(pos) < 10f) changeState(State.ATTACKING);
                if (seen == false && stateTimer > 3f) {
                    stalkCooldown = 5f;
                    changeState(State.PATROL);
                }
            }
            case ATTACKING -> {
                vel.setZero();
                if (stateTimer > 0.5f) changeState(State.RETREATING);
            }
            case RETREATING -> {
                Vector2 dir = pos.cpy().sub(player.pos).nor();
                vel.set(dir.scl(40f));
                if (stateTimer > 2f) changeState(State.PATROL);
            }
            default -> vel.setZero();
        }
        pos.add(vel.x * dt, vel.y * dt);
        alertness = Math.max(0f, alertness - dt * 0.02f);
    }
}
