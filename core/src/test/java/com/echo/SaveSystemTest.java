package com.echo;

import com.badlogic.gdx.utils.Json;
import com.echo.systems.SaveData;
import com.echo.systems.SaveSystem;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.zip.CRC32;

import static org.junit.jupiter.api.Assertions.*;

/** Save envelope, CRC, atomic write, schema migration and sanitizing. */
public class SaveSystemTest {

    @Test
    @DisplayName("JSON round trip preserves fields")
    void jsonRoundTrip() {
        SaveData d = new SaveData();
        d.playerX = 123.5f; d.playerY = 45.25f;
        d.health = 72f; d.battery = 33f; d.stamina = 88f;
        d.generatorOn = true; d.exitUnlocked = true;
        d.objectivesDone = 2; d.playtimeSeconds = 600;
        d.items = new java.util.LinkedHashMap<>(Map.of("fuse", 1, "medkit", 2));
        d.takenPickups = new java.util.ArrayList<>(java.util.List.of("storage-fuse"));
        Json json = new Json();
        SaveData back = json.fromJson(SaveData.class, json.toJson(d));
        assertEquals(123.5f, back.playerX, 0.001f);
        assertEquals(72f, back.health, 0.001f);
        assertTrue(back.generatorOn);
        assertEquals(2, back.objectivesDone);
        assertEquals(600, back.playtimeSeconds);
        assertEquals(1, back.items.get("fuse"));
        assertEquals("storage-fuse", back.takenPickups.get(0));
    }

    @Test
    @DisplayName("Schema version constant is current")
    void schemaVersion() {
        assertEquals(4, SaveSystem.SCHEMA_VERSION);
        assertTrue(SaveSystem.MIN_SCHEMA_VERSION < SaveSystem.SCHEMA_VERSION);
    }

    @Test
    @DisplayName("CRC detects payload corruption")
    void crcDetectsCorruption() throws Exception {
        String payload = "{\"health\":100}";
        CRC32 crc = new CRC32();
        crc.update(payload.getBytes(StandardCharsets.UTF_8));
        long good = crc.getValue();
        CRC32 crc2 = new CRC32();
        crc2.update("{\"health\":999}".getBytes(StandardCharsets.UTF_8));
        assertNotEquals(good, crc2.getValue());
    }

    @Test
    @DisplayName("Save/load round trip on disk, inventory and pickups included")
    void diskRoundTrip(@TempDir Path dir) {
        SaveSystem sys = new SaveSystem(dir);
        assertFalse(sys.hasSave());
        assertNull(sys.load());

        SaveData d = new SaveData();
        d.playerX = 200f; d.playerY = 300f; d.health = 55f;
        d.items = Map.of("noisemaker", 3);
        d.takenPickups = java.util.List.of("lab-medkit");
        assertTrue(sys.save(d).ok);
        assertTrue(sys.hasSave());

        SaveData back = sys.load();
        assertNotNull(back);
        assertEquals(200f, back.playerX, 0.001f);
        assertEquals(3, back.items.get("noisemaker"));
        assertEquals("lab-medkit", back.takenPickups.get(0));

        assertTrue(sys.deleteSave());
        assertFalse(sys.hasSave());
        assertNull(sys.load());
    }

    @Test
    @DisplayName("Corrupt or tampered save loads as no save")
    void corruptSaveRejected(@TempDir Path dir) throws Exception {
        SaveSystem sys = new SaveSystem(dir);
        SaveData d = new SaveData();
        d.health = 80f;
        assertTrue(sys.save(d).ok);
        Path file = dir.resolve("save_slot1.json");
        String text = Files.readString(file);
        Files.writeString(file, text.replace("80", "99")); // CRC now mismatches
        assertNull(sys.load());

        Files.writeString(file, "not json at all");
        assertNull(sys.load());
    }

    @Test
    @DisplayName("Schema 3 envelope (2.5.0) still loads with defaults")
    void migratesSchema3(@TempDir Path dir) throws Exception {
        String payload = "{\"chapter\":1,\"playerX\":56,\"playerY\":56,\"health\":90,"
                + "\"stamina\":100,\"battery\":80,\"objectivesDone\":1,"
                + "\"playtimeSeconds\":42,\"generatorOn\":false,\"exitUnlocked\":false,"
                + "\"chapterComplete\":false}";
        CRC32 crc = new CRC32();
        crc.update(payload.getBytes(StandardCharsets.UTF_8));
        Json json = new Json();
        String envelope = json.toJson(new SaveSystem.Envelope(3, crc.getValue(), payload));
        Files.writeString(dir.resolve("save_slot1.json"), envelope);

        SaveData back = new SaveSystem(dir).load();
        assertNotNull(back, "2.5.0 saves must keep working");
        assertEquals(90f, back.health, 0.001f);
        assertNotNull(back.items);
        assertNotNull(back.takenPickups);
    }

    @Test
    @DisplayName("save(null) fails cleanly instead of throwing")
    void saveNull(@TempDir Path dir) {
        SaveSystem.SaveResult r = new SaveSystem(dir).save(null);
        assertFalse(r.ok);
        assertNotNull(r.error);
    }

    @Test
    @DisplayName("Sanitize clamps hostile values into a playable range")
    void sanitizeClamps() {
        SaveData d = new SaveData();
        d.playerX = Float.NaN; d.playerY = 99999f;
        d.health = -50f; d.stamina = 500f; d.battery = Float.POSITIVE_INFINITY;
        d.objectivesDone = 99; d.playtimeSeconds = -5;
        d.items = new java.util.LinkedHashMap<>(Map.of("fuse", -2, "medkit", 1));
        d.generatorOn = true; d.exitUnlocked = false;
        d.sanitize(1024f, 768f);
        assertEquals(0f, d.playerX, 0.001f);
        assertEquals(768f, d.playerY, 0.001f);
        assertEquals(1f, d.health, 0.001f, "never loads dead");
        assertEquals(100f, d.stamina, 0.001f);
        assertEquals(0f, d.battery, 0.001f);
        assertEquals(3, d.objectivesDone);
        assertEquals(0, d.playtimeSeconds);
        assertFalse(d.items.containsKey("fuse"));
        assertTrue(d.exitUnlocked, "generator on implies exit unlocked");
    }
}
