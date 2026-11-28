package com.echo.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.echo.EchoGame;
import com.echo.ai.Enemy;
import com.echo.ai.EnemyManager;
import com.echo.ai.ListenerEnemy;
import com.echo.ai.StalkerEnemy;
import com.echo.audio.AudioManager;
import com.echo.entities.Player;
import com.echo.graphics.EchoVision;
import com.echo.input.InputController;
import com.echo.items.Inventory;
import com.echo.items.Inventory.Item;
import com.echo.props.Prop;
import com.echo.systems.SaveData;
import com.echo.systems.SaveSystem;
import com.echo.world.Material;
import com.echo.world.Tile;
import com.echo.world.TileType;
import com.echo.world.World;

/**
 * Chapter 1 — The Awakening. Hand-built map: abandoned hospital ward,
 * corridors, destroyed lab, security room, storage, maintenance, generator
 * room, secret passage, exit. Objective chain + checkpoints + save.
 *
 * InputController.Host implementation: pulses, pause, inventory, interact.
 */
public class GameScreen implements ScreenManager.Screen, InputController.Host {
    private final EchoGame game;
    private final boolean freshStart;

    // Simulation
    private World world;
    private Player player;
    private EchoVision vision;
    private EnemyManager enemies;
    private Inventory inventory;
    private final SaveSystem save;
    private InputController input;

    // Chapter state
    private boolean generatorOn, exitUnlocked, chapterComplete;
    private int objectiveIndex;
    private static final String[] OBJECTIVES = {
        "Find the emergency generator",      // 0 — ward exit
        "Restore power to the sector door",  // 1 — generator room interact
        "Reach the sector exit",             // 2
        ""                                    // done
    };

    private float playtime;
    private float heartbeatTimer, dangerLevel;
    private boolean paused, invOpen;
    private int invSelected;

    public GameScreen(EchoGame game, boolean freshStart) {
        this.game = game;
        this.freshStart = freshStart;
        this.save = game.getSave();
    }

    public GameScreen(EchoGame game, SaveData data) {
        this(game, false);
        pendingLoad = data;
    }

    private SaveData pendingLoad;

    @Override public void show() {
        buildWorld();
        input = new InputController(this);
        if (pendingLoad != null) applySave(pendingLoad);
    }

    // ------------------------------------------------------------------
    // World construction — handcrafted Chapter 1 layout
    // ------------------------------------------------------------------
    private void buildWorld() {
        world = new World(64, 48);
        player = new Player();
        vision = new EchoVision(world);
        enemies = new EnemyManager(world);
        inventory = new Inventory();

        // Fill: walls everywhere, then carve rooms.
        fillRect(0, 0, 64, 48, TileType.EMPTY, Material.CONCRETE);
        border(0, 0, 64, 48);

        // Room 1: Hospital ward (start)  — x 2..14, y 2..12
        room(2, 2, 14, 12, Material.CONCRETE);
        prop(Prop.Kind.HOSPITAL_BED, 4f * 16, 4f * 16, false, 0);
        prop(Prop.Kind.HOSPITAL_BED, 8f * 16, 4f * 16, false, 0);
        prop(Prop.Kind.HOSPITAL_BED, 12f * 16, 4f * 16, false, 0);
        prop(Prop.Kind.LIGHT_EMERGENCY, 13f * 16, 11f * 16, false, 60f);
        prop(Prop.Kind.DEBRIS, 6f * 16, 9f * 16, false, 0);
        player.pos.set(3 * 16f + 8, 3 * 16f + 8);

        // Corridor south
        room(6, 12, 9, 18, Material.METAL);

        // Room 2: Destroyed lab — x 16..30, y 2..14
        room(16, 2, 30, 14, Material.GLASS);
        prop(Prop.Kind.MONITOR, 18f * 16, 3f * 16, false, 45f);
        prop(Prop.Kind.MONITOR, 24f * 16, 3f * 16, false, 0); // broken — no light
        prop(Prop.Kind.DEBRIS, 26f * 16, 10f * 16, false, 0);
        prop(Prop.Kind.WATER_PUDDLE, 20f * 16, 8f * 16, false, 0);
        prop(Prop.Kind.CRATE, 28f * 16, 12f * 16, true, 0);
        inventory.add(Item.MEDKIT, 1); // starting supplies on the table — simple for ch1
        enemies.add(new StalkerEnemy(world, 27 * 16f, 5 * 16f));

        // Room 3: Security room — x 16..26, y 16..22
        room(16, 16, 26, 22, Material.METAL);
        prop(Prop.Kind.TERMINAL, 20f * 16, 17f * 16, true, 0);
        prop(Prop.Kind.MONITOR, 24f * 16, 21f * 16, false, 40f);
        enemies.add(new ListenerEnemy(world, 22 * 16f, 20 * 16f));

        // Room 4: Storage — x 2..12, y 20..30
        room(2, 20, 12, 30, Material.CONCRETE);
        prop(Prop.Kind.CRATE, 4f * 16, 22f * 16, true, 0);
        prop(Prop.Kind.CRATE, 6f * 16, 22f * 16, true, 0);
        prop(Prop.Kind.CRATE, 4f * 16, 26f * 16, true, 0);
        prop(Prop.Kind.VEGETATION, 10f * 16, 28f * 16, false, 0);
        prop(Prop.Kind.VEGETATION, 11f * 16, 24f * 16, false, 0);

        // Room 5: Maintenance — x 16..30, y 24..32
        room(16, 24, 30, 32, Material.METAL);
        prop(Prop.Kind.WATER_PUDDLE, 22f * 16, 28f * 16, false, 0);
        prop(Prop.Kind.WATER_PUDDLE, 26f * 16, 30f * 16, false, 0);
        prop(Prop.Kind.DEBRIS, 18f * 16, 30f * 16, false, 0);

        // Room 6: Generator room — x 2..12, y 32..44
        room(2, 32, 12, 44, Material.METAL);
        generator = new Prop(Prop.Kind.GENERATOR, 6f * 16, 38f * 16, true, 0);
        world.addProp(generator);
        prop(Prop.Kind.LIGHT_EMERGENCY, 3f * 16, 34f * 16, false, 50f);

        // Secret passage between maintenance (wall gap) and generator room
        carve(13, 38, 15, 38); // hidden corridor in the wall line

        // Exit corridor and door — x 16..30, y 34..44
        room(16, 34, 30, 44, Material.CONCRETE);
        exitDoor = new int[]{30, 39}; // east wall of exit hall
        world.get(30, 39).type = TileType.DOOR_CLOSED;
        world.get(30, 40).type = TileType.DOOR_CLOSED;
        world.get(31, 39).type = TileType.EXIT;
        world.get(31, 40).type = TileType.EXIT;
    }

    private Prop generator;
    private int[] exitDoor;

    private void fillRect(int x0, int y0, int x1, int y1, TileType t, Material m) {
        for (int y = y0; y < y1; y++)
            for (int x = x0; x < x1; x++) {
                Tile tile = world.get(x, y);
                if (tile != null) { tile.type = t; tile.material = m; tile.variant = (x * 7 + y * 13) & 3; }
            }
    }

    private void border(int x0, int y0, int x1, int y1) {
        for (int x = x0; x < x1; x++) {
            set(x, y0, TileType.WALL); set(x, y1 - 1, TileType.WALL);
        }
        for (int y = y0; y < y1; y++) {
            set(x0, y, TileType.WALL); set(x1 - 1, y, TileType.WALL);
        }
    }

    /** Carve a room: floor inside, walls around, doorways on given sides. */
    private void room(int x0, int y0, int x1, int y1, Material m) {
        fillRect(x0, y0, x1, y1, TileType.FLOOR, m);
        border(x0, y0, x1, y1);
    }

    /** Punch a doorway in a wall line. */
    private void carve(int x0, int y0, int x1, int y1) {
        for (int y = y0; y <= y1; y++) for (int x = x0; x <= x1; x++) {
            Tile t = world.get(x, y);
            if (t != null) t.type = TileType.FLOOR;
        }
    }

    private void set(int x, int y, TileType t) {
        Tile tile = world.get(x, y);
        if (tile != null) tile.type = t;
    }

    private void prop(Prop.Kind kind, float x, float y, boolean solid, float light) {
        world.addProp(new Prop(kind, x, y, solid, light));
    }

    // ------------------------------------------------------------------
    // Save / load
    // ------------------------------------------------------------------
    private void applySave(SaveData d) {
        player.pos.set(d.playerX, d.playerY);
        player.health = d.health;
        player.stamina = d.stamina;
        player.battery = d.battery;
        generatorOn = d.generatorOn;
        exitUnlocked = d.exitUnlocked;
        chapterComplete = d.chapterComplete;
        objectiveIndex = d.objectivesDone;
        playtime = d.playtimeSeconds;
        if (generatorOn) applyGeneratorPower();
        if (exitUnlocked) unlockExit();
    }

    private SaveData captureSave() {
        SaveData d = new SaveData();
        d.playerX = player.pos.x; d.playerY = player.pos.y;
        d.health = player.health; d.stamina = player.stamina; d.battery = player.battery;
        d.generatorOn = generatorOn; d.exitUnlocked = exitUnlocked;
        d.chapterComplete = chapterComplete;
        d.objectivesDone = objectiveIndex;
        d.playtimeSeconds = (long) playtime;
        return d;
    }

    private void checkpoint() {
        save.save(captureSave());
    }

    // ------------------------------------------------------------------
    // Update
    // ------------------------------------------------------------------
    @Override public void update(float dt) {
        if (paused || invOpen) return;
        playtime += dt;

        // Player input & simulation
        Vector2 dir = input.poll(player, dt);
        Player.MoveMode mode =
            Gdx.input.isKeyPressed(com.badlogic.gdx.Input.Keys.CONTROL_LEFT) ? Player.MoveMode.CROUCH :
            Gdx.input.isKeyPressed(com.badlogic.gdx.Input.Keys.SHIFT_LEFT) ||
            Gdx.input.isKeyPressed(com.badlogic.gdx.Input.Keys.SHIFT_RIGHT) ? Player.MoveMode.RUN :
            Player.MoveMode.WALK;
        player.update(dt, dir, mode, world, vision);

        // Vision & AI
        vision.update(dt);
        world.update(dt);
        enemies.update(dt, player, vision);

        // Interactions
        checkInteractions();

        // Danger level (nearest enemy distance) — drives heartbeat & vignette
        dangerLevel = computeDanger();
        heartbeatTimer -= dt * (0.5f + dangerLevel * 1.6f);
        if (dangerLevel > 0.3f && heartbeatTimer <= 0) {
            heartbeatTimer = 1f;
            game.getAudio().play("danger_heartbeat", 0.3f + dangerLevel * 0.5f);
        }

        // Death
        if (player.health <= 0 && !chapterComplete) {
            game.getScreenManager().push(new GameOverScreen(game));
        }

        // Occasional industrial ambience
        if (MathUtils.random() < dt * 0.08f) {
            game.getAudio().play("ambient_drone", 0.5f);
        }
    }

    private float computeDanger() {
        float closest = Float.MAX_VALUE;
        for (Enemy e : enemies.all()) closest = Math.min(closest, e.pos.dst(player.pos));
        return MathUtils.clamp(1f - closest / 180f, 0f, 1f);
    }

    private void checkInteractions() {
        // Generator interact (X near it)
        if (Gdx.input.isKeyJustPressed(com.badlogic.gdx.Input.Keys.X)) {
            if (!generatorOn && player.pos.dst(generator.x, generator.y) < 24f) {
                if (inventory.has(Item.FUSE)) {
                    inventory.remove(Item.FUSE, 1);
                    generatorOn = true;
                    applyGeneratorPower();
                    objectiveIndex = Math.max(objectiveIndex, 2);
                    game.getAudio().play("echo_amplified", 0.8f);
                    checkpoint();
                }
            }
        }

        // Exit check
        if (exitUnlocked || generatorOn) {
            int ptx = (int) (player.pos.x / World.TILE), pty = (int) (player.pos.y / World.TILE);
            if (world.typeAt(ptx, pty) == TileType.EXIT) completeChapter();
        }
    }

    private void applyGeneratorPower() {
        // Emergency lights turn steady — small ambient light wells
        for (Prop p : world.getProps()) {
            if (p.kind == Prop.Kind.LIGHT_EMERGENCY) p.used = true;
        }
    }

    private void unlockExit() {
        for (int y = 0; y < world.height; y++)
            for (int x = 0; x < world.width; x++) {
                Tile t = world.get(x, y);
                if (t != null && t.type == TileType.DOOR_CLOSED) t.type = TileType.DOOR_OPEN;
            }
        exitUnlocked = true;
    }

    private void completeChapter() {
        if (chapterComplete) return;
        chapterComplete = true;
        objectiveIndex = 3;
        SaveData d = captureSave();
        d.chapterComplete = true;
        save.save(d);
        game.getScreenManager().push(new ChapterCompleteScreen(game));
    }

    // ------------------------------------------------------------------
    // InputController.Host
    // ------------------------------------------------------------------
    @Override public void onPulse(EchoVision.PulseKind kind) {
        if (kind == EchoVision.PulseKind.FOOTSTEP) return; // auto only
        boolean ok = player.emit(kind, vision);
        game.getAudio().play(audioFor(kind), ok ? 1f : 0.2f);
        if (!ok) flashToast("BATTERY LOW");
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
        if (chapterComplete) return;
        paused = true;
        game.getScreenManager().push(new PauseScreen(game, this::resume));
    }

    private void resume() { paused = false; }

    @Override public void onInteract() { /* handled in checkInteractions */ }

    @Override public void onInventory() {
        invOpen = !invOpen;
        if (!invOpen) invSelected = 0;
    }

    private void flashToast(String msg) { toast = msg; toastTimer = 2f; }
    private String toast; private float toastTimer;

    // ------------------------------------------------------------------
    // Render — layered: floor+walls (echo lit), props, enemies, player, FX, HUD
    // ------------------------------------------------------------------
    @Override public void render(SpriteBatch batch, OrthographicCamera camera) {
        Gdx.gl.glClearColor(0.02f, 0.03f, 0.05f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // Camera follows player in virtual pixel space
        camera.position.set(
            MathUtils.clamp(player.pos.x, EchoGame.VIRTUAL_W / 2f, world.width * World.TILE - EchoGame.VIRTUAL_W / 2f),
            MathUtils.clamp(player.pos.y, EchoGame.VIRTUAL_H / 2f, world.height * World.TILE - EchoGame.VIRTUAL_H / 2f),
            0);
        camera.update();
        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        // Layer 1+2: tiles
        int camTx = (int) (camera.position.x / World.TILE), camTy = (int) (camera.position.y / World.TILE);
        int halfW = EchoGame.VIRTUAL_W / World.TILE / 2 + 2, halfH = EchoGame.VIRTUAL_H / World.TILE / 2 + 2;
        for (int y = camTy - halfH; y <= camTy + halfH; y++) {
            for (int x = camTx - halfW; x <= camTx + halfW; x++) {
                Tile t = world.get(x, y);
                if (t == null || t.type == TileType.EMPTY) continue;
                float lum = MathUtils.clamp(t.reveal + t.memory * 0.4f + ambient(x, y), 0f, 1f);
                if (lum < 0.015f) continue;
                TextureRegion r = tileRegion(t, x, y);
                batch.setColor(lum, lum, lum * 1.06f, 1f);
                batch.draw(r, x * World.TILE, y * World.TILE);
            }
        }

        // Layer 3: props (visible when their tile has light)
        for (Prop p : world.getProps()) {
            int tx = (int) (p.x / World.TILE), ty = (int) (p.y / World.TILE);
            Tile t = world.get(tx, ty);
            float lum = t == null ? 0 : MathUtils.clamp(t.reveal + t.memory * 0.4f, 0f, 1f);
            if (lum < 0.02f) continue;
            batch.setColor(lum, lum, lum, 1f);
            batch.draw(game.getAssets().propRegion(p, playtime), p.x - 8, p.y - 8);
        }

        // Layer 4: enemies
        for (Enemy e : enemies.all()) {
            int tx = (int) (e.pos.x / World.TILE), ty = (int) (e.pos.y / World.TILE);
            Tile t = world.get(tx, ty);
            float lum = t == null ? 0 : MathUtils.clamp(t.reveal, 0f, 1f);
            if (lum < 0.03f) continue; // unseen in darkness
            batch.setColor(lum, lum * 0.9f, lum * 0.9f, 1f);
            String sprite = e instanceof ListenerEnemy ? "enemy_listener_0"
                          : e instanceof StalkerEnemy ? "enemy_stalker" : "enemy_resonant";
            batch.draw(game.getAssets().find(sprite), e.pos.x - 16, e.pos.y - 16);
        }

        // Layer 5: player (always slightly visible — own device glow)
        TextureRegion psprite = playerSprite();
        batch.setColor(0.85f, 0.9f, 0.95f, 1f);
        batch.draw(psprite, player.pos.x - 16, player.pos.y - 16);
        batch.setColor(Color.WHITE);

        // Layer 6: pulse rings (expanding wavefront)
        for (EchoVision.Pulse p : vision.getActive()) {
            float alpha = MathUtils.clamp(p.intensity * (1f - p.radius / p.maxRadius), 0f, 0.6f);
            batch.setColor(0.39f, 0.96f, 0.9f, alpha);
            int idx = MathUtils.clamp((int) (p.radius / p.maxRadius * 3.99f), 0, 3);
            float size = p.radius * 2f;
            batch.draw(game.getAssets().find("pulse_" + idx), p.origin.x - p.radius, p.origin.y - p.radius, size, size);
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
        // Emergency lights contribute a small static glow
        for (Prop p : world.getProps()) {
            if (p.kind == Prop.Kind.LIGHT_EMERGENCY) {
                float d = Vector2.dst(p.x, p.y, x * 16f + 8, y * 16f + 8);
                if (d < p.lightRadius) return 0.25f * (1f - d / p.lightRadius);
            }
        }
        return 0f;
    }

    private TextureRegion tileRegion(Tile t, int x, int y) {
        return switch (t.type) {
            case WALL -> game.getAssets().find("wall_cracked");
            case FLOOR -> game.getAssets().find("floor_metal");
            case DOOR_CLOSED -> game.getAssets().find("door_industrial");
            case DOOR_OPEN -> game.getAssets().find("door_industrial");
            case EXIT -> game.getAssets().find("floor_metal");
            default -> game.getAssets().find("floor_metal");
        };
    }

    private TextureRegion playerSprite() {
        int frame = (int) ((playtime * 6) % 4);
        String dir = switch (player.facing) {
            case UP -> "up";
            case LEFT -> "left";
            case RIGHT -> "right";
            default -> "down";
        };
        if (!player.moving) frame = 0;
        String key = "player_" + dir + "_" + frame;
        return game.getAssets().has(key) ? game.getAssets().find(key) : game.getAssets().find("player_down_0");
    }

    private void renderHUD(SpriteBatch batch) {
        if (font == null) loadFont();
        // Health / battery / stamina bars — diegetic device UI bottom-left
        bar(batch, 6, 6, 40, 3, player.health / 100f, Color.valueOf("FF354D"));
        bar(batch, 6, 12, 40, 3, player.battery / 100f, Color.valueOf("63F5E6"));
        bar(batch, 6, 18, 40, 3, player.stamina / 100f, Color.valueOf("E5AE56"));

        // Objective top-left
        String obj = OBJECTIVES[Math.min(objectiveIndex, OBJECTIVES.length - 1)];
        if (!obj.isEmpty()) {
            font.setColor(0.75f, 0.8f, 0.9f, 0.8f);
            font.draw(batch, "OBJECTIVE: " + obj, 6, EchoGame.VIRTUAL_H - 8);
        }

        // Danger vignette (red edges) — cheap: red border rectangles
        if (dangerLevel > 0.25f) {
            batch.setColor(1f, 0.2f, 0.3f, (dangerLevel - 0.25f) * 0.4f);
            batch.draw(whiteTex(), 0, 0, EchoGame.VIRTUAL_W, 2);
            batch.draw(whiteTex(), 0, EchoGame.VIRTUAL_H - 2, EchoGame.VIRTUAL_W, 2);
            batch.setColor(Color.WHITE);
        }

        // Toast
        if (toast != null) {
            toastTimer -= Gdx.graphics.getDeltaTime();
            font.setColor(1f, 0.85f, 0.4f, Math.min(1f, toastTimer));
            font.draw(batch, toast, EchoGame.VIRTUAL_W / 2f - 30, EchoGame.VIRTUAL_H / 2f + 20);
            if (toastTimer <= 0) toast = null;
        }

        // Inventory overlay
        if (invOpen) {
            batch.setColor(0f, 0f, 0.05f, 0.85f);
            batch.draw(whiteTex(), 40, 30, EchoGame.VIRTUAL_W - 80, EchoGame.VIRTUAL_H - 60);
            batch.setColor(Color.WHITE);
            font.setColor(0.39f, 0.96f, 0.9f, 1);
            font.draw(batch, "INVENTORY (TAB to close)", 52, EchoGame.VIRTUAL_H - 44);
            float y = EchoGame.VIRTUAL_H - 60;
            boolean any = false;
            for (Item it : Item.values()) {
                int n = inventory.count(it);
                if (n > 0) {
                    font.setColor(0.85f, 0.9f, 0.95f, 1);
                    font.draw(batch, it.name + " x" + n, 52, y);
                    y -= 12; any = true;
                }
            }
            if (!any) {
                font.setColor(0.5f, 0.55f, 0.65f, 1);
                font.draw(batch, "Empty.", 52, y);
            }
        }
    }

    private void bar(SpriteBatch batch, float x, float y, float w, float h, float frac, Color c) {
        batch.setColor(0.1f, 0.12f, 0.16f, 0.9f);
        batch.draw(whiteTex(), x, y, w, h);
        batch.setColor(c);
        batch.draw(whiteTex(), x, y, w * MathUtils.clamp(frac, 0f, 1f), h);
        batch.setColor(Color.WHITE);
    }

    private com.badlogic.gdx.graphics.Texture whiteTex() {
        return com.echo.EchoGame.whitePixel();
    }

    private com.badlogic.gdx.graphics.g2d.BitmapFont font;
    private void loadFont() {
        font = new com.badlogic.gdx.graphics.g2d.BitmapFont(
            Gdx.files.internal("assets/ui/font.fnt"),
            Gdx.files.internal("assets/ui/font.png"), false);
        font.getData().setScale(0.5f); // tiny in 320x180 space
    }

    // Pause support
    public void resumeFromPause() { paused = false; }

    @Override public void resize(int w, int h) { }

    @Override public void dispose() {
        vision.reset();
    }
}
