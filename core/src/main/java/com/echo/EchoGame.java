package com.echo;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.echo.audio.AudioManager;
import com.echo.graphics.DynamicLighting;
import com.echo.graphics.EchoVision;
import com.echo.input.InputController;
import com.echo.screens.GameScreen;
import com.echo.screens.MainMenuScreen;
import com.echo.screens.ScreenManager;
import com.echo.systems.SaveSystem;

public class EchoGame extends ApplicationAdapter {
    public static final int VIRTUAL_W = 320;
    public static final int VIRTUAL_H = 180;

    private SpriteBatch batch;
    private OrthographicCamera camera;
    private FitViewport viewport;
    private ScreenManager screenManager;
    private AudioManager audio;
    private EchoVision echoVision;
    private DynamicLighting lighting;
    private InputController input;
    private SaveSystem save;

    @Override
    public void create() {
        batch = new SpriteBatch();
        camera = new OrthographicCamera();
        viewport = new FitViewport(VIRTUAL_W, VIRTUAL_H, camera);
        viewport.apply();

        audio = new AudioManager();
        echoVision = new EchoVision();
        lighting = new DynamicLighting();
        input = new InputController();
        save = new SaveSystem();

        screenManager = new ScreenManager(this);
        screenManager.push(new MainMenuScreen(this));
    }

    @Override
    public void render() {
        Gdx.gl.glClearColor(0.02f, 0.03f, 0.05f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT | GL20.GL_DEPTH_BUFFER_BIT);
        float dt = Gdx.graphics.getDeltaTime();
        screenManager.update(dt);
        screenManager.render(batch, camera);
    }

    @Override
    public void resize(int w, int h) { viewport.update(w, h, true); }

    @Override
    public void dispose() {
        screenManager.dispose();
        audio.dispose();
        echoVision.dispose();
        lighting.dispose();
        batch.dispose();
    }

    public SpriteBatch getBatch() { return batch; }
    public OrthographicCamera getCamera() { return camera; }
    public FitViewport getViewport() { return viewport; }
    public AudioManager getAudio() { return audio; }
    public EchoVision getEchoVision() { return echoVision; }
    public DynamicLighting getLighting() { return lighting; }
    public InputController getInput() { return input; }
    public SaveSystem getSave() { return save; }
    public ScreenManager getScreenManager() { return screenManager; }
}
