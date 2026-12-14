package com.echo.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.echo.EchoGame;
import com.echo.ai.Enemy;
import com.echo.ai.EnemyManager;
import com.echo.ai.ListenerEnemy;
import com.echo.ai.StalkerEnemy;
import com.echo.entities.Player;
import com.echo.graphics.EchoVision;
import com.echo.input.InputController;
import com.echo.items.Inventory;
import com.echo.items.Inventory.Item;
import com.echo.props.Prop;
import com.echo.systems.SaveData;
import com.echo.systems.SaveSystem;
import com.echo.world.ChapterOne;
import com.echo.world.Pickup;
import com.echo.world.Tile;
import com.echo.world.TileType;
import com.echo.world.World;

/**
 * Chapter 1 — The Awakening. Objective chain: find the fuse in storage →
 * restart the generator → reach the sector exit. Checkpoints autosave on
 * fuse pickup and generator start; the pause menu can save manually.
 *
 * InputController.Host implementation: pulses, pause, inventory, interact.
 */
public class GameScreen implements ScreenManager.Screen, InputController.Host {
    private final EchoGame game;
    private final SaveSystem save;
    private final SaveData pendingLoad;

    // Simulation
    private World world;
    private Player player;
    private EchoVision vision;
    private EnemyManager enemies;
    private Inventory inventory;
    private InputController input;
    private Prop generator;
    private boolean built;

    // Chapter state
    private boolean generatorOn, exitUnlocked, chapterComplete, dead;
    private int objectiveIndex;
    private static final String[] OBJECTIVES = {
        "Encontre o fusível no depósito",
        "Religue o gerador de emergência",
        "Alcance a saída do setor",
        ""
    };

    private float playtime;
    private float heartbeatTimer, dangerLevel;
    private boolean paused, invOpen;
    private String toast;
    private float toastTimer;
    private BitmapFont font;

    // Thrown noisemaker in flight (lands, then emits THROWN there).
    private boolean throwActive;
    private float throwX, throwY, throwTimer;

    public GameScreen(EchoGame game, boolean freshStart) {
        this.game = game;
        this.save = game.getSave();
        this.pendingLoad = null;
        if (freshStart) save.deleteSave();
    }

    public GameScreen(EchoGame game, SaveData data) {
        this.game = game;
        this.save = game.getSave();
        this.pendingLoad = data;
    }

    @Override public void show() {
        if (built) return; // resume() handles returns; never rebuild the run
        built = true;
        ChapterOne.Layout layout = ChapterOne.build();
        world = layout.world;
        generator = layout.generator;
        player = new Player();
        player.pos.set(layout.spawnX, layout.spawnY);
        vision = new EchoVision(world);
        enemies = new EnemyManager(world);
        enemies.add(new StalkerEnemy(world, layout.stalkerX, layout.stalkerY));
        enemies.add(new ListenerEnemy(world, layout.listenerX, layout.listenerY));
        inventory = new Inventory();
        inventory.add(Item.MEDKIT, 1);
        inventory.add(Item.NOISEMAKER, 2);
        input = new InputController(this);
        if (pendingLoad != null) applySave(pendingLoad);
        flashToast("Espaço: estalo · X: interagir · Tab: inventário");
    }

    @Override public void resume() {
        paused = false;
    }

    // ------------------------------------------------------------------
    // Save / load
    // ------------------------------------------------------------------
    private void applySave(SaveData raw) {
        SaveData d = raw.sanitize(world.width * World.TILE, world.height * World.TILE);
        player.pos.set(d.playerX, d.playerY);
        if (world.bodyBlocked(player.pos.x, player.pos.y, Player.SIZE)) {
            // Never load embedded in a wall: fall back to the ward spawn.
            ChapterOne.Layout layout = ChapterOne.build();
            player.pos.set(layout.spawnX, layout.spawnY);
        }
        player.health = d.health;
        player.stamina = d.stamina;
        player.battery = d.battery;
        generatorOn = d.generatorOn;
        exitUnlocked = d.exitUnlocked;
        chapterComplete = d.chapterComplete;
        objectiveIndex = d.objectivesDone;
        playtime = d.playtimeSeconds;
        inventory.fromMap(d.items);
        for (Pickup p : world.getPickups()) {
            if (d.takenPickups.contains(p.id)) p.taken = true;
        }
        if (generatorOn) applyGeneratorPower();
        if (exitUnlocked) ChapterOne.unlockExit(world);
    }

    private SaveData captureSave() {
        SaveData d = new SaveData();
        d.playerX = player.pos.x; d.playerY = player.pos.y;
        d.health = player.health; d.stamina = player.stamina; d.battery = player.battery;
        d.generatorOn = generatorOn; d.exitUnlocked = exitUnlocked;
        d.chapterComplete = chapterComplete;
        d.objectivesDone = objectiveIndex;
        d.playtimeSeconds = (long) playtime;
        d.items = inventory.toMap();
        for (Pickup p : world.getPickups()) {
            if (p.taken) d.takenPickups.add(p.id);
        }
        return d;
    }

    /** Autosave/manual checkpoint. Returns true when the save landed. */
    public boolean checkpoint() {
        SaveSystem.SaveResult r = save.save(captureSave());
        if (!r.ok) flashToast("Falha ao salvar: " + r.error);
        return r.ok;
    }

    // ------------------------------------------------------------------
    // Update
    // ------------------------------------------------------------------
    @Override public void update(float dt) {
        if (paused || dead || chapterComplete) return;
        playtime += dt;

        input.pollActions();
        if (paused) return; // Esc this frame: freeze before simulating
        if (!invOpen) {
            Vector2 dir = input.pollDirection();
            player.update(dt, dir, input.pollMode(), world, vision);
        }

        vision.update(dt);
        world.update(dt);
        enemies.update(dt, player, vision);
        updateThrow(dt);
        checkExit();

        game.getAudio().setListener(player.pos.x, player.pos.y);
        dangerLevel = computeDanger();
        heartbeatTimer -= dt * (0.5f + dangerLevel * 1.6f);
        if (dangerLevel > 0.3f && heartbeatTimer <= 0) {
            heartbeatTimer = 1f;
            game.getAudio().play("danger_heartbeat", 0.3f + dangerLevel * 0.5f);
        }

        if (toastTimer > 0f) {
            toastTimer -= dt;
            if (toastTimer <= 0f) toast = null;
        }

        if (player.isDead() && !dead) {
            dead = true; // exactly once — 2.5.0 pushed a game-over per frame
            game.getScreenManager().push(new GameOverScreen(game));
        }

        if (MathUtils.random() < dt * 0.08f) {
            game.getAudio().play("ambient_drone", 0.5f);
        }
    }

    private float computeDanger() {
        float closest = Float.MAX_VALUE;
        for (Enemy e : enemies.all()) closest = Math.min(closest, e.pos.dst(player.pos));
        return MathUtils.clamp(1f - closest / 180f, 0f, 1f);
    }

    private void updateThrow(float dt) {
        if (!throwActive) return;
        throwTimer -= dt;
        if (throwTimer <= 0f) {
            throwActive = false;
            vision.emit(EchoVision.PulseKind.THROWN, throwX, throwY);
            game.getAudio().play("echo_thrown", throwX, throwY, 1f, 1f);
        }
    }

    private void checkExit() {
        if (!exitUnlocked || chapterComplete) return;
        int ptx = (int) Math.floor(player.pos.x / World.TILE);
        int pty = (int) Math.floor(player.pos.y / World.TILE);
        if (world.typeAt(ptx, pty) == TileType.EXIT) completeChapter();
    }

    private void applyGeneratorPower() {
        for (Prop p : world.getProps()) {
            if (p.kind == Prop.Kind.LIGHT_EMERGENCY) p.used = true;
        }
        generator.used = true;
    }

    private void completeChapter() {
        if (chapterComplete) return;
        chapterComplete = true;
        objectiveIndex = 3;
        checkpoint();
        game.getScreenManager().push(new ChapterCompleteScreen(game));
    }

    // ------------------------------------------------------------------
    // InputController.Host
    // ------------------------------------------------------------------
    @Override public void onPulse(EchoVision.PulseKind kind) {
        if (invOpen || dead) return;
        if (kind == EchoVision.PulseKind.FOOTSTEP) return; // auto only
        if (kind == EchoVision.PulseKind.THROWN) {
            throwNoisemaker();
            return;
        }
        if (kind == EchoVision.PulseKind.AMPLIFIED && !generatorOn) {
            flashToast("Pulso amplificado exige o gerador ligado");
            game.getAudio().play("ui_click", 0.3f);
            return;
        }
        boolean ok = player.emit(kind, vision);
        game.getAudio().play(audioFor(kind), ok ? 1f : 0.2f);
        if (!ok) flashToast("BATERIA BAIXA");
    }

    /** G: throw a noisemaker ahead; it lands ~64px away (stops at walls). */
    private void throwNoisemaker() {
        if (throwActive) return;
        if (!inventory.remove(Item.NOISEMAKER, 1)) {
            flashToast("Sem distratores");
            game.getAudio().play("ui_click", 0.3f);
            return;
        }
        float dx = switch (player.facing) {
            case LEFT -> -1f; case RIGHT -> 1f; default -> 0f;
        };
        float dy = switch (player.facing) {
            case UP -> 1f; case DOWN -> -1f; default -> 0f;
        };
        float lx = player.pos.x, ly = player.pos.y;
        for (float d = 8f; d <= 64f; d += 8f) {
            float nx = player.pos.x + dx * d, ny = player.pos.y + dy * d;
            if (world.blocksMovement(nx, ny)) break;
            lx = nx; ly = ny;
        }
        throwX = lx; throwY = ly; throwTimer = 0.45f; throwActive = true;
    }

    private String audioFor(EchoVision.PulseKind k) {
        return switch (k) {
            case FINGER_SNAP -> "echo_finger_snap";
            case WHISTLE -> "echo_whistle";
            case ELECTRONIC -> "echo_pulse_electronic";
            case SCREAM -> "echo_scream";
            case THROWN -> "echo_thrown";
            case AMPLIFIED -> "echo_amplified";
            default -> "echo_finger_snap";
        };
    }

    @Override public void onPause() {
        if (chapterComplete || dead) return;
        paused = true;
        game.getScreenManager().push(new PauseScreen(game, this::resume, this::checkpoint));
    }

    @Override public void onInteract() {
        if (invOpen || dead) return;
        // Nearest pickup in reach wins.
        Pickup nearest = null;
        float best = 26f;
        for (Pickup p : world.getPickups()) {
            if (p.taken) continue;
            float d = player.pos.dst(p.x, p.y);
            if (d < best) { best = d; nearest = p; }
        }
        if (nearest != null) {
            nearest.taken = true;
            inventory.add(nearest.item, nearest.count);
            game.getAudio().play("ui_click", 0.8f);
            flashToast("Pegou: " + nearest.item.name
                    + (nearest.count > 1 ? " x" + nearest.count : ""));
            if (nearest.item == Item.FUSE) {
                objectiveIndex = Math.max(objectiveIndex, 1);
                checkpoint(); // autosave: the fuse run is a real checkpoint
            }
            return;
        }
        // Generator
        if (player.pos.dst(generator.x, generator.y) < 30f) {
            if (generatorOn) {
                flashToast("O gerador já está ligado");
            } else if (inventory.remove(Item.FUSE, 1)) {
                generatorOn = true;
                exitUnlocked = true;
                applyGeneratorPower();
                ChapterOne.unlockExit(world);
                objectiveIndex = Math.max(objectiveIndex, 2);
                game.getAudio().play("echo_amplified", 0.8f);
                flashToast("Energia restaurada — a saída do setor abriu");
                checkpoint();
            } else {
                flashToast("Sem fusível. O depósito guarda um.");
                game.getAudio().play("ui_click", 0.3f);
            }
            return;
        }
        // Terminal lore
        for (Prop p : world.getProps()) {
            if (p.kind == Prop.Kind.TERMINAL && player.pos.dst(p.x, p.y) < 26f) {
                flashToast("REGISTRO E-09: \"Ele ouve o que você vê.\"");
                game.getAudio().play("ui_click", 0.5f);
                return;
            }
        }
    }

    @Override public void onInventory() {
        invOpen = !invOpen;
    }

    @Override public void onUseItem(Item item) {
        if (dead) return;
        if (inventory.use(item, player)) {
            game.getAudio().play("ui_click", 0.7f);
            flashToast(item.name + " usado");
        } else if (!inventory.has(item)) {
            flashToast("Sem " + item.name.toLowerCase());
        } else {
            flashToast(item == Item.MEDKIT ? "Vida já está cheia" : "Bateria já está cheia");
        }
    }

    private void flashToast(String msg) { toast = msg; toastTimer = 2.6f; }

    // ------------------------------------------------------------------
    // Render — layered: tiles (echo lit), props, pickups, enemies, player, FX, HUD
    // ------------------------------------------------------------------
    @Override public void render(SpriteBatch batch, OrthographicCamera camera) {
        Gdx.gl.glClearColor(0.02f, 0.03f, 0.05f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        camera.position.set(
            MathUtils.clamp(player.pos.x, EchoGame.VIRTUAL_W / 2f,
                    world.width * World.TILE - EchoGame.VIRTUAL_W / 2f),
            MathUtils.clamp(player.pos.y, EchoGame.VIRTUAL_H / 2f,
                    world.height * World.TILE - EchoGame.VIRTUAL_H / 2f),
            0);
        camera.update();
        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        int camTx = (int) (camera.position.x / World.TILE);
        int camTy = (int) (camera.position.y / World.TILE);
        int halfW = EchoGame.VIRTUAL_W / World.TILE / 2 + 2;
        int halfH = EchoGame.VIRTUAL_H / World.TILE / 2 + 2;
        for (int y = camTy - halfH; y <= camTy + halfH; y++) {
            for (int x = camTx - halfW; x <= camTx + halfW; x++) {
                Tile t = world.get(x, y);
                if (t == null || t.type == TileType.EMPTY) continue;
                float lum = MathUtils.clamp(t.reveal + t.memory * 0.4f + ambient(x, y), 0f, 1f);
                if (lum < 0.015f) continue;
                batch.setColor(lum, lum, lum * 1.06f, 1f);
                batch.draw(tileRegion(t), x * World.TILE, y * World.TILE);
            }
        }

        for (Prop p : world.getProps()) {
            int tx = (int) Math.floor(p.x / World.TILE);
            int ty = (int) Math.floor(p.y / World.TILE);
            Tile t = world.get(tx, ty);
            float lum = t == null ? 0 : MathUtils.clamp(
                    t.reveal + t.memory * 0.4f + ambient(tx, ty), 0f, 1f);
            if (p.kind == Prop.Kind.LIGHT_EMERGENCY) {
                // The lamp itself glows even in darkness (it is a light source).
                float flicker = p.used ? 0.9f
                        : 0.55f + 0.35f * (float) Math.sin(playtime * 9f + p.x);
                batch.setColor(1f, 0.35f, 0.3f, Math.max(lum, flicker));
                batch.draw(EchoGame.whitePixel(), p.x - 2, p.y - 2, 4, 4);
                continue;
            }
            if (lum < 0.02f) continue;
            if (p.kind == Prop.Kind.DEBRIS) {
                batch.setColor(lum * 0.5f, lum * 0.48f, lum * 0.45f, 1f);
                batch.draw(EchoGame.whitePixel(), p.x - 6, p.y - 3, 12, 5);
                batch.draw(EchoGame.whitePixel(), p.x - 3, p.y + 1, 7, 4);
                continue;
            }
            TextureRegion region = game.getAssets().propRegion(p, playtime);
            if (region == null) continue;
            batch.setColor(lum, lum, lum, 1f);
            float w = region.getRegionWidth(), h = region.getRegionHeight();
            batch.draw(region, p.x - w / 2f, p.y - h / 2f);
        }

        // Pickups: small glinting markers, visible through echo/memory.
        for (Pickup p : world.getPickups()) {
            if (p.taken) continue;
            int tx = (int) Math.floor(p.x / World.TILE);
            int ty = (int) Math.floor(p.y / World.TILE);
            Tile t = world.get(tx, ty);
            float lum = t == null ? 0 : MathUtils.clamp(
                    t.reveal + t.memory * 0.5f + ambient(tx, ty), 0f, 1f);
            if (lum < 0.03f) continue;
            float bob = (float) Math.sin(playtime * 4f + p.x) * 1.5f;
            Color c = switch (p.item) {
                case FUSE -> Color.valueOf("E5AE56");
                case MEDKIT -> Color.valueOf("FF354D");
                case BATTERY_PACK -> Color.valueOf("63F5E6");
                case LORE_DOCUMENT -> Color.valueOf("DCE5F0");
                default -> Color.valueOf("B56CFF");
            };
            batch.setColor(c.r * lum, c.g * lum, c.b * lum, 1f);
            batch.draw(EchoGame.whitePixel(), p.x - 3, p.y - 3 + bob, 6, 6);
            batch.setColor(0.05f, 0.07f, 0.1f, lum);
            batch.draw(EchoGame.whitePixel(), p.x - 1, p.y - 1 + bob, 2, 2);
        }

        for (Enemy e : enemies.all()) {
            int tx = (int) Math.floor(e.pos.x / World.TILE);
            int ty = (int) Math.floor(e.pos.y / World.TILE);
            Tile t = world.get(tx, ty);
            float lum = t == null ? 0 : MathUtils.clamp(t.reveal, 0f, 1f);
            if (lum < 0.03f) continue; // unseen in darkness
            batch.setColor(lum, lum * 0.9f, lum * 0.9f, 1f);
            String sprite;
            if (e instanceof ListenerEnemy) {
                sprite = ((int) (playtime * 3) % 2 == 0)
                        ? "enemy_listener_0" : "enemy_listener_1";
            } else if (e instanceof StalkerEnemy) {
                sprite = "enemy_stalker";
            } else {
                sprite = "enemy_resonant";
            }
            batch.draw(game.getAssets().find(sprite), e.pos.x - 16, e.pos.y - 16);
        }

        // Player (always slightly visible — own device glow)
        batch.setColor(0.85f, 0.9f, 0.95f, 1f);
        batch.draw(playerSprite(), player.pos.x - 16, player.pos.y - 16);
        batch.setColor(Color.WHITE);

        // Pulse rings (expanding wavefront)
        for (EchoVision.Pulse p : vision.getActive()) {
            float alpha = MathUtils.clamp(p.intensity * (1f - p.radius / p.maxRadius), 0f, 0.6f);
            batch.setColor(0.39f, 0.96f, 0.9f, alpha);
            int idx = MathUtils.clamp((int) (p.radius / p.maxRadius * 3.99f), 0, 3);
            float size = p.radius * 2f;
            batch.draw(game.getAssets().find("pulse_" + idx),
                    p.origin.x - p.radius, p.origin.y - p.radius, size, size);
        }
        batch.setColor(Color.WHITE);
        batch.end();

        // Screen-space UI
        camera.setToOrtho(false, EchoGame.VIRTUAL_W, EchoGame.VIRTUAL_H);
        camera.update();
        batch.setProjectionMatrix(camera.combined);
        renderHUD(batch);
    }

    private float ambient(int x, int y) {
        float best = 0f;
        for (Prop p : world.getProps()) {
            if (p.kind == Prop.Kind.LIGHT_EMERGENCY && p.lightRadius > 0) {
                float d = Vector2.dst(p.x, p.y, x * 16f + 8, y * 16f + 8);
                if (d < p.lightRadius) {
                    best = Math.max(best, 0.25f * (1f - d / p.lightRadius));
                }
            }
        }
        return best;
    }

    private TextureRegion tileRegion(Tile t) {
        return switch (t.type) {
            case WALL -> game.getAssets().find("wall_cracked");
            case DOOR_CLOSED, DOOR_OPEN -> game.getAssets().find("door_industrial");
            default -> game.getAssets().find("floor_metal");
        };
    }

    private TextureRegion playerSprite() {
        int frame = player.moving ? (int) ((playtime * 6) % 4) : 0;
        String dir = switch (player.facing) {
            case UP -> "up";
            case LEFT -> "left";
            case RIGHT -> "right";
            default -> "down";
        };
        String key = "player_" + dir + "_" + frame;
        return game.getAssets().has(key)
                ? game.getAssets().find(key)
                : game.getAssets().find("player_down_0");
    }

    private void renderHUD(SpriteBatch batch) {
        if (font == null) font = UiFont.create();
        batch.begin();
        bar(batch, 6, 6, 40, 3, player.health / 100f, Color.valueOf("FF354D"));
        bar(batch, 6, 12, 40, 3, player.battery / 100f, Color.valueOf("63F5E6"));
        bar(batch, 6, 18, 40, 3, player.stamina / 100f, Color.valueOf("E5AE56"));

        String obj = OBJECTIVES[Math.max(0, Math.min(objectiveIndex, OBJECTIVES.length - 1))];
        if (!obj.isEmpty()) {
            font.setColor(0.75f, 0.8f, 0.9f, 0.9f);
            font.draw(batch, "OBJETIVO: " + obj, 6, EchoGame.VIRTUAL_H - 6);
        }

        if (dangerLevel > 0.25f) {
            batch.setColor(1f, 0.2f, 0.3f, (dangerLevel - 0.25f) * 0.4f);
            batch.draw(EchoGame.whitePixel(), 0, 0, EchoGame.VIRTUAL_W, 2);
            batch.draw(EchoGame.whitePixel(), 0, EchoGame.VIRTUAL_H - 2, EchoGame.VIRTUAL_W, 2);
            batch.setColor(Color.WHITE);
        }

        if (toast != null) {
            font.setColor(1f, 0.85f, 0.4f, Math.min(1f, toastTimer));
            font.draw(batch, toast, 12, 34);
        }

        if (invOpen) {
            batch.setColor(0f, 0f, 0.05f, 0.88f);
            batch.draw(EchoGame.whitePixel(), 40, 26,
                    EchoGame.VIRTUAL_W - 80, EchoGame.VIRTUAL_H - 52);
            batch.setColor(Color.WHITE);
            font.setColor(0.39f, 0.96f, 0.9f, 1);
            font.draw(batch, "INVENTÁRIO (Tab fecha · 1 kit · 2 bateria)", 48, EchoGame.VIRTUAL_H - 36);
            float y = EchoGame.VIRTUAL_H - 52;
            boolean any = false;
            for (Item it : Item.values()) {
                int n = inventory.count(it);
                if (n > 0) {
                    font.setColor(0.85f, 0.9f, 0.95f, 1);
                    font.draw(batch, it.name + " x" + n + " — " + it.desc, 48, y);
                    y -= 12; any = true;
                }
            }
            if (!any) {
                font.setColor(0.5f, 0.55f, 0.65f, 1);
                font.draw(batch, "Vazio.", 48, y);
            }
        }
        batch.end();
    }

    private void bar(SpriteBatch batch, float x, float y, float w, float h, float frac, Color c) {
        batch.setColor(0.1f, 0.12f, 0.16f, 0.9f);
        batch.draw(EchoGame.whitePixel(), x, y, w, h);
        batch.setColor(c);
        batch.draw(EchoGame.whitePixel(), x, y, w * MathUtils.clamp(frac, 0f, 1f), h);
        batch.setColor(Color.WHITE);
    }

    @Override public void resize(int w, int h) { }

    @Override public void dispose() {
        if (vision != null) vision.reset();
        if (font != null) font.dispose();
    }
}
