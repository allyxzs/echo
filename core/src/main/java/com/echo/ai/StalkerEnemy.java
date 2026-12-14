package com.echo.ai;

import com.echo.entities.Player;
import com.echo.graphics.EchoVision;
import com.echo.world.World;

import java.util.Random;

/**
 * THE STALKER — cautious tracker. Keeps distance, circles the last heard
 * position, strikes when patience runs out, retreats and melts into
 * darkness, re-approaching later. It hunts the position it heard, never the
 * player's live position: in 2.5.0 the strike read player.pos directly, so
 * it followed silent teleports across the map.
 */
public class StalkerEnemy extends Enemy {
    private static final float PROWL_SPEED = 22f;
    private static final float STRIKE_SPEED = 58f;
    private static final float KEEP_DISTANCE = 70f;

    private float patienceTimer;
    private boolean circlingClockwise;

    public StalkerEnemy(World world, float x, float y) {
        super(world, x, y);
        init();
    }

    public StalkerEnemy(World world, float x, float y, Random random) {
        super(world, x, y, random);
        init();
    }

    private void init() {
        hearingRange = 200f;
        health = 30f;
        attackDamage = 20f;
        attackRange = 14f;
        circlingClockwise = random.nextBoolean();
        gotoState(State.PATROL);
    }

    @Override
    protected void onHeard(World.SoundEvent e, float strength) {
        alertness = Math.min(1f, alertness + strength * 0.8f);
        if (strength > 0.35f) {
            playerLocated = true;
            lastKnownPlayer.set(e.pos);
            if (state == State.PATROL || state == State.IDLE || state == State.SEARCHING) {
                gotoState(State.TRACKING);
            }
        }
    }

    @Override
    protected void think(float dt, Player player, EchoVision vision) {
        switch (state) {
            case PATROL -> {
                if (stateTimer < 0.05f) {
                    targetPos.set(pos.x + random.nextFloat() * 96 - 48,
                                  pos.y + random.nextFloat() * 96 - 48);
                    hasTarget = true;
                }
                if (hasTarget) {
                    moveToward(targetPos.x, targetPos.y, PROWL_SPEED * 0.6f, dt);
                    if (pos.dst(targetPos) < 6f) { vel.setZero(); hasTarget = false; gotoState(State.IDLE); }
                } else {
                    vel.setZero();
                }
                if (stateTimer > 5f) gotoState(State.IDLE);
            }
            case IDLE -> {
                vel.setZero();
                if (stateTimer > 3f) gotoState(State.PATROL);
            }
            case TRACKING -> {
                // Approach but respect the keep-distance bubble — it waits.
                if (playerLocated) {
                    float dist = pos.dst(lastKnownPlayer);
                    if (dist > KEEP_DISTANCE + 20f) {
                        moveToward(lastKnownPlayer.x, lastKnownPlayer.y, PROWL_SPEED, dt);
                        patienceTimer = 0f;
                    } else {
                        // circle the last known position
                        float ang = stateTimer * (circlingClockwise ? 0.8f : -0.8f);
                        float cx = lastKnownPlayer.x + (float) Math.cos(ang) * KEEP_DISTANCE;
                        float cy = lastKnownPlayer.y + (float) Math.sin(ang) * KEEP_DISTANCE;
                        moveToward(cx, cy, PROWL_SPEED, dt);
                        patienceTimer += dt;
                        // Patience spent: strike at where the sound came from.
                        if (patienceTimer > 2.5f && dist < KEEP_DISTANCE + 30f) {
                            gotoState(State.HUNTING);
                            patienceTimer = 0f;
                        }
                    }
                } else {
                    vel.setZero();
                }
                if (!playerLocated || stateTimer > 12f) gotoState(State.PATROL);
            }
            case HUNTING -> {
                // Strike the last heard position. If you moved away quietly,
                // it lunges at empty darkness — that is the counterplay.
                moveToward(lastKnownPlayer.x, lastKnownPlayer.y, STRIKE_SPEED, dt);
                boolean hit = tryAttack(player, dt);
                if (hit) {
                    gotoState(State.RETREATING);
                    circlingClockwise = !circlingClockwise;
                } else if (pos.dst(lastKnownPlayer) < 8f || stateTimer > 4f) {
                    gotoState(State.SEARCHING);
                }
            }
            case ATTACKING, RETREATING -> {
                // Back away from the last known position, not the live player.
                float dx = pos.x - lastKnownPlayer.x, dy = pos.y - lastKnownPlayer.y;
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
