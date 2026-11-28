package com.echo.entities;

import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.echo.graphics.EchoVision;

public class Player {
    public final Vector2 pos = new Vector2(32, 32);
    public final Vector2 vel = new Vector2();
    public float health = 100f;
    public float stamina = 100f;
    public float battery = 100f;
    public boolean crouching;
    public Direction facing = Direction.DOWN;

    public enum Direction { UP, DOWN, LEFT, RIGHT, UP_LEFT, UP_RIGHT, DOWN_LEFT, DOWN_RIGHT }

    private float animTime;
    private final Array<EchoVision.Pulse> recentPulses = new Array<>();

    public void update(float dt) {
        animTime += dt;
        if (crouching) stamina = Math.min(100f, stamina + dt * 12f);
        else stamina = Math.max(0f, stamina - vel.len() * dt * 2f);
        battery = Math.max(0f, battery - dt * 0.5f);
    }

    public void emit(EchoVision.PulseKind kind, EchoVision vision) {
        if (battery < 5f) return;
        float cost = switch (kind) {
            case FINGER_SNAP -> 1f;
            case FOOTSTEP -> 0f;
            case WHISTLE -> 4f;
            case ELECTRONIC -> 12f;
            case SCREAM -> 25f;
            case THROWN -> 2f;
            case AMPLIFIED -> 40f;
        };
        if (battery < cost) return;
        battery -= cost;
        vision.emit(kind, pos.x, pos.y);
    }

    public float getAnimTime() { return animTime; }
}
