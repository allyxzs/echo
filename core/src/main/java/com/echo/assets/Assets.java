package com.echo.assets;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.ObjectMap;
import com.echo.props.Prop;

/**
 * Central asset loader. All textures use Nearest filtering (pixel-perfect).
 * Loads every PNG under assets/ and exposes helpers for sprites, tiles,
 * props, UI and effects. Audio is loaded lazily by AudioManager.
 */
public class Assets {
    private final ObjectMap<String, Texture> textures = new ObjectMap<>();

    public void loadAll() {
        loadDir("sprites");
        loadDir("tilesets");
        loadDir("ui");
        loadDir("artwork");
        loadDir("effects");
    }

    private void loadDir(String dir) {
        FileHandle folder = Gdx.files.internal("assets/" + dir);
        if (!folder.exists()) return;
        for (FileHandle f : folder.list(".png")) {
            Texture t = new Texture(f);
            t.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
            textures.put(dir + "/" + f.nameWithoutExtension(), t);
        }
    }

    public Texture tex(String key) {
        Texture t = textures.get(key);
        if (t == null) throw new IllegalArgumentException("Missing texture: " + key);
        return t;
    }

    public TextureRegion region(String key) {
        Texture t = tex(key);
        return new TextureRegion(t, 0, 0, t.getWidth(), t.getHeight());
    }

    /** Full region lookup by file name only (searches known dirs). */
    public TextureRegion find(String name) {
        for (String dir : new String[]{"sprites", "tilesets", "ui", "artwork", "effects"}) {
            Texture t = textures.get(dir + "/" + name, null);
            if (t != null) return new TextureRegion(t, 0, 0, t.getWidth(), t.getHeight());
        }
        throw new IllegalArgumentException("Texture not found in any dir: " + name);
    }

    public boolean has(String name) {
        for (String dir : new String[]{"sprites", "tilesets", "ui", "artwork", "effects"}) {
            if (textures.containsKey(dir + "/" + name)) return true;
        }
        return false;
    }

    /** Region for a prop with simple built-in animation (flicker for monitors etc.). */
    public TextureRegion propRegion(Prop p, float time) {
        switch (p.kind) {
            case HOSPITAL_BED:  return find("prop_bed");
            case GENERATOR:     return find("prop_generator");
            case MONITOR:       return find("prop_monitor");
            case CRATE:         return find("crate");
            case VEGETATION:    return find("vegetation");
            case WATER_PUDDLE:  return find("water_puddle");
            default:            return find("prop_monitor");
        }
    }

    public void dispose() {
        for (Texture t : textures.values()) t.dispose();
        textures.clear();
    }
}
