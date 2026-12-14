package com.echo.systems;

import com.badlogic.gdx.utils.Json;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.zip.CRC32;

/**
 * Local save persistence with schema versioning, checksum validation and
 * atomic writes (write temp file in the same directory, then rename over
 * the target — the old save survives a crash mid-write; 2.5.0 deleted the
 * target first). Files live under ~/.echo2 so the packaged game works from
 * any working directory. Pure java.nio: fully testable headless.
 */
public class SaveSystem {
    public static final int SCHEMA_VERSION = 4;
    /** Oldest envelope still understood (3 = 2.5.0; inventory/pickups default). */
    public static final int MIN_SCHEMA_VERSION = 3;
    private static final String FILE = "save_slot1.json";

    private final Json json = new Json();
    private final Path dir;

    public SaveSystem() {
        this(Path.of(System.getProperty("user.home"), ".echo2"));
    }

    /** Injectable directory for tests. */
    public SaveSystem(Path dir) {
        this.dir = dir;
    }

    public static class SaveResult {
        public boolean ok;
        public String error;
        static SaveResult ok() { SaveResult r = new SaveResult(); r.ok = true; return r; }
        static SaveResult fail(String error) {
            SaveResult r = new SaveResult(); r.ok = false; r.error = error; return r;
        }
    }

    public SaveResult save(SaveData data) {
        if (data == null) return SaveResult.fail("no data");
        data.schemaVersion = SCHEMA_VERSION;
        // libGDX Json cannot re-instantiate immutable collections (Map.of).
        data.items = data.items == null ? new java.util.LinkedHashMap<>()
                : new java.util.LinkedHashMap<>(data.items);
        data.takenPickups = data.takenPickups == null ? new java.util.ArrayList<>()
                : new java.util.ArrayList<>(data.takenPickups);
        data.flags = data.flags == null ? new java.util.ArrayList<>()
                : new java.util.ArrayList<>(data.flags);
        try {
            Files.createDirectories(dir);
            String payload = json.toJson(data);
            CRC32 crc = new CRC32();
            crc.update(payload.getBytes(StandardCharsets.UTF_8));
            String envelope = json.toJson(new Envelope(SCHEMA_VERSION, crc.getValue(), payload));
            Path tmp = dir.resolve(FILE + ".tmp");
            Path target = dir.resolve(FILE);
            Files.writeString(tmp, envelope, StandardCharsets.UTF_8);
            try {
                Files.move(tmp, target, StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING);
            }
            return SaveResult.ok();
        } catch (Exception e) {
            return SaveResult.fail(String.valueOf(e.getMessage()));
        }
    }

    /** Loads; returns null when missing/corrupt/unknown schema (no save). */
    public SaveData load() {
        try {
            Path f = dir.resolve(FILE);
            if (!Files.isRegularFile(f)) return null;
            Envelope env = json.fromJson(Envelope.class,
                    Files.readString(f, StandardCharsets.UTF_8));
            if (env == null || env.payload == null) return null;
            if (env.schemaVersion < MIN_SCHEMA_VERSION || env.schemaVersion > SCHEMA_VERSION) {
                return null;
            }
            CRC32 crc = new CRC32();
            crc.update(env.payload.getBytes(StandardCharsets.UTF_8));
            if (crc.getValue() != env.crc) return null; // corrupt
            SaveData data = json.fromJson(SaveData.class, env.payload);
            if (data == null) return null;
            if (data.items == null) data.items = new java.util.LinkedHashMap<>();
            if (data.takenPickups == null) data.takenPickups = new java.util.ArrayList<>();
            if (data.flags == null) data.flags = new java.util.ArrayList<>();
            return data;
        } catch (Exception e) {
            return null;
        }
    }

    public boolean hasSave() {
        try {
            return Files.isRegularFile(dir.resolve(FILE));
        } catch (Exception e) {
            return false;
        }
    }

    public boolean deleteSave() {
        try {
            Files.deleteIfExists(dir.resolve(FILE));
            Files.deleteIfExists(dir.resolve(FILE + ".tmp"));
            return true;
        } catch (IOException e) {
            return false;
        }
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
