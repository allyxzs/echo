package com.echo.audio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.ObjectMap;
import com.badlogic.gdx.utils.ObjectSet;

/**
 * Positional audio. All SFX from assets/audio/*.wav are loaded lazily and
 * played with distance attenuation + stereo pan relative to the listener
 * (the player, set every frame by GameScreen).
 */
public class AudioManager implements Disposable {
    private final ObjectMap<String, Sound> sounds = new ObjectMap<>();
    private final ObjectSet<String> missing = new ObjectSet<>();

    private float master = 1f, sfxVolume = 0.9f;

    // Listener position (player), set each frame by GameScreen.
    private float listenerX, listenerY;

    public void setListener(float x, float y) { listenerX = x; listenerY = y; }

    public void play(String name) {
        play(name, listenerX, listenerY, 1f, 1f);
    }

    /** Plays at the listener position with a caller-provided volume scale. */
    public void play(String name, float volumeScale) {
        play(name, listenerX, listenerY, volumeScale, 1f);
    }

    public void play(String name, float x, float y) {
        play(name, x, y, 1f, 1f);
    }

    public void play(String name, float x, float y, float volumeScale, float pitch) {
        Sound s = get(name);
        if (s == null) return;
        float dx = x - listenerX, dy = y - listenerY;
        float dist = (float) Math.sqrt(dx * dx + dy * dy);
        float att = MathUtils.clamp(1f - dist / 420f, 0f, 1f);
        if (att <= 0.01f) return;
        float pan = MathUtils.clamp(dx / 240f, -1f, 1f);
        float vol = MathUtils.clamp(att * volumeScale * sfxVolume * master, 0f, 1f);
        s.play(vol, MathUtils.clamp(pitch, 0.5f, 2f), pan);
    }

    private Sound get(String name) {
        if (name == null || missing.contains(name)) return null;
        Sound s = sounds.get(name);
        if (s == null) {
            com.badlogic.gdx.files.FileHandle f =
                    Gdx.files.internal("assets/audio/" + name + ".wav");
            if (f.exists()) {
                s = Gdx.audio.newSound(f);
                sounds.put(name, s);
            } else {
                missing.add(name); // don't stat the disk every frame
                return null;
            }
        }
        return s;
    }

    /** Volumes clamp to 0..1 and persist here (pause menu reads them back). */
    public void setVolumes(float master, float sfx) {
        this.master = MathUtils.clamp(master, 0f, 1f);
        this.sfxVolume = MathUtils.clamp(sfx, 0f, 1f);
    }

    public float getMasterVolume() { return master; }
    public float getSfxVolume() { return sfxVolume; }

    @Override public void dispose() {
        for (Sound s : sounds.values()) s.dispose();
        sounds.clear();
        missing.clear();
    }
}
