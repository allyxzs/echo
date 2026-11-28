package com.echo.world;

import com.badlogic.gdx.math.Vector2;

public class Tile {
    public final Vector2 pos = new Vector2();
    public TileType type = TileType.EMPTY;
    public boolean revealed;
    public float memory;
    public Material material = Material.CONCRETE;
}

public enum TileType { EMPTY, WALL, DOOR, FLOOR, HAZARD }

public enum Material { METAL, CONCRETE, WATER, GLASS, WOOD, DIRT, ORGANIC }