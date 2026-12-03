package com.echo.props;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.echo.assets.Assets;

/** A hand-placed decorative / interactive object in the world. */
public class Prop {
    public enum Kind {
        HOSPITAL_BED,      // chapter 1 — abandoned ward
        MONITOR,           // flickering screen, emits small light
        GENERATOR,         // objective — restart to open exit
        CRATE,             // supply crate, may contain item
        VEGETATION,        // invasive fungus growth
        WATER_PUDDLE,      // noise modifier
        LIGHT_EMERGENCY,   // red emergency light source
        DEBRIS,            // rubble, blocks nothing, breaks silence
        TERMINAL           // lore / interactable
    }

    public final Kind kind;
    public final float x, y;
    public final boolean solid;
    public boolean used;          // for interactables
    public final float lightRadius; // 0 = no light

    public Prop(Kind kind, float x, float y, boolean solid, float lightRadius) {
        this.kind = kind;
        this.x = x; this.y = y;
        this.solid = solid;
        this.lightRadius = lightRadius;
    }

    public TextureRegion currentRegion(Assets assets, float time) {
        return assets.propRegion(this, time);
    }
}
