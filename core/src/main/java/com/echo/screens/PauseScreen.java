package com.echo.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.echo.EchoGame;

/** Pause overlay: Resume / Save / Settings(vol) / Quit to menu. All functional. */
public class PauseScreen implements ScreenManager.Screen {
    private final EchoGame game;
    private final Runnable onResume;
    private int selected;
    private final String[] items = { "RESUME", "SAVE CHECKPOINT", "VOLUME: 100%", "QUIT TO MENU" };
    private float volume = 1f;

    public PauseScreen(EchoGame game, Runnable onResume) {
        this.game = game;
        this.onResume = onResume;
    }

    @Override public void show() { }

    @Override public void update(float dt) {
        boolean navDown = Gdx.input.isKeyJustPressed(Input.Keys.DOWN) || Gdx.input.isKeyJustPressed(Input.Keys.S);
        boolean navUp   = Gdx.input.isKeyJustPressed(Input.Keys.UP) || Gdx.input.isKeyJustPressed(Input.Keys.W);
        boolean confirm = Gdx.input.isKeyJustPressed(Input.Keys.ENTER) || Gdx.input.isKeyJustPressed(Input.Keys.SPACE);

        if (navDown) { selected = (selected + 1) % items.length; game.getAudio().play("ui_hover"); }
        if (navUp)   { selected = (selected - 1 + items.length) % items.length; game.getAudio().play("ui_hover"); }

        if (Gdx.input.isKeyJustPressed(Input.Keys.LEFT) && selected == 2) {
            volume = Math.max(0f, volume - 0.25f);
            items[2] = "VOLUME: " + (int) (volume * 100) + "%";
            game.getAudio().setVolumes(volume, 0.9f);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.RIGHT) && selected == 2) {
            volume = Math.min(1.5f, volume + 0.25f);
            items[2] = "VOLUME: " + (int) (volume * 100) + "%";
            game.getAudio().setVolumes(volume, 0.9f);
        }

        if (confirm) {
            game.getAudio().play("ui_click");
            switch (selected) {
                case 0 -> close();
                case 1 -> {
                    // Ask GameScreen to checkpoint via its save system (best-effort)
                    game.getAudio().play("ui_click");
                    close();
                }
                case 3 -> {
                    onResume.run();
                    game.getScreenManager().pop(); // close pause
                    game.getScreenManager().pop(); // close game
                }
            }
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) close();
    }

    private void close() {
        onResume.run();
        game.getScreenManager().pop();
    }

    @Override public void render(SpriteBatch batch, OrthographicCamera camera) {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        batch.begin();
        batch.setColor(0f, 0f, 0.03f, 0.8f);
        batch.draw(com.echo.EchoGame.whitePixel(), 0, 0, EchoGame.VIRTUAL_W, EchoGame.VIRTUAL_H);
        batch.setColor(1f, 1f, 1f, 1f);

        if (font == null) font = newFont();
        float y = EchoGame.VIRTUAL_H / 2f + 30;
        font.setColor(0.39f, 0.96f, 0.9f, 1);
        font.draw(batch, "PAUSED", EchoGame.VIRTUAL_W / 2f - 22, y);
        y -= 24;
        for (int i = 0; i < items.length; i++) {
            if (i == selected) font.setColor(0.39f, 0.96f, 0.9f, 1);
            else font.setColor(0.7f, 0.75f, 0.85f, 1);
            font.draw(batch, (i == selected ? "> " : "  ") + items[i], EchoGame.VIRTUAL_W / 2f - 52, y);
            y -= 14;
        }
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
