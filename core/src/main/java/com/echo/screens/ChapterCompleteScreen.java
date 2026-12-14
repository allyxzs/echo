package com.echo.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.echo.EchoGame;

/** Chapter complete — "The Awakening". */
public class ChapterCompleteScreen implements ScreenManager.Screen {
    private final EchoGame game;
    private float delay = 1f;
    private BitmapFont font;

    public ChapterCompleteScreen(EchoGame game) { this.game = game; }

    @Override public void show() { game.getAudio().play("echo_amplified", 0.7f); }

    @Override public void update(float dt) {
        delay -= dt;
        if (delay <= 0 && (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)
                || Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE))) {
            game.getScreenManager().pop(); // this screen
            game.getScreenManager().pop(); // game — back to menu
        }
    }

    @Override public void render(SpriteBatch batch, OrthographicCamera camera) {
        camera.setToOrtho(false, EchoGame.VIRTUAL_W, EchoGame.VIRTUAL_H);
        camera.update();
        batch.setProjectionMatrix(camera.combined);
        Gdx.gl.glClearColor(0.01f, 0.03f, 0.04f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        batch.begin();
        if (font == null) font = UiFont.create();
        font.setColor(0.39f, 0.96f, 0.9f, 1);
        font.draw(batch, "CAPÍTULO 1 COMPLETO", EchoGame.VIRTUAL_W / 2f - 62, EchoGame.VIRTUAL_H / 2f + 20);
        font.setColor(0.75f, 0.8f, 0.9f, 1);
        font.draw(batch, "O DESPERTAR", EchoGame.VIRTUAL_W / 2f - 34, EchoGame.VIRTUAL_H / 2f + 4);
        font.setColor(0.5f, 0.55f, 0.65f, 1);
        font.draw(batch, "Você saiu do setor. O silêncio, não.", EchoGame.VIRTUAL_W / 2f - 82, EchoGame.VIRTUAL_H / 2f - 16);
        font.draw(batch, "ENTER — voltar", EchoGame.VIRTUAL_W / 2f - 38, EchoGame.VIRTUAL_H / 2f - 32);
        batch.end();
    }

    @Override public void resize(int w, int h) { }
    @Override public void dispose() { if (font != null) font.dispose(); }
}
