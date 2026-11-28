package com.echo.world;

import com.badlogic.gdx.math.GridPoint2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ObjectMap;

public class World {
    public final int width, height, tileSize = 16;
    private final Tile[][] tiles;
    private final Array<VectorTile> entities = new Array<>();

    public World(int width, int height) {
        this.width = width;
        this.height = height;
        tiles = new Tile[width][height];
        for (int x = 0; x < width; x++)
            for (int y = 0; y < height; y++)
                tiles[x][y] = new Tile();
    }

    public Tile get(int x, int y) {
        if (x < 0 || x >= width || y < 0 || y >= height) return null;
        return tiles[x][y];
    }

    public boolean isOpaque(int x, int y) {
        Tile t = get(x, y);
        return t != null && t.type == TileType.WALL;
    }

    public Array<VectorTile> entities() { return entities; }
    public void add(GridPoint2 pos, TileType type) { entities.add(new VectorTile(pos, type)); }

    public static class VectorTile {
        public final GridPoint2 pos;
        public final TileType type;
        public VectorTile(GridPoint2 pos, TileType type) { this.pos = pos; this.type = type; }
    }
}
