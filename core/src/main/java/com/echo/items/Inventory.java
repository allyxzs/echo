package com.echo.items;

import com.badlogic.gdx.utils.ObjectIntMap;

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
    }

    private final ObjectIntMap<String> counts = new ObjectIntMap<>();

    public void add(Item item, int n) { counts.getAndIncrement(item.id, 0, n); }
    public boolean remove(Item item, int n) {
        int have = counts.get(item.id, 0);
        if (have < n) return false;
        if (have - n == 0) counts.remove(item.id, 0); else counts.put(item.id, have - n);
        return true;
    }
    public int count(Item item) { return counts.get(item.id, 0); }
    public boolean has(Item item) { return count(item) > 0; }
    public void clear() { counts.clear(); }

    public ObjectIntMap<String> snapshot() { return counts; }
}
