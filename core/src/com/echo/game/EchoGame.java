package com.echo.game;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.math.Vector2;

public class EchoGame extends ApplicationAdapter {
    private SpriteBatch batch;
    private OrthographicCamera camera;
    private Sound echoSound;
    private float revealRadius = 0f;
    private float decay = 80f;

    @Override
    public void create() {
        batch = new SpriteBatch();
        camera = new OrthographicCamera();
        camera.setToOrtho(false, 800, 600);
        echoSound = Gdx.audio.newSound(Gdx.files.internal("echo.wav"));
    }

    @Override
    public void render() {
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        if (Gdx.input.isTouched()) {
            revealRadius = 200f;
            echoSound.play(1.0f, 1.0f, 0f); // espacial via OpenAL
        }
        revealRadius = Math.max(0, revealRadius - decay * Gdx.graphics.getDeltaTime());
        camera.update();
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        // desenha ambiente dentro de revealRadius (ecolocalização)
        batch.end();
    }

    @Override
    public void dispose() {
        batch.dispose();
        echoSound.dispose();
    }
}