package com.echo.world;

/** A single cell of the installation. Types and materials affect sound and rendering. */
public class Tile {
    public TileType type = TileType.EMPTY;
    public Material material = Material.CONCRETE;
    public float reveal;   // current echolocation brightness 0..1
    public float memory;   // lingering memory glow 0..1
    public int variant;    // visual variant index (0..3) picked by world gen

    /** EMPTY is solid rock outside the playfield: it blocks like a wall. */
    public boolean blocksMovement() {
        return type == TileType.EMPTY || type == TileType.WALL || type == TileType.DOOR_CLOSED;
    }

    public boolean blocksSound() {
        return type == TileType.EMPTY || type == TileType.WALL || type == TileType.DOOR_CLOSED;
    }
}
