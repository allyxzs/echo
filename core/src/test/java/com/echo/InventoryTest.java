package com.echo;

import com.echo.items.Inventory;
import com.echo.items.Inventory.Item;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class InventoryTest {

    @Test
    @DisplayName("Add and count items")
    void addCount() {
        Inventory inv = new Inventory();
        assertEquals(0, inv.count(Item.FUSE));
        inv.add(Item.FUSE, 2);
        assertEquals(2, inv.count(Item.FUSE));
        assertTrue(inv.has(Item.FUSE));
    }

    @Test
    @DisplayName("Remove fails when insufficient, succeeds when enough")
    void removeSemantics() {
        Inventory inv = new Inventory();
        inv.add(Item.MEDKIT, 1);
        assertFalse(inv.remove(Item.MEDKIT, 2), "can't remove more than owned");
        assertTrue(inv.remove(Item.MEDKIT, 1));
        assertEquals(0, inv.count(Item.MEDKIT));
        assertFalse(inv.has(Item.MEDKIT));
    }

    @Test
    @DisplayName("Items are distinct by id")
    void distinctIds() {
        Inventory inv = new Inventory();
        inv.add(Item.BATTERY_PACK, 3);
        assertEquals(0, inv.count(Item.NOISEMAKER), "different item must stay at 0");
        assertEquals(3, inv.count(Item.BATTERY_PACK));
    }

    @Test
    @DisplayName("Clear empties everything")
    void clear() {
        Inventory inv = new Inventory();
        inv.add(Item.FUSE, 1); inv.add(Item.MEDKIT, 5);
        inv.clear();
        assertEquals(0, inv.count(Item.FUSE));
        assertEquals(0, inv.count(Item.MEDKIT));
    }
}
