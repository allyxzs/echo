package com.echo.audio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ObjectMap;

public class AudioManager {
    private final ObjectMap<String, Sound> sfx = new ObjectMap<>();
    private final ObjectMap<String, Music> music = new ObjectMap<>();
    private final Array<SoundInstance> playing = new Array<>();

    private float master = 1f, sfxVol = 1f, musicVol = 0.4f, ambientVol = 0.6f;
    private Music currentTrack;

    public void load(String key, String path) { sfx.put(key, Gdx.audio.newSound(Gdx.files.internal(path))); }
    public void loadMusic(String key, String path) { music.put(key, Gdx.audio.newMusic(Gdx.files.internal(path))); }

    public void play(String key, float x, float y, float listenerX, float listenerY) {
        Sound s = sfx.get(key);
        if (s == null) return;
        float dist = (float) Math.hypot(x - listenerX, y - listenerY);
        float vol = MathUtils.clamp(1f - dist / 400f, 0f, 1f) * sfxVol * master;
        float pan = MathUtils.clamp((x - listenerX) / 200f, -1f, 1f);
        s.play(vol, 1f, pan);
    }

    public void play(String key) { Sound s = sfx.get(key); if (s != null) s.play(sfxVol * master); }

    public void playMusic(String key, boolean loop) {
        Music m = music.get(key);
        if (m == null) return;
        if (currentTrack != null && currentTrack.isPlaying()) currentTrack.stop();
        currentTrack = m;
        currentTrack.setLooping(loop);
        currentTrack.setVolume(musicVol * master);
        currentTrack.play();
    }

    public void stopMusic() { if (currentTrack != null) currentTrack.stop(); }

    public void setVolumes(float master, float sfx, float music, float ambient) {
        this.master = master; this.sfxVol = sfx; this.musicVol = music; this.ambientVol = ambient;
        if (currentTrack != null) currentTrack.setVolume(musicVol * master);
    }

    public float getMusicVol() { return musicVol; }

    public void dispose() {
        stopMusic();
        for (Sound s : sfx.values()) s.dispose();
        for (Music m : music.values()) m.dispose();
    }
}

class SoundInstance {}
