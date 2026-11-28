package com.echo.world;

/** Surface material — changes footstep audio and echo response. */
public enum Material {
    METAL(1.15f), CONCRETE(1.0f), WATER(1.35f), GLASS(1.25f),
    WOOD(0.85f), DIRT(0.75f), ORGANIC(0.9f);

    /** Multiplier applied to how far a pulse travels through/over this material. */
    public final float echoFactor;
    Material(float f) { echoFactor = f; }
}
