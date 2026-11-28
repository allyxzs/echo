package com.echo.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.echo.EchoGame;

/** Chapter complete — "The Awakening". Credits the vertical slice. */
public class ChapterCompleteScreen implements ScreenManager.Screen {
    private final EchoGame game;
    private float delay = 1f;

    public ChapterCompleteScreen(EchoGame game) { this.game = game; }

    @Override public void show() { game.getAudio().play("echo_amplified", 0.7f); }

    @Override public void update(float dt) {
        delay -= dt;
        if (delay <= 0 && Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            game.getScreenManager().pop(); // close this
            game.getScreenManager().pop(); // close game — back to menu
        }
    }

    @Override public void render(SpriteBatch batch, OrthographicCamera camera) {
        Gdx.gl.glClearColor(0.01f, 0.03f, 0.04f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        batch.begin();
        if (font == null) font = newFont();
        font.setColor(0.39f, 0.96f, 0.9f, 1);
        font.draw(batch, "CHAPTER 1 COMPLETE", EchoGame.VIRTUAL_W / 2f - 62, EchoGame.VIRTUAL_H / 2f + 20);
        font.setColor(0.75f, 0.8f, 0.9f, 1);
        font.draw(batch, "THE AWAKENING", EchoGame.VIRTUAL_W / 2f - 40, EchoGame.VIRTUAL_H / 2f + 4);
        font.setColor(0.5f, 0.55f, 0.65f, 1);
        font.draw(batch, "Chapters 2-6 in development.", EchoGame.VIRTUAL_W / 2f - 66, EchoGame.VIRTUAL_H / 2f - 16);
        font.draw(batch, "ENTER — return", EchoGame.VIRTUAL_W / 2f - 32, EchoGame.VIRTUAL_H / 2f - 32);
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
