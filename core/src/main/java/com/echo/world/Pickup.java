package com.echo.world;

import com.echo.items.Inventory;

/** A hand-placed item lying in the world, collected with the interact key. */
public class Pickup {
    /** Stable id persisted in the save so collected pickups stay collected. */
    public final String id;
    public final Inventory.Item item;
    public final int count;
    public final float x, y; // center, px
    public boolean taken;

    public Pickup(String id, Inventory.Item item, int count, float x, float y) {
        this.id = id;
        this.item = item;
        this.count = Math.max(1, count);
        this.x = x;
        this.y = y;
    }
}
