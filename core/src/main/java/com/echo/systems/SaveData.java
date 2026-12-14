package com.echo.systems;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Serializable snapshot of a run. Pure data — no engine types. */
public class SaveData {
    public int schemaVersion;
    public int chapter = 1;
    public float playerX, playerY;
    public float health = 100f, stamina = 100f, battery = 100f;
    public int objectivesDone;
    public long playtimeSeconds;

    // Chapter 1 progression flags
    public boolean generatorOn;
    public boolean exitUnlocked;
    public boolean chapterComplete;

    // Inventory (item id -> count) and collected pickup ids.
    public Map<String, Integer> items = new LinkedHashMap<>();
    public List<String> takenPickups = new ArrayList<>();
    public List<String> flags = new ArrayList<>();

    /**
     * Clamps every field into a playable range. A hand-edited or partially
     * corrupt save must never crash the game (2.5.0 trusted objectivesDone
     * as an array index and health/battery as-is).
     */
    public SaveData sanitize(float maxX, float maxY) {
        chapter = Math.max(1, chapter);
        playerX = clampFinite(playerX, 0f, Math.max(0f, maxX));
        playerY = clampFinite(playerY, 0f, Math.max(0f, maxY));
        health = clampFinite(health, 1f, 100f); // a save never loads you dead
        stamina = clampFinite(stamina, 0f, 100f);
        battery = clampFinite(battery, 0f, 100f);
        objectivesDone = Math.max(0, Math.min(3, objectivesDone));
        playtimeSeconds = Math.max(0L, playtimeSeconds);
        if (items == null) items = new LinkedHashMap<>();
        items.entrySet().removeIf(e -> e.getKey() == null || e.getValue() == null || e.getValue() <= 0);
        if (takenPickups == null) takenPickups = new ArrayList<>();
        takenPickups.removeIf(id -> id == null || id.isBlank());
        if (flags == null) flags = new ArrayList<>();
        if (generatorOn) exitUnlocked = true;
        return this;
    }

    private static float clampFinite(float v, float min, float max) {
        if (!Float.isFinite(v)) return min;
        return Math.max(min, Math.min(max, v));
    }
}
