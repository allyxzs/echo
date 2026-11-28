package com.echo.ai;

import com.echo.entities.Player;
import com.echo.graphics.EchoVision;
import com.echo.world.World;

/**
 * THE LISTENER — blind, hypersensitive hearing. Investigates any sound,
 * freezes while "listening", rushes the last pulse origin. Loses interest
 * slowly. Terrifying in silent corridors: your own steps betray you.
 */
public class ListenerEnemy extends Enemy {
    private static final float INVESTIGATE_SPEED = 34f;
    private static final float HUNT_SPEED = 52f;

    public ListenerEnemy(World world, float x, float y) {
        super(world, x, y);
        hearingRange = 320f;
        health = 40f;
        attackDamage = 15f;
        gotoState(State.LISTENING);
    }

    @Override
    protected void onHeard(World.SoundEvent e, float strength) {
        alertness = Math.min(1f, alertness + strength);
        targetPos.set(e.pos);
        hasTarget = true;

        // Strong, close sound = likely the player. Lock approximate location.
        if (strength > 0.5f) {
            playerLocated = true;
            lastKnownPlayer.set(e.pos);
        }

        switch (state) {
            case LISTENING, IDLE, PATROL, SEARCHING -> gotoState(State.INVESTIGATING);
            case INVESTIGATING, TRACKING -> { if (strength > 0.4f) gotoState(State.HUNTING); }
            default -> { }
        }
    }

    @Override
    protected void think(float dt, Player player, EchoVision vision) {
        switch (state) {
            case LISTENING -> {
                vel.setZero();
                // Long silence soothes it
                if (stateTimer > 4f && alertness < 0.05f) gotoState(State.IDLE);
            }
            case IDLE -> {
                vel.setZero();
                if (stateTimer > 6f) gotoState(State.PATROL);
            }
            case PATROL -> {
                // slow aimless drift
                if (stateTimer < 0.05f) {
                    targetPos.set(pos.x + (float) Math.random() * 64 - 32,
                                  pos.y + (float) Math.random() * 64 - 32);
                    hasTarget = true;
                }
                if (hasTarget) {
                    moveToward(targetPos.x, targetPos.y, 12f, dt);
                    if (pos.dst(targetPos) < 6f) { vel.setZero(); hasTarget = false; }
                }
                if (stateTimer > 8f) gotoState(State.LISTENING);
            }
            case INVESTIGATING -> {
                if (hasTarget) {
                    moveToward(targetPos.x, targetPos.y, INVESTIGATE_SPEED, dt);
                    if (pos.dst(targetPos) < 8f) {
                        hasTarget = false;
                        vel.setZero();
                        gotoState(State.SEARCHING);
                    }
                } else gotoState(State.SEARCHING);
            }
            case HUNTING -> {
                // Rush to last known player position; contact damage if truly there
                moveToward(lastKnownPlayer.x, lastKnownPlayer.y, HUNT_SPEED, dt);
                if (playerLocated && pos.dst(player.pos) < attackRange) tryAttack(player, dt);
                if (pos.dst(lastKnownPlayer) < 10f || stateTimer > 5f) {
                    playerLocated = false;
                    gotoState(State.SEARCHING);
                }
            }
            case SEARCHING -> {
                vel.setZero();
                if (stateTimer > 3.5f) {
                    alertness *= 0.4f;
                    gotoState(alertness > 0.15f ? State.INVESTIGATING : State.LISTENING);
                }
            }
            default -> vel.setZero();
        }
        decay(dt, 0.025f);
    }
}
