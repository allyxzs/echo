package com.echo.systems;

/** Serializable snapshot of a run. Pure data — no engine types. */
public class SaveData {
    public int schemaVersion;
    public int chapter = 1;
    public float playerX, playerY;
    public float health, stamina, battery;
    public int objectivesDone;
    public long playtimeSeconds;

    // Chapter 1 progression flags
    public boolean generatorOn;
    public boolean exitUnlocked;
    public boolean chapterComplete;

    // Inventory (item id -> count)
    public ObjectMap<Integer, Integer> items = new ObjectMap<>();
    public java.util.ArrayList<String> flags = new java.util.ArrayList<>();

    public static class ObjectMap<K, V> extends java.util.HashMap<K, V> {}
}
