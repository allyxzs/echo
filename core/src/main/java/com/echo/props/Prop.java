package com.echo.props;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.echo.assets.Assets;

/** A hand-placed decorative / interactive object in the world. x,y = center (px). */
public class Prop {
    public enum Kind {
        HOSPITAL_BED,      // chapter 1 — abandoned ward
        MONITOR,           // flickering screen, emits small light
        GENERATOR,         // objective — restart to open exit
        CRATE,             // supply crate
        VEGETATION,        // invasive fungus growth
        WATER_PUDDLE,      // noise modifier (wet floor)
        LIGHT_EMERGENCY,   // red emergency light source
        DEBRIS,            // rubble, blocks nothing
        TERMINAL           // lore / interactable
    }

    public final Kind kind;
    public final float x, y;
    public final boolean solid;
    public final float halfW, halfH; // collision half-extents when solid
    public boolean used;             // for interactables
    public final float lightRadius;  // 0 = no light

    public Prop(Kind kind, float x, float y, boolean solid, float lightRadius) {
        this.kind = kind;
        this.x = x; this.y = y;
        this.solid = solid;
        this.lightRadius = lightRadius;
        switch (kind) {
            case HOSPITAL_BED -> { halfW = 14f; halfH = 6f; }
            case GENERATOR    -> { halfW = 12f; halfH = 12f; }
            default           -> { halfW = 7f;  halfH = 7f; }
        }
    }

    public TextureRegion currentRegion(Assets assets, float time) {
        return assets.propRegion(this, time);
    }
}
