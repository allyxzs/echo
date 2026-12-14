package com.echo.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.BitmapFont;

/**
 * Shared UI font. The bundled pixel font (assets/ui/font.fnt) references a
 * font.png atlas that was never shipped, so every screen crashed on its
 * first frame in 2.5.0; it is also ASCII-only, which cannot render the
 * pt-BR interface. Use LibGDX's built-in font (Latin-1, accents included),
 * scaled for the 320x180 virtual resolution. If a complete pixel atlas is
 * added later, this is the single place to switch.
 */
public final class UiFont {
    private UiFont() {}

    public static BitmapFont create() {
        BitmapFont font = new BitmapFont();
        font.getData().setScale(0.55f);
        font.setUseIntegerPositions(false);
        return font;
    }

    /** True when the optional pixel-font atlas pair is actually present. */
    public static boolean pixelFontAvailable() {
        return Gdx.files != null
                && Gdx.files.internal("assets/ui/font.fnt").exists()
                && Gdx.files.internal("assets/ui/font.png").exists();
    }
}
