package com.echo.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Array;
import com.echo.EchoGame;
import com.echo.systems.SaveData;

/**
 * Main menu: dark industrial backdrop (banner art), drifting dust, echo
 * pulse rings and a lurking silhouette. Novo jogo / Continuar / Ajustes
 * (volume) / Créditos / Sair.
 */
public class MainMenuScreen implements ScreenManager.Screen {
    private final EchoGame game;
    private final Array<Dust> dust = new Array<>();
    private float time;
    private float pulseTimer;
    private float flicker = 1f;

    private final String[] items = { "NOVO JOGO", "CONTINUAR", "AJUSTES", "CRÉDITOS", "SAIR" };
    private int selected;
    private boolean settingsOpen, creditsOpen;
    private String toast;
    private float toastTimer;
    private BitmapFont font;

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
            game.getAudio().play("echo_pulse_electronic", 0.25f);
        }
        flicker = 0.85f + 0.15f * (float) Math.sin(time * 13.7) * (float) Math.random();

        // Index loop: removing/spawning during for-each corrupted iteration.
        for (int i = dust.size - 1; i >= 0; i--) {
            Dust d = dust.get(i);
            d.x += d.vx * dt; d.y += d.vy * dt;
            if (d.y > EchoGame.VIRTUAL_H + 4) {
                dust.removeIndex(i);
                spawnDust(false);
            }
        }

        if (toastTimer > 0f) {
            toastTimer -= dt;
            if (toastTimer <= 0f) toast = null;
        }

        handleInput();
    }

    private void handleInput() {
        boolean navDown = Gdx.input.isKeyJustPressed(Input.Keys.DOWN)
                       || Gdx.input.isKeyJustPressed(Input.Keys.S);
        boolean navUp   = Gdx.input.isKeyJustPressed(Input.Keys.UP)
                       || Gdx.input.isKeyJustPressed(Input.Keys.W);
        boolean confirm = Gdx.input.isKeyJustPressed(Input.Keys.ENTER)
                       || Gdx.input.isKeyJustPressed(Input.Keys.SPACE);
        boolean back    = Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE);

        if (settingsOpen) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.LEFT)
                    || Gdx.input.isKeyJustPressed(Input.Keys.RIGHT)) {
                float delta = Gdx.input.isKeyJustPressed(Input.Keys.LEFT) ? -0.25f : 0.25f;
                float volume = Math.max(0f, Math.min(1f,
                        game.getAudio().getMasterVolume() + delta));
                game.getAudio().setVolumes(volume, game.getAudio().getSfxVolume());
                game.getAudio().play("ui_hover");
            }
            if (back || confirm) settingsOpen = false;
            return;
        }
        if (creditsOpen) {
            if (back || confirm) creditsOpen = false;
            return;
        }

        if (navDown) { selected = (selected + 1) % items.length; game.getAudio().play("ui_hover"); }
        if (navUp)   { selected = (selected - 1 + items.length) % items.length; game.getAudio().play("ui_hover"); }

        if (confirm) {
            game.getAudio().play("ui_click");
            switch (selected) {
                case 0 -> game.getScreenManager().push(new GameScreen(game, true));
                case 1 -> {
                    SaveData data = game.getSave().load();
                    if (data == null) {
                        toast = "NENHUM SAVE ENCONTRADO"; toastTimer = 2f;
                    } else if (data.chapterComplete) {
                        toast = "CAPÍTULO COMPLETO — COMECE UM NOVO JOGO"; toastTimer = 2.5f;
                    } else {
                        game.getScreenManager().push(new GameScreen(game, data));
                    }
                }
                case 2 -> settingsOpen = true;
                case 3 -> creditsOpen = true;
                case 4 -> Gdx.app.exit();
                default -> { }
            }
        }
    }

    @Override public void render(SpriteBatch batch, OrthographicCamera camera) {
        camera.setToOrtho(false, EchoGame.VIRTUAL_W, EchoGame.VIRTUAL_H);
        camera.update();
        batch.setProjectionMatrix(camera.combined);
        Gdx.gl.glClearColor(0.012f, 0.02f, 0.035f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        batch.begin();

        if (game.getAssets().has("banner")) {
            batch.setColor(0.5f * flicker, 0.55f * flicker, 0.65f * flicker, 1f);
            batch.draw(game.getAssets().find("banner"), 0, 0,
                    EchoGame.VIRTUAL_W, EchoGame.VIRTUAL_H);
            batch.setColor(Color.WHITE);
        }

        float ringPhase = (time % 4f) / 4f;
        if (game.getAssets().has("pulse_0")) {
            float r = 40 + ringPhase * 120;
            float alpha = (1f - ringPhase) * 0.25f;
            batch.setColor(0.39f, 0.96f, 0.9f, alpha);
            TextureRegion ring = game.getAssets().find("pulse_" + (int) (ringPhase * 3.99));
            batch.draw(ring, EchoGame.VIRTUAL_W * 0.32f - r,
                    EchoGame.VIRTUAL_H * 0.4f - r, r * 2, r * 2);
            batch.setColor(Color.WHITE);
        }

        for (Dust d : dust) {
            batch.setColor(0.8f, 0.85f, 0.9f, d.alpha * 0.4f);
            batch.draw(EchoGame.whitePixel(), d.x, d.y, d.size, d.size);
        }
        batch.setColor(Color.WHITE);

        if (game.getAssets().has("enemy_stalker")) {
            float sway = (float) Math.sin(time * 0.7) * 2f;
            batch.setColor(0.05f, 0.07f, 0.1f, 0.9f);
            batch.draw(game.getAssets().find("enemy_stalker"),
                    EchoGame.VIRTUAL_W - 44 + sway, 24, 32, 32);
            batch.setColor(Color.WHITE);
        }

        drawText(batch);
        batch.end();
    }

    private void drawText(SpriteBatch batch) {
        if (font == null) font = UiFont.create();
        float x = 24, y = EchoGame.VIRTUAL_H - 46;
        if (game.getAssets().has("logo_echo")) {
            batch.draw(game.getAssets().find("logo_echo"), x - 6,
                    EchoGame.VIRTUAL_H - 44, 128, 32);
            y -= 44;
        }
        font.setColor(0.55f, 0.65f, 0.75f, 1);
        font.draw(batch, "O SOM DA ESCURIDÃO", x + 2, y); y -= 26;

        boolean hasSave = game.getSave().hasSave();
        for (int i = 0; i < items.length; i++) {
            boolean enabled = !(i == 1 && !hasSave);
            if (i == selected) font.setColor(0.39f, 0.96f, 0.9f, 1);
            else font.setColor(enabled ? 0.75f : 0.3f, enabled ? 0.8f : 0.32f,
                    enabled ? 0.9f : 0.35f, 1);
            font.draw(batch, (i == selected ? "> " : "  ") + items[i], x, y);
            y -= 14;
        }

        if (toast != null) {
            font.setColor(1f, 0.3f, 0.35f, 1);
            font.draw(batch, toast, x, 40);
        }

        font.setColor(0.4f, 0.45f, 0.55f, 1);
        font.draw(batch, "v" + EchoGame.VERSION, EchoGame.VIRTUAL_W - 40, 14);
        font.draw(batch, "WASD mover · Espaço estalo · E assobio · Q pulso", x, 14);

        if (settingsOpen) {
            font.setColor(0.9f, 0.95f, 1f, 1);
            font.draw(batch, "AJUSTES — volume: "
                    + Math.round(game.getAudio().getMasterVolume() * 100)
                    + "%  (←/→ ajusta, ESC volta)", 60, EchoGame.VIRTUAL_H / 2f + 8);
        }
        if (creditsOpen) {
            font.setColor(0.9f, 0.95f, 1f, 1);
            font.draw(batch, "ECHO " + EchoGame.VERSION + " — arte, código e áudio originais",
                    60, EchoGame.VIRTUAL_H / 2f + 8);
            font.draw(batch, "Feito com LibGDX. Licença MIT.", 60, EchoGame.VIRTUAL_H / 2f - 8);
        }
    }

    @Override public void resize(int w, int h) { }

    @Override public void dispose() {
        if (font != null) font.dispose();
    }
}
