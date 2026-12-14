package com.echo.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.echo.EchoGame;
import com.echo.systems.SaveData;

/** Game over — something found you. Retry reloads the last checkpoint. */
public class GameOverScreen implements ScreenManager.Screen {
    private final EchoGame game;
    private float delay = 0.8f;
    private BitmapFont font;

    public GameOverScreen(EchoGame game) { this.game = game; }

    @Override public void show() { game.getAudio().play("danger_alarm", 0.6f); }

    @Override public void update(float dt) {
        delay -= dt;
        if (delay > 0) return;
        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)
                || Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            SaveData data = game.getSave().load();
            game.getScreenManager().pop(); // game over
            game.getScreenManager().pop(); // dead run
            game.getScreenManager().push(data != null && !data.chapterComplete
                    ? new GameScreen(game, data)
                    : new GameScreen(game, true));
        } else if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.getScreenManager().pop(); // game over
            game.getScreenManager().pop(); // dead run — back to menu
        }
    }

    @Override public void render(SpriteBatch batch, OrthographicCamera camera) {
        camera.setToOrtho(false, EchoGame.VIRTUAL_W, EchoGame.VIRTUAL_H);
        camera.update();
        batch.setProjectionMatrix(camera.combined);
        Gdx.gl.glClearColor(0.05f, 0.01f, 0.02f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        batch.begin();
        if (font == null) font = UiFont.create();
        font.setColor(0.9f, 0.2f, 0.28f, 1);
        font.draw(batch, "ELE TE ENCONTROU", EchoGame.VIRTUAL_W / 2f - 52, EchoGame.VIRTUAL_H / 2f + 10);
        font.setColor(0.6f, 0.65f, 0.75f, 1);
        font.draw(batch, "ENTER — acordar de novo · ESC — menu",
                EchoGame.VIRTUAL_W / 2f - 88, EchoGame.VIRTUAL_H / 2f - 14);
        batch.end();
    }

    @Override public void resize(int w, int h) { }
    @Override public void dispose() { if (font != null) font.dispose(); }
}
