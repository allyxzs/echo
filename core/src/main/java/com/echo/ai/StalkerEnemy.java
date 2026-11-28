package com.echo.ai;

import com.echo.entities.Player;
import com.echo.graphics.EchoVision;
import com.echo.world.World;

/**
 * THE STALKER — cautious tracker. Keeps distance, circles the player when
 * revealed by pulses, strikes only when the player is quiet and vulnerable.
 * Retreats after striking and melts into darkness, re-approaching later.
 */
public class StalkerEnemy extends Enemy {
    private static final float PROWL_SPEED = 22f;
    private static final float STRIKE_SPEED = 58f;
    private static final float KEEP_DISTANCE = 70f;

    private float patienceTimer;
    private boolean circlingClockwise = Math.random() < 0.5f;

    public StalkerEnemy(World world, float x, float y) {
        super(world, x, y);
        hearingRange = 200f;
        health = 30f;
        attackDamage = 20f;
        attackRange = 14f;
        gotoState(State.PATROL);
    }

    @Override
    protected void onHeard(World.SoundEvent e, float strength) {
        alertness = Math.min(1f, alertness + strength * 0.8f);
        if (strength > 0.35f) {
            playerLocated = true;
            lastKnownPlayer.set(e.pos);
            if (state == State.PATROL || state == State.IDLE) gotoState(State.TRACKING);
        }
    }

    @Override
    protected void think(float dt, Player player, EchoVision vision) {
        switch (state) {
            case PATROL, IDLE -> {
                if (stateTimer < 0.05f) {
                    targetPos.set(pos.x + (float) Math.random() * 96 - 48,
                                  pos.y + (float) Math.random() * 96 - 48);
                }
                moveToward(targetPos.x, targetPos.y, PROWL_SPEED * 0.6f, dt);
                if (pos.dst(targetPos) < 6f || stateTimer > 5f) gotoState(State.IDLE);
                if (stateTimer > 8f) { gotoState(State.PATROL); stateTimer = 0f; }
            }
            case TRACKING -> {
                // Approach but respect the keep-distance bubble — it waits.
                if (playerLocated) {
                    float dist = pos.dst(lastKnownPlayer);
                    if (dist > KEEP_DISTANCE + 20f) {
                        moveToward(lastKnownPlayer.x, lastKnownPlayer.y, PROWL_SPEED, dt);
                    } else {
                        // circle the last known position
                        float ang = stateTimer * (circlingClockwise ? 0.8f : -0.8f);
                        float cx = lastKnownPlayer.x + (float) Math.cos(ang) * KEEP_DISTANCE;
                        float cy = lastKnownPlayer.y + (float) Math.sin(ang) * KEEP_DISTANCE;
                        moveToward(cx, cy, PROWL_SPEED, dt);
                        patienceTimer += dt;
                        // When the player is quiet AND close, strike.
                        if (patienceTimer > 2.5f && dist < KEEP_DISTANCE + 30f) {
                            gotoState(State.HUNTING);
                            patienceTimer = 0f;
                        }
                    }
                }
                if (!playerLocated || stateTimer > 12f) gotoState(State.PATROL);
            }
            case HUNTING -> {
                moveToward(player.pos.x, player.pos.y, STRIKE_SPEED, dt);
                boolean hit = tryAttack(player, dt);
                if (hit) {
                    gotoState(State.RETREATING);
                    circlingClockwise = !circlingClockwise;
                }
                if (stateTimer > 4f) gotoState(State.SEARCHING);
            }
            case ATTACKING, RETREATING -> {
                // back away from the player
                float dx = pos.x - player.pos.x, dy = pos.y - player.pos.y;
                float len = Math.max(1f, (float) Math.sqrt(dx * dx + dy * dy));
                vel.set(dx / len * STRIKE_SPEED * 1.1f, dy / len * STRIKE_SPEED * 1.1f);
                if (stateTimer > 2.2f) {
                    gotoState(State.SEARCHING);
                }
            }
            case SEARCHING -> {
                vel.setZero();
                if (stateTimer > 3f) {
                    alertness *= 0.5f;
                    gotoState(playerLocated && alertness > 0.2f ? State.TRACKING : State.PATROL);
                }
            }
            default -> vel.setZero();
        }
        decay(dt, 0.02f);
    }
}
