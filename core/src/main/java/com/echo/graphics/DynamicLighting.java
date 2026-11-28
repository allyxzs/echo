package com.echo.graphics;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

public class DynamicLighting {
    private final FrameBuffer lightFbo;
    private final ShaderProgram lightShader;
    private final Array<Light> lights = new Array<>();
    private float ambient = 0.06f;

    public static class Light {
        public final Vector2 pos = new Vector2();
        public float radius;
        public Color color;
        public float intensity;
        public boolean flicker;
        public float phase;
    }

    public DynamicLighting() {
        lightFbo = new FrameBuffer(Pixmap.Format.RGBA8888, 320, 180, false);
        ShaderProgram.pedantic = false;
        lightShader = new ShaderProgram(
            Gdx.files.internal("shaders/light.vert"),
            Gdx.files.internal("shaders/light.frag")
        );
        if (!lightShader.isCompiled()) throw new IllegalStateException(lightShader.getLog());
    }

    public Light addLight(float x, float y, float radius, Color c, float intensity, boolean flicker) {
        Light l = new Light();
        l.pos.set(x, y); l.radius = radius; l.color = new Color(c);
        l.intensity = intensity; l.flicker = flicker; l.phase = (float) Math.random() * 6.28f;
        lights.add(l);
        return l;
    }

    public void update(float dt) {
        for (Light l : lights) {
            if (l.flicker) {
                l.phase += dt * 8f;
                l.intensity = Math.max(0.2f, l.intensity + (float)(Math.random() - 0.5) * 0.04f);
            }
        }
    }

    public void begin(SpriteBatch batch, OrthographicCamera camera) {
        lightFbo.begin();
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
    }

    public void end(SpriteBatch batch, OrthographicCamera camera) {
        lightFbo.end();
    }

    public FrameBuffer getFbo() { return lightFbo; }
    public Array<Light> getLights() { return lights; }
    public float getAmbient() { return ambient; }
    public void setAmbient(float a) { ambient = a; }

    public void dispose() { lightFbo.dispose(); lightShader.dispose(); }
}
