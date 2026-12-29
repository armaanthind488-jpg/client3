package de.craftclient;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import java.util.ArrayDeque;

public final class Hud {
    private static final ArrayDeque<Long> left = new ArrayDeque<>(), right = new ArrayDeque<>();
    private static boolean leftDown, rightDown;

    public static void render(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;

        boolean l = mc.options.attackKey.isPressed(), r = mc.options.useKey.isPressed();
        long now = System.currentTimeMillis();
        if (l && !leftDown) left.add(now);
        if (r && !rightDown) right.add(now);
        leftDown = l;
        rightDown = r;
        while (!left.isEmpty() && now - left.peek() > 1000) left.remove();
        while (!right.isEmpty() && now - right.peek() > 1000) right.remove();

        int y = 5;
        if (Module.FPS.enabled) y = plate(ctx, Items.CLOCK, mc.getCurrentFps() + " FPS", y);
        if (Module.PING.enabled && mc.getNetworkHandler() != null) {
            var entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            if (entry != null) y = plate(ctx, Items.ENDER_PEARL, entry.getLatency() + " ms", y);
        }
        if (Module.COORDS.enabled) y = plate(ctx, Items.COMPASS,
                mc.player.getBlockX() + " " + mc.player.getBlockY() + " " + mc.player.getBlockZ(), y);
        if (Module.CPS.enabled) y = plate(ctx, Items.STONE_SWORD, left.size() + " | " + right.size() + " CPS", y);
        if (Module.TOGGLE_SPRINT.enabled) y = plate(ctx, Items.SUGAR, "Sprint an", y);

        if (Module.KEYSTROKES.enabled) {
            var o = mc.options;
            y += 3;
            Style.wood(ctx, 5, y, 70, 70);
            key(ctx, "W", o.forwardKey, 30, y + 3, 20);
            key(ctx, "A", o.leftKey, 8, y + 25, 20);
            key(ctx, "S", o.backKey, 30, y + 25, 20);
            key(ctx, "D", o.rightKey, 52, y + 25, 20);
            key(ctx, "LMB", o.attackKey, 8, y + 47, 31);
            key(ctx, "RMB", o.useKey, 41, y + 47, 31);
        }

        if (Module.ARMOR.enabled) armor(ctx, mc);
    }

    private static void armor(DrawContext ctx, MinecraftClient mc) {
        int x = 5, y = ctx.getScaledWindowHeight() - 30;
        Style.wood(ctx, x, y, 91, 25);
        int sx = x + 2;
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack stack = mc.player.getEquippedStack(slot);
            Style.slot(ctx, sx, y + 2, 21, 21, false);
            if (!stack.isEmpty()) {
                ctx.drawItem(stack, sx + 2, y + 4);
                ctx.drawStackOverlay(mc.textRenderer, stack, sx + 2, y + 4);
            }
            sx += 22;
        }
    }

    private static int plate(DrawContext ctx, Item icon, String text, int y) {
        var font = MinecraftClient.getInstance().textRenderer;
        Style.wood(ctx, 5, y, 28 + font.getWidth(text), 20);
        Style.slot(ctx, 7, y + 1, 18, 18, false);
        ctx.drawItem(new ItemStack(icon), 8, y + 2);
        ctx.drawTextWithShadow(font, text, 29, y + 6, Style.TEXT);
        return y + 23;
    }

    private static void key(DrawContext ctx, String name, KeyBinding key, int x, int y, int w) {
        boolean down = key.isPressed();
        Style.slot(ctx, x, y, w, 20, down);
        ctx.drawCenteredTextWithShadow(MinecraftClient.getInstance().textRenderer, name,
                x + w / 2, y + 6, down ? 0xFFFFFFFF : Style.TEXT);
    }
}
