package com.echo.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Array;
import com.echo.EchoGame;
import com.echo.audio.AudioManager;
import com.echo.systems.SaveSystem;

/**
 * Cinematic main menu: dark industrial backdrop (banner art), drifting dust
 * particles, occasional cyan echo pulses, a lurking silhouette and flicker.
 * Buttons: New Game / Continue / Settings / Extras / Credits / Exit.
 */
public class MainMenuScreen implements ScreenManager.Screen {
    private final EchoGame game;
    private final Array<Dust> dust = new Array<>();
    private float time;
    private float pulseTimer;     // random echo pulse on backdrop
    private float flicker;

    private final String[] items = { "NEW GAME", "CONTINUE", "SETTINGS", "EXTRAS", "CREDITS", "EXIT" };
    private int selected;
    private boolean settingsOpen, creditsOpen, extrasOpen;
    private String toast;

    private static class Dust { float x, y, vx, vy, size, alpha; }

    public MainMenuScreen(EchoGame game) {
        this.game = game;
        for (int i = 0; i < 40; i++) spawnDust(true);
    }

    private void spawnDust(boolean anywhere) {
        Dust d = new Dust();
        d.x = (float) Math.random() * EchoGame.VIRTUAL_W;
        d.y = anywhere ? (float) Math.random() * EchoGame.VIRTUAL_H : -4;
        d.vx = (float) (Math.random() - 0.5) * 3f;
        d.vy = 2f + (float) Math.random() * 4f;
        d.size = (float) Math.random() < 0.2f ? 2 : 1;
        d.alpha = 0.15f + (float) Math.random() * 0.35f;
        dust.add(d);
    }

    @Override public void show() { selected = 0; }

    @Override public void update(float dt) {
        time += dt;
        pulseTimer -= dt;
        if (pulseTimer <= 0) {
            pulseTimer = 3f + (float) Math.random() * 4f;
            game.getAudio().play("echo_pulse_electronic", 0, 0, 0.25f, 1f);
        }
        flicker = 0.85f + 0.15f * (float) Math.sin(time * 13.7) * (float) Math.random();

        for (Dust d : dust) {
            d.x += d.vx * dt; d.y += d.vy * dt;
            if (d.y > EchoGame.VIRTUAL_H + 4) { dust.removeValue(d, true); spawnDust(false); }
        }

        handleInput();
    }

    private void handleInput() {
        boolean navDown = Gdx.input.isKeyJustPressed(com.badlogic.gdx.Input.Keys.DOWN)
                       || Gdx.input.isKeyJustPressed(com.badlogic.gdx.Input.Keys.S);
        boolean navUp   = Gdx.input.isKeyJustPressed(com.badlogic.gdx.Input.Keys.UP)
                       || Gdx.input.isKeyJustPressed(com.badlogic.gdx.Input.Keys.W);
        boolean confirm = Gdx.input.isKeyJustPressed(com.badlogic.gdx.Input.Keys.ENTER)
                       || Gdx.input.isKeyJustPressed(com.badlogic.gdx.Input.Keys.SPACE);
        boolean back    = Gdx.input.isKeyJustPressed(com.badlogic.gdx.Input.Keys.ESCAPE);

        if (settingsOpen || creditsOpen || extrasOpen) {
            if (back || confirm) { settingsOpen = creditsOpen = extrasOpen = false; }
            return;
        }

        if (navDown) { selected = (selected + 1) % items.length; game.getAudio().play("ui_hover"); }
        if (navUp)   { selected = (selected - 1 + items.length) % items.length; game.getAudio().play("ui_hover"); }

        if (confirm) {
            game.getAudio().play("ui_click");
            switch (selected) {
                case 0 -> game.getScreenManager().push(new GameScreen(game, false));
                case 1 -> {
                    com.echo.systems.SaveData data = game.getSave().load();
                    if (data != null) game.getScreenManager().push(new GameScreen(game, data));
                    else { toast = "NO SAVED RUN FOUND"; toastTimer = 2f; }
                }
                case 2 -> settingsOpen = true;
                case 3 -> extrasOpen = true;
                case 4 -> creditsOpen = true;
                case 5 -> com.badlogic.gdx.Gdx.app.exit();
            }
        }
    }

    @Override public void render(SpriteBatch batch, OrthographicCamera camera) {
        Gdx.gl.glClearColor(0.012f, 0.02f, 0.035f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        batch.begin();

        // Backdrop: banner concept art (exists physically), darkened.
        if (game.getAssets().has("banner")) {
            Color c = batch.getColor();
            batch.setColor(0.5f * flicker, 0.55f * flicker, 0.65f * flicker, 1f);
            TextureRegion bg = game.getAssets().find("banner");
            batch.draw(bg, 0, 0, EchoGame.VIRTUAL_W, EchoGame.VIRTUAL_H);
            batch.setColor(c);
        }

        // Random cyan pulse rings on the backdrop
        float ringPhase = (time % 4f) / 4f;
        if (game.getAssets().has("pulse_0")) {
            float r = 40 + ringPhase * 120;
            float alpha = (1f - ringPhase) * 0.25f;
            Color c = batch.getColor();
            batch.setColor(0.39f, 0.96f, 0.9f, alpha);
            TextureRegion ring = game.getAssets().find("pulse_" + (int) (ringPhase * 3.99));
            batch.draw(ring, EchoGame.VIRTUAL_W * 0.32f - r, EchoGame.VIRTUAL_H * 0.4f - r, r * 2, r * 2);
            batch.setColor(c);
        }

        // Dust particles
        Color c = batch.getColor();
        for (Dust d : dust) {
            batch.setColor(0.8f, 0.85f, 0.9f, d.alpha * 0.4f);
            batch.draw(whitePixel(), d.x, d.y, d.size, d.size);
        }
        batch.setColor(c);

        // Silhouette lurking on the right edge
        if (game.getAssets().has("enemy_stalker")) {
            float sway = (float) Math.sin(time * 0.7) * 2f;
            batch.setColor(0.05f, 0.07f, 0.1f, 0.9f);
            TextureRegion st = game.getAssets().find("enemy_stalker");
            batch.draw(st, EchoGame.VIRTUAL_W - 44 + sway, 24, 32, 32);
            batch.setColor(c);
        }

        drawText(batch);
        batch.end();
    }

    private void drawText(SpriteBatch batch) {
        // Text rendering via the pixel font atlas (ui/font atlas may be absent —
        // fallback: draw text with BitmapFont).
        if (font == null) {
            font = new com.badlogic.gdx.graphics.g2d.BitmapFont(
                com.badlogic.gdx.Gdx.files.internal("assets/ui/font.fnt"),
                com.badlogic.gdx.Gdx.files.internal("assets/ui/font.png"), false);
        }
        float x = 24, y = EchoGame.VIRTUAL_H - 46;
        // Logo
        if (game.getAssets().has("logo_echo")) {
            TextureRegion logo = game.getAssets().find("logo_echo");
            batch.draw(logo, x - 6, EchoGame.VIRTUAL_H - 44, 128, 32);
            y -= 44;
        }
        font.setColor(0.55f, 0.65f, 0.75f, 1);
        font.draw(batch, "THE SOUND OF DARKNESS", x + 2, y); y -= 26;

        String[] shown = items.clone();
        boolean hasSave = game.getSave().hasSave();
        for (int i = 0; i < shown.length; i++) {
            boolean enabled = !(i == 1 && !hasSave);
            if (i == selected) font.setColor(0.39f, 0.96f, 0.9f, 1);
            else font.setColor(enabled ? 0.75f : 0.3f, enabled ? 0.8f : 0.32f, enabled ? 0.9f : 0.35f, 1);
            font.draw(batch, (i == selected ? "> " : "  ") + shown[i], x, y);
            y -= 14;
        }

        if (toast != null) {
            font.setColor(1f, 0.3f, 0.35f, 1);
            font.draw(batch, toast, x, 40);
            if (toastTimer <= 0) toast = null;
        }

        font.setColor(0.4f, 0.45f, 0.55f, 1);
        font.draw(batch, "v" + EchoGame.VERSION, EchoGame.VIRTUAL_W - 40, 14);
        font.draw(batch, "WASD move · SPACE snap · E whistle · Q pulse", x, 14);

        if (settingsOpen) {
            font.setColor(0.9f, 0.95f, 1f, 1);
            font.draw(batch, "SETTINGS — audio volume via in-game pause menu", 60, EchoGame.VIRTUAL_H / 2f + 8);
            font.draw(batch, "GRAPHICS presets: see docs/ART_DIRECTION.md", 60, EchoGame.VIRTUAL_H / 2f - 8);
        }
        if (creditsOpen) {
            font.setColor(0.9f, 0.95f, 1f, 1);
            font.draw(batch, "ECHO 2.0 — original pixel art, code and audio", 60, EchoGame.VIRTUAL_H / 2f + 8);
            font.draw(batch, "Built with LibGDX. MIT License.", 60, EchoGame.VIRTUAL_H / 2f - 8);
        }
        if (extrasOpen) {
            font.setColor(0.9f, 0.95f, 1f, 1);
            font.draw(batch, "EXTRAS — concept art in assets/artwork/", 60, EchoGame.VIRTUAL_H / 2f);
        }
    }

    private com.badlogic.gdx.graphics.g2d.BitmapFont font;
    private float toastTimer;

    private TextureRegion whitePixel() {
        // draw a white pixel via the 1x1 texture registered globally
        com.badlogic.gdx.graphics.Texture t = com.echo.EchoGame.whitePixel();
        return new com.badlogic.gdx.graphics.g2d.TextureRegion(t, 0, 0, 1, 1);
    }

    @Override public void resize(int w, int h) { }

    @Override public void dispose() {
        if (font != null) font.dispose();
    }
}
