package dev.nyx;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayDeque;
import java.util.Deque;

public class Hud {
    private static final Deque<Long> LEFT = new ArrayDeque<>();
    private static final Deque<Long> RIGHT = new ArrayDeque<>();
    private static boolean leftDown, rightDown;

    /** Liczy klikniecia co klatke i usuwa starsze niz sekunda. */
    private static void updateClicks(MinecraftClient mc) {
        long now = System.currentTimeMillis();
        long window = mc.getWindow().getHandle();
        boolean l = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        boolean r = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
        if (l && !leftDown && mc.currentScreen == null) LEFT.add(now);
        if (r && !rightDown && mc.currentScreen == null) RIGHT.add(now);
        leftDown = l;
        rightDown = r;
        while (!LEFT.isEmpty() && now - LEFT.peek() > 1000) LEFT.poll();
        while (!RIGHT.isEmpty() && now - RIGHT.peek() > 1000) RIGHT.poll();
    }

    public static void render(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;
        updateClicks(mc);
        Config c = Config.get();
        for (String module : c.positions.keySet()) {
            if (c.on(module)) draw(ctx, mc, module);
        }
    }

    /** Rozmiar elementu, uzywany przy przeciaganiu. */
    public static int[] size(String module) {
        return switch (module) {
            case "Klawisze" -> new int[]{62, 62};
            case "Zbroja" -> new int[]{56, 72};
            case "Efekty" -> new int[]{110, 40};
            case "Koordynaty" -> new int[]{130, 14};
            default -> new int[]{60, 14};
        };
    }

    public static void draw(DrawContext ctx, MinecraftClient mc, String module) {
        int[] p = Config.get().positions.get(module);
        if (p == null || mc.player == null) return;
        int x = p[0], y = p[1];
        switch (module) {
            case "FPS" -> label(ctx, mc, x, y, "FPS " + mc.getCurrentFps());
            case "Ping" -> {
                PlayerListEntry e = mc.getNetworkHandler() == null ? null
                        : mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
                label(ctx, mc, x, y, "Ping " + (e == null ? 0 : e.getLatency()) + " ms");
            }
            case "CPS" -> label(ctx, mc, x, y, "CPS " + LEFT.size() + " | " + RIGHT.size());
            case "Koordynaty" -> label(ctx, mc, x, y, String.format("XYZ %d %d %d",
                    mc.player.getBlockX(), mc.player.getBlockY(), mc.player.getBlockZ()));
            case "Klawisze" -> {
                key(ctx, mc, x + 21, y, 20, "W", mc.options.forwardKey);
                key(ctx, mc, x, y + 21, 20, "A", mc.options.leftKey);
                key(ctx, mc, x + 21, y + 21, 20, "S", mc.options.backKey);
                key(ctx, mc, x + 42, y + 21, 20, "D", mc.options.rightKey);
                key(ctx, mc, x, y + 42, 62, "SPACJA", mc.options.jumpKey);
            }
            case "Zbroja" -> {
                EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
                for (int i = 0; i < slots.length; i++) {
                    ItemStack s = mc.player.getEquippedStack(slots[i]);
                    if (s.isEmpty()) continue;
                    ctx.drawItem(s, x, y + i * 18);
                    if (s.isDamageable()) {
                        ctx.drawText(mc.textRenderer, String.valueOf(s.getMaxDamage() - s.getDamage()),
                                x + 20, y + i * 18 + 4, Config.get().accent(), true);
                    }
                }
            }
            case "Efekty" -> {
                int row = 0;
                for (StatusEffectInstance e : mc.player.getStatusEffects()) {
                    String time = e.isInfinite() ? "**:**"
                            : String.format("%d:%02d", e.getDuration() / 1200, e.getDuration() / 20 % 60);
                    String name = e.getEffectType().value().getName().getString();
                    label(ctx, mc, x, y + row++ * 15, name + " " + (e.getAmplifier() + 1) + "  " + time);
                }
            }
            default -> { }
        }
    }

    private static void label(DrawContext ctx, MinecraftClient mc, int x, int y, String text) {
        int w = mc.textRenderer.getWidth(text) + 10;
        ctx.fill(x, y, x + w, y + 14, 0x90100B1A);
        ctx.fill(x, y, x + 2, y + 14, Config.get().accent());
        ctx.drawText(mc.textRenderer, text, x + 6, y + 3, 0xFFFFFFFF, true);
    }

    private static void key(DrawContext ctx, MinecraftClient mc, int x, int y, int w, String name, KeyBinding key) {
        boolean down = key.isPressed();
        ctx.fill(x, y, x + w, y + 20, down ? Config.get().accent() : 0x90100B1A);
        ctx.drawText(mc.textRenderer, name, x + (w - mc.textRenderer.getWidth(name)) / 2, y + 6,
                down ? 0xFF100B1A : 0xFFFFFFFF, false);
    }
}
