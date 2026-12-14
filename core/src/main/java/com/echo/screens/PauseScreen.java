package com.echo.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.echo.EchoGame;

import java.util.function.BooleanSupplier;

/** Pause overlay: resume / save checkpoint / volume / quit to menu. */
public class PauseScreen implements ScreenManager.Screen {
    private final EchoGame game;
    private final Runnable onResume;
    private final BooleanSupplier onSave;
    private int selected;
    private final String[] items = { "CONTINUAR", "SALVAR CHECKPOINT", "VOLUME: 100%", "SAIR PARA O MENU" };
    private BitmapFont font;
    private String toast;

    public PauseScreen(EchoGame game, Runnable onResume, BooleanSupplier onSave) {
        this.game = game;
        this.onResume = onResume;
        this.onSave = onSave;
        refreshVolumeLabel();
    }

    private void refreshVolumeLabel() {
        items[2] = "VOLUME: " + Math.round(game.getAudio().getMasterVolume() * 100) + "%";
    }

    @Override public void show() { }

    @Override public void update(float dt) {
        boolean navDown = Gdx.input.isKeyJustPressed(Input.Keys.DOWN) || Gdx.input.isKeyJustPressed(Input.Keys.S);
        boolean navUp   = Gdx.input.isKeyJustPressed(Input.Keys.UP) || Gdx.input.isKeyJustPressed(Input.Keys.W);
        boolean confirm = Gdx.input.isKeyJustPressed(Input.Keys.ENTER) || Gdx.input.isKeyJustPressed(Input.Keys.SPACE);

        if (navDown) { selected = (selected + 1) % items.length; game.getAudio().play("ui_hover"); }
        if (navUp)   { selected = (selected - 1 + items.length) % items.length; game.getAudio().play("ui_hover"); }

        if (selected == 2 && (Gdx.input.isKeyJustPressed(Input.Keys.LEFT)
                || Gdx.input.isKeyJustPressed(Input.Keys.RIGHT))) {
            float delta = Gdx.input.isKeyJustPressed(Input.Keys.LEFT) ? -0.25f : 0.25f;
            float volume = Math.max(0f, Math.min(1f, game.getAudio().getMasterVolume() + delta));
            game.getAudio().setVolumes(volume, game.getAudio().getSfxVolume());
            refreshVolumeLabel();
            game.getAudio().play("ui_hover");
        }

        if (confirm) {
            game.getAudio().play("ui_click");
            switch (selected) {
                case 0 -> close();
                case 1 -> toast = onSave.getAsBoolean() ? "Checkpoint salvo" : "Falha ao salvar";
                case 3 -> {
                    onResume.run();
                    game.getScreenManager().pop(); // pause
                    game.getScreenManager().pop(); // game — back to menu
                }
                default -> { }
            }
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) close();
    }

    private void close() {
        onResume.run();
        game.getScreenManager().pop();
    }

    @Override public void render(SpriteBatch batch, OrthographicCamera camera) {
        camera.setToOrtho(false, EchoGame.VIRTUAL_W, EchoGame.VIRTUAL_H);
        camera.update();
        batch.setProjectionMatrix(camera.combined);
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        batch.begin();
        batch.setColor(0f, 0f, 0.03f, 0.8f);
        batch.draw(EchoGame.whitePixel(), 0, 0, EchoGame.VIRTUAL_W, EchoGame.VIRTUAL_H);
        batch.setColor(1f, 1f, 1f, 1f);

        if (font == null) font = UiFont.create();
        float y = EchoGame.VIRTUAL_H / 2f + 30;
        font.setColor(0.39f, 0.96f, 0.9f, 1);
        font.draw(batch, "PAUSADO", EchoGame.VIRTUAL_W / 2f - 24, y);
        y -= 24;
        for (int i = 0; i < items.length; i++) {
            if (i == selected) font.setColor(0.39f, 0.96f, 0.9f, 1);
            else font.setColor(0.7f, 0.75f, 0.85f, 1);
            font.draw(batch, (i == selected ? "> " : "  ") + items[i],
                    EchoGame.VIRTUAL_W / 2f - 58, y);
            y -= 14;
        }
        if (toast != null) {
            font.setColor(1f, 0.85f, 0.4f, 1);
            font.draw(batch, toast, EchoGame.VIRTUAL_W / 2f - 58, y - 6);
        }
        batch.end();
    }

    @Override public void resize(int w, int h) { }
    @Override public void dispose() { if (font != null) font.dispose(); }
}
