package com.echo.systems;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Json;

import java.util.zip.CRC32;

/**
 * Local save persistence with schema versioning, checksum validation and
 * atomic-ish writes (write temp, then move). Files under OS user home so the
 * packaged game works from any working directory.
 */
public class SaveSystem {
    public static final int SCHEMA_VERSION = 3;
    private static final String DIR = ".echo2";
    private static final String FILE = "save_slot1.json";

    private final Json json = new Json();

    public static class SaveResult {
        public boolean ok;
        public String error;
    }

    public SaveResult save(SaveData data) {
        data.schemaVersion = SCHEMA_VERSION;
        try {
            FileHandle dir = Gdx.files.external(DIR);
            dir.mkdirs();
            String payload = json.toJson(data);
            CRC32 crc = new CRC32();
            crc.update(payload.getBytes("UTF-8"));
            String envelope = json.toJson(new Envelope(SCHEMA_VERSION, crc.getValue(), payload));
            FileHandle tmp = Gdx.files.external(DIR + "/" + FILE + ".tmp");
            tmp.writeString(envelope, false);
            FileHandle target = Gdx.files.external(DIR + "/" + FILE);
            if (target.exists()) target.delete();
            tmp.moveTo(target);
            SaveResult r = new SaveResult();
            r.ok = true;
            return r;
        } catch (Exception e) {
            SaveResult r = new SaveResult();
            r.ok = false;
            r.error = e.getMessage();
            return r;
        }
    }

    /** Loads; returns null when missing/corrupt (game treats as no save). */
    public SaveData load() {
        try {
            FileHandle f = Gdx.files.external(DIR + "/" + FILE);
            if (!f.exists()) return null;
            Envelope env = json.fromJson(Envelope.class, f.readString());
            if (env.schemaVersion != SCHEMA_VERSION) return null;
            CRC32 crc = new CRC32();
            crc.update(env.payload.getBytes("UTF-8"));
            if (crc.getValue() != env.crc) return null; // corrupt
            return json.fromJson(SaveData.class, env.payload);
        } catch (Exception e) {
            return null;
        }
    }

    public boolean hasSave() {
        return Gdx.files.external(DIR + "/" + FILE).exists();
    }

    public boolean deleteSave() {
        FileHandle f = Gdx.files.external(DIR + "/" + FILE);
        if (!f.exists()) return true;
        return f.delete();
    }

    public static class Envelope {
        public int schemaVersion;
        public long crc;
        public String payload;
        public Envelope() {}
        public Envelope(int v, long crc, String payload) {
            this.schemaVersion = v; this.crc = crc; this.payload = payload;
        }
    }
}
