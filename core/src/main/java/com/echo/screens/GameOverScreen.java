package com.echo.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.echo.EchoGame;

/** Game over — something found you. Retry restarts chapter from last checkpoint. */
public class GameOverScreen implements ScreenManager.Screen {
    private final EchoGame game;
    private float delay = 0.8f;

    public GameOverScreen(EchoGame game) { this.game = game; }

    @Override public void show() { game.getAudio().play("danger_alarm", 0.6f); }

    @Override public void update(float dt) {
        delay -= dt;
        if (delay <= 0 && (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)
            || Gdx.input.isKeyJustPressed(Input.Keys.SPACE))) {
            game.getScreenManager().pop();      // remove game over
            game.getScreenManager().pop();      // remove dead run
            game.getScreenManager().push(new GameScreen(game, false));
        }
    }

    @Override public void render(SpriteBatch batch, OrthographicCamera camera) {
        Gdx.gl.glClearColor(0.05f, 0.01f, 0.02f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        batch.begin();
        if (font == null) font = newFont();
        font.setColor(0.9f, 0.2f, 0.28f, 1);
        font.draw(batch, "IT FOUND YOU", EchoGame.VIRTUAL_W / 2f - 44, EchoGame.VIRTUAL_H / 2f + 10);
        font.setColor(0.6f, 0.65f, 0.75f, 1);
        font.draw(batch, "ENTER — wake again", EchoGame.VIRTUAL_W / 2f - 40, EchoGame.VIRTUAL_H / 2f - 14);
        batch.end();
    }

    private com.badlogic.gdx.graphics.g2d.BitmapFont font;
    private com.badlogic.gdx.graphics.g2d.BitmapFont newFont() {
        return new com.badlogic.gdx.graphics.g2d.BitmapFont(
            Gdx.files.internal("assets/ui/font.fnt"), Gdx.files.internal("assets/ui/font.png"), false);
    }

    @Override public void resize(int w, int h) { }
    @Override public void dispose() { if (font != null) font.dispose(); }
}
