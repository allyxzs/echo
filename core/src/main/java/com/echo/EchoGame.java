package com.echo;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.echo.assets.Assets;
import com.echo.audio.AudioManager;
import com.echo.screens.GameScreen;
import com.echo.screens.MainMenuScreen;
import com.echo.screens.ScreenManager;
import com.echo.systems.SaveSystem;

/**
 * ECHO 2.2.0 — entrypoint. Virtual resolution 320x180 with nearest-neighbor
 * upscaling (pixel-perfect integer scaling where possible).
 */
public class EchoGame extends ApplicationAdapter {
    public static final int VIRTUAL_W = 320;
    public static final int VIRTUAL_H = 180;
    public static final String VERSION = "2.2.0";

    private SpriteBatch batch;
    private OrthographicCamera camera;
    private FitViewport viewport;

    private Assets assets;
    private AudioManager audio;
    private ScreenManager screens;
    private SaveSystem save;

    @Override
    public void create() {
        batch = new SpriteBatch();
        camera = new OrthographicCamera();
        viewport = new FitViewport(VIRTUAL_W, VIRTUAL_H, camera);
        camera.setToOrtho(false, VIRTUAL_W, VIRTUAL_H);

        assets = new Assets();
        assets.loadAll();

        // 1x1 white pixel for UI bars / overlays
        com.badlogic.gdx.graphics.Pixmap pm =
            new com.badlogic.gdx.graphics.Pixmap(1, 1, com.badlogic.gdx.graphics.Pixmap.Format.RGBA8888);
        pm.setColor(1f, 1f, 1f, 1f);
        pm.fill();
        com.badlogic.gdx.graphics.Texture white =
            new com.badlogic.gdx.graphics.Texture(pm);
        white.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        pm.dispose();
        registerWhitePixel(white);

        audio = new AudioManager();
        save = new SaveSystem();
        screens = new ScreenManager();
        screens.push(new MainMenuScreen(this));
    }

    private static com.badlogic.gdx.graphics.Texture whitePixel;

    private static void registerWhitePixel(com.badlogic.gdx.graphics.Texture t) {
        whitePixel = t;
    }

    /** Global white 1x1 pixel (Nearest) used for bars and overlays. */
    public static com.badlogic.gdx.graphics.Texture whitePixel() {
        return whitePixel;
    }

    @Override
    public void render() {
        Gdx.gl.glClearColor(0.012f, 0.02f, 0.035f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        float dt = Math.min(Gdx.graphics.getDeltaTime(), 1 / 20f); // clamp for pauses
        screens.update(dt);
        camera.update();
        batch.setProjectionMatrix(camera.combined);
        screens.render(batch, camera);
    }

    @Override
    public void resize(int w, int h) {
        viewport.update(w, h);
        screens.resize(w, h);
    }

    @Override
    public void dispose() {
        screens.dispose();
        assets.dispose();
        audio.dispose();
        batch.dispose();
        if (whitePixel != null) whitePixel.dispose();
    }

    public Assets getAssets() { return assets; }
    public AudioManager getAudio() { return audio; }
    public ScreenManager getScreenManager() { return screens; }
    public SaveSystem getSave() { return save; }
    public SpriteBatch getBatch() { return batch; }
    public OrthographicCamera getCamera() { return camera; }
    public FitViewport getViewport() { return viewport; }
}
