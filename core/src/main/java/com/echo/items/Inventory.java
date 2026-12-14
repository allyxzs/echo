package com.echo.items;

import com.badlogic.gdx.utils.ObjectIntMap;
import com.echo.entities.Player;

import java.util.LinkedHashMap;
import java.util.Map;

/** Player inventory — item id -> count. Pure data, unit-testable. */
public class Inventory {
    public enum Item {
        BATTERY_PACK("battery_pack", "Bateria sobressalente", "Restaura 40 de bateria"),
        MEDKIT("medkit", "Kit médico", "Restaura 35 de vida"),
        FUSE("fuse", "Fusível", "Necessário para religar o gerador"),
        KEYCARD_RED("keycard_red", "Cartão vermelho", "Abre a saída do setor"),
        NOISEMAKER("noisemaker", "Distrator", "Arremesse para atrair criaturas"),
        LORE_DOCUMENT("lore_doc", "Documento", "Fragmento dos arquivos do E-09");

        public final String id, name, desc;
        Item(String id, String name, String desc) { this.id = id; this.name = name; this.desc = desc; }

        public static Item byId(String id) {
            if (id == null) return null;
            for (Item item : values()) if (item.id.equals(id)) return item;
            return null;
        }
    }

    private final ObjectIntMap<String> counts = new ObjectIntMap<>();

    /** Adds n items; non-positive amounts are ignored (never a negative count). */
    public void add(Item item, int n) {
        if (item == null || n <= 0) return;
        counts.getAndIncrement(item.id, 0, n);
    }

    /** Removes n items if available; non-positive amounts never create items. */
    public boolean remove(Item item, int n) {
        if (item == null || n <= 0) return false;
        int have = counts.get(item.id, 0);
        if (have < n) return false;
        if (have - n == 0) counts.remove(item.id, 0); else counts.put(item.id, have - n);
        return true;
    }

    public int count(Item item) { return item == null ? 0 : counts.get(item.id, 0); }
    public boolean has(Item item) { return count(item) > 0; }
    public void clear() { counts.clear(); }

    /** Defensive copy — callers cannot mutate the inventory through it. */
    public ObjectIntMap<String> snapshot() { return new ObjectIntMap<>(counts); }

    /** Uses a consumable on the player. Returns false when nothing was spent. */
    public boolean use(Item item, Player player) {
        if (item == null || player == null || !has(item)) return false;
        switch (item) {
            case MEDKIT -> {
                if (player.health >= Player.MAX_HEALTH) return false;
                if (!remove(item, 1)) return false;
                player.heal(35f);
                return true;
            }
            case BATTERY_PACK -> {
                if (player.battery >= Player.MAX_BATTERY) return false;
                if (!remove(item, 1)) return false;
                player.chargeBattery(40f);
                return true;
            }
            default -> {
                return false; // fuse/keycard/noisemaker/lore are not "used" here
            }
        }
    }

    /** Serializable form for the save file (item id -> count, positive only). */
    public Map<String, Integer> toMap() {
        Map<String, Integer> out = new LinkedHashMap<>();
        for (Item item : Item.values()) {
            int n = count(item);
            if (n > 0) out.put(item.id, n);
        }
        return out;
    }

    /** Restores from a save map, ignoring unknown ids and bad counts. */
    public void fromMap(Map<String, Integer> map) {
        clear();
        if (map == null) return;
        for (Map.Entry<String, Integer> e : map.entrySet()) {
            Item item = Item.byId(e.getKey());
            Integer n = e.getValue();
            if (item != null && n != null && n > 0) add(item, Math.min(n, 999));
        }
    }
}
