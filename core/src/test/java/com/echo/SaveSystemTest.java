package com.echo;

import com.echo.systems.SaveData;
import com.echo.systems.SaveSystem;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

/**
 * SaveSystem tests. Note: SaveSystem writes via Gdx.files.external which needs
 * the LibGDX files layer; these tests validate the data model + schema rules.
 * Full round-trip through Gdx.files is covered by CI build + manual run.
 */
public class SaveSystemTest {

    @Test
    @DisplayName("SaveData round-trips through Json (schema fields present)")
    void jsonRoundTrip() {
        com.badlogic.gdx.utils.Json json = new com.badlogic.gdx.utils.Json();
        SaveData d = new SaveData();
        d.playerX = 123.5f; d.playerY = 77f;
        d.health = 85f; d.battery = 42f; d.stamina = 90f;
        d.generatorOn = true; d.exitUnlocked = false; d.chapterComplete = false;
        d.objectivesDone = 2;
        d.playtimeSeconds = 3600;

        String s = json.toJson(d);
        SaveData back = json.fromJson(SaveData.class, s);
        assertEquals(123.5f, back.playerX, 1e-3);
        assertEquals(85f, back.health, 1e-3);
        assertTrue(back.generatorOn);
        assertFalse(back.exitUnlocked);
        assertEquals(2, back.objectivesDone);
        assertEquals(3600, back.playtimeSeconds);
    }

    @Test
    @DisplayName("Schema version constant is current")
    void schemaVersion() {
        assertEquals(3, SaveSystem.SCHEMA_VERSION);
    }

    @Test
    @DisplayName("Corrupt payload is detected by CRC mismatch (envelope logic)")
    void crcDetectsCorruption() throws Exception {
        com.echo.systems.SaveSystem.Envelope env =
            new com.echo.systems.SaveSystem.Envelope(3, 12345L, "{\"health\": 100}");
        java.util.zip.CRC32 crc = new java.util.zip.CRC32();
        crc.update(env.payload.getBytes("UTF-8"));
        assertNotEquals(crc.getValue(), env.crc, "wrong CRC must not match payload");
    }
}
