package com.echo.assets;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.ObjectMap;
import com.echo.props.Prop;

/**
 * Central asset loader. All textures use Nearest filtering (pixel-perfect).
 *
 * Textures load from an explicit manifest instead of listing directories:
 * FileHandle.list() cannot enumerate files inside the packaged fat jar, so
 * the 2.5.0 jar found no assets at all. Regions are cached — find() used to
 * allocate a new TextureRegion per tile per frame.
 */
public class Assets {
    private static final String[] MANIFEST = {
        "sprites/player_down_0", "sprites/player_down_1", "sprites/player_down_2", "sprites/player_down_3",
        "sprites/player_up_0", "sprites/player_up_1", "sprites/player_up_2", "sprites/player_up_3",
        "sprites/player_left_0", "sprites/player_left_1", "sprites/player_left_2", "sprites/player_left_3",
        "sprites/player_right_0", "sprites/player_right_1", "sprites/player_right_2", "sprites/player_right_3",
        "sprites/enemy_listener_0", "sprites/enemy_listener_1",
        "sprites/enemy_stalker", "sprites/enemy_resonant",
        "sprites/prop_bed", "sprites/prop_generator", "sprites/prop_monitor",
        "tilesets/floor_metal", "tilesets/wall_cracked", "tilesets/door_industrial",
        "tilesets/water_puddle", "tilesets/vegetation", "tilesets/crate",
        "ui/icon_health", "ui/icon_battery", "ui/logo_echo",
        "artwork/banner", "artwork/cover",
        "effects/pulse_0", "effects/pulse_1", "effects/pulse_2", "effects/pulse_3",
    };
    private static final String[] DIRS = {"sprites", "tilesets", "ui", "artwork", "effects"};

    private final ObjectMap<String, Texture> textures = new ObjectMap<>();
    private final ObjectMap<String, TextureRegion> regions = new ObjectMap<>();

    public void loadAll() {
        for (String key : MANIFEST) {
            FileHandle f = Gdx.files.internal("assets/" + key + ".png");
            if (!f.exists()) {
                throw new IllegalStateException("Missing asset: assets/" + key + ".png");
            }
            Texture t = new Texture(f);
            t.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
            textures.put(key, t);
        }
    }

    public Texture tex(String key) {
        Texture t = textures.get(key);
        if (t == null) throw new IllegalArgumentException("Missing texture: " + key);
        return t;
    }

    public TextureRegion region(String key) {
        TextureRegion r = regions.get(key);
        if (r == null) {
            Texture t = tex(key);
            r = new TextureRegion(t, 0, 0, t.getWidth(), t.getHeight());
            regions.put(key, r);
        }
        return r;
    }

    /** Full region lookup by file name only (searches known dirs). Cached. */
    public TextureRegion find(String name) {
        for (String dir : DIRS) {
            if (textures.containsKey(dir + "/" + name)) return region(dir + "/" + name);
        }
        throw new IllegalArgumentException("Texture not found in any dir: " + name);
    }

    public boolean has(String name) {
        for (String dir : DIRS) {
            if (textures.containsKey(dir + "/" + name)) return true;
        }
        return false;
    }

    /**
     * Region for a prop, or null for kinds GameScreen draws procedurally
     * (emergency light glow, debris, terminal screen). 2.5.0 silently drew
     * a monitor sprite for all three.
     */
    public TextureRegion propRegion(Prop p, float time) {
        return switch (p.kind) {
            case HOSPITAL_BED -> find("prop_bed");
            case GENERATOR -> find("prop_generator");
            case MONITOR, TERMINAL -> find("prop_monitor");
            case CRATE -> find("crate");
            case VEGETATION -> find("vegetation");
            case WATER_PUDDLE -> find("water_puddle");
            case LIGHT_EMERGENCY, DEBRIS -> null;
        };
    }

    public void dispose() {
        for (Texture t : textures.values()) t.dispose();
        textures.clear();
        regions.clear();
    }
}
