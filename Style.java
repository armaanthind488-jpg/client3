package de.craftclient;

import net.minecraft.client.gui.DrawContext;

/** Farben und Flächen im Werkbank-Stil. */
public final class Style {
    public static final int TEXT = 0xFFFFE9B8;

    private static void bevel(DrawContext c, int x, int y, int w, int h, int base, int light, int dark) {
        c.fill(x, y, x + w, y + h, base);
        c.fill(x, y, x + w, y + 1, light);
        c.fill(x, y, x + 1, y + h, light);
        c.fill(x, y + h - 1, x + w, y + h, dark);
        c.fill(x + w - 1, y, x + w, y + h, dark);
    }

    /** Holzbrett mit dunklem Rahmen und Maserung. */
    public static void wood(DrawContext c, int x, int y, int w, int h) {
        c.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xFF2B1B0C);
        bevel(c, x, y, w, h, 0xE69C7142, 0xFFC29660, 0xFF5E4024);
        for (int i = y + 6; i < y + h - 2; i += 6) c.fill(x + 2, i, x + w - 2, i + 1, 0x40402810);
    }

    /** Vertieftes Feld wie im Crafting-Raster. */
    public static void slot(DrawContext c, int x, int y, int w, int h, boolean lit) {
        bevel(c, x, y, w, h, lit ? 0xFFD9B77E : 0xFF6B4A2B, 0xFF33210F, 0xFFDDB57C);
    }
}
