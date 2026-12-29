package de.craftclient;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;

/** Menü im Stil einer Werkbank: jedes Modul liegt in einem Feld des 3x3-Rasters. */
public class MenuScreen extends Screen {
    private static final Item[] ICONS = {Items.CLOCK, Items.ENDER_PEARL, Items.COMPASS,
            Items.STONE_SWORD, Items.LEVER, Items.IRON_CHESTPLATE, Items.SUGAR};

    public MenuScreen() { super(Text.literal("Craft Client")); }

    private int slotX(int i) { return width / 2 - 78 + (i % 3) * 34; }
    private int slotY(int i) { return height / 2 - 48 + (i / 3) * 34; }

    @Override
    protected void init() {
        for (Module m : Module.values()) {
            int i = m.ordinal();
            // unsichtbare, anklickbare Fläche; gezeichnet wird in render()
            addSelectableChild(ButtonWidget.builder(Text.literal(m.title), button -> {
                m.enabled = !m.enabled;
                if (m == Module.TOGGLE_SPRINT) client.options.getSprintToggled().setValue(m.enabled);
                Config.save();
            }).dimensions(slotX(i), slotY(i), 32, 32).build());
        }
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        int px = width / 2 - 88, py = height / 2 - 74;
        Style.wood(ctx, px, py, 176, 148);
        ctx.drawCenteredTextWithShadow(textRenderer, "Craft Client", width / 2, py + 9, Style.TEXT);

        String info = "Klicke ein Feld zum Umschalten";
        int active = 0;
        for (int i = 0; i < 9; i++) {
            int x = slotX(i), y = slotY(i);
            Module m = i < Module.values().length ? Module.values()[i] : null;
            boolean hover = m != null && mouseX >= x && mouseX < x + 32 && mouseY >= y && mouseY < y + 32;
            Style.slot(ctx, x, y, 32, 32, hover);
            if (m == null) continue;
            ctx.drawItem(new ItemStack(ICONS[i]), x + 8, y + 6);
            ctx.fill(x + 4, y + 26, x + 28, y + 29, m.enabled ? 0xFF5CE65C : 0xFFE04B4B);
            if (m.enabled) active++;
            if (hover) info = m.title + ": " + (m.enabled ? "AN" : "AUS");
        }

        // Ergebnisfeld rechts
        int rx = width / 2 + 44, ry = height / 2 - 14;
        ctx.drawTextWithShadow(textRenderer, "->", width / 2 + 27, ry + 12, Style.TEXT);
        Style.slot(ctx, rx, ry, 32, 32, false);
        ctx.drawItem(new ItemStack(Items.CRAFTING_TABLE), rx + 8, ry + 8);
        ctx.drawCenteredTextWithShadow(textRenderer, active + "/" + Module.values().length, rx + 16, ry + 36, Style.TEXT);
        ctx.drawCenteredTextWithShadow(textRenderer, info, width / 2, py + 134, Style.TEXT);
    }

    @Override
    public boolean shouldPause() { return false; }
}
