package com.echo.audio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.ObjectMap;

/**
 * Positional audio. All SFX from assets/audio/*.wav are loaded lazily and
 * played with distance attenuation + stereo pan relative to the listener
 * (the player). OpenAL backend handles spatialization.
 */
public class AudioManager implements Disposable {
    private final ObjectMap<String, Sound> sounds = new ObjectMap<>();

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
        float vol = att * volumeScale * sfxVolume * master;
        s.play(vol, pitch, pan);
    }

    private Sound get(String name) {
        Sound s = sounds.get(name);
        if (s == null) {
            com.badlogic.gdx.files.FileHandle f = Gdx.files.internal("assets/audio/" + name + ".wav");
            if (f.exists()) {
                s = Gdx.audio.newSound(f);
                sounds.put(name, s);
            } else {
                return null;
            }
        }
        return s;
    }

    public void setVolumes(float master, float sfx) {
        this.master = master; this.sfxVolume = sfx;
    }

    @Override public void dispose() {
        for (Sound s : sounds.values()) s.dispose();
        sounds.clear();
    }
}
