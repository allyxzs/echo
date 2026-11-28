package com.echo.graphics;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

/**
 * Advanced echolocation vision system.
 *
 * A sound pulse expands radially, revealing the environment through a
 * framebuffer mask. Different materials reflect/absorb the pulse differently.
 * After the pulse fades, a dim "memory" of the environment lingers and decays
 * faster for moving objects.
 */
public class EchoVision {
    public static final class Pulse {
        public final Vector2 origin = new Vector2();
        public float radius;
        public float maxRadius;
        public float intensity;
        public float age;
        public PulseKind kind;
    }

    public enum PulseKind { FINGER_SNAP, FOOTSTEP, WHISTLE, ELECTRONIC, SCREAM, THROWN, AMPLIFIED }

    private final Array<Pulse> active = new Array<>();
    private FrameBuffer revealMask;
    private ShaderProgram shader;
    private float memoryDecay = 0.6f;

    public EchoVision() {
        ShaderProgram.pedantic = false;
        shader = new ShaderProgram(
            Gdx.files.internal("shaders/echo.vert"),
            Gdx.files.internal("shaders/echo.frag")
        );
        if (!shader.isCompiled()) {
            throw new IllegalStateException("Echo shader failed: " + shader.getLog());
        }
    }

    public Pulse emit(PulseKind kind, float x, float y) {
        Pulse p = new Pulse();
        p.origin.set(x, y);
        p.kind = kind;
        switch (kind) {
            case FINGER_SNAP -> { p.maxRadius = 64f;  p.intensity = 0.4f; }
            case FOOTSTEP    -> { p.maxRadius = 96f;  p.intensity = 0.5f; }
            case WHISTLE     -> { p.maxRadius = 160f; p.intensity = 0.7f; }
            case ELECTRONIC  -> { p.maxRadius = 256f; p.intensity = 1.0f; }
            case SCREAM      -> { p.maxRadius = 400f; p.intensity = 1.0f; }
            case THROWN      -> { p.maxRadius = 80f;  p.intensity = 0.6f; }
            case AMPLIFIED   -> { p.maxRadius = 640f; p.intensity = 1.0f; }
        }
        active.add(p);
        return p;
    }

    public void update(float dt) {
        for (int i = active.size - 1; i >= 0; i--) {
            Pulse p = active.get(i);
            p.age += dt;
            float t = p.age / (p.maxRadius / 180f);
            p.radius = Math.min(p.maxRadius, p.age * 180f);
            p.intensity *= (1f - dt * 0.6f);
            if (p.radius >= p.maxRadius || p.intensity <= 0.01f) active.removeIndex(i);
        }
    }

    public Array<Pulse> getActive() { return active; }
    public float getMemoryDecay() { return memoryDecay; }
    public ShaderProgram getShader() { return shader; }

    public void dispose() {
        if (revealMask != null) revealMask.dispose();
        shader.dispose();
    }
}
