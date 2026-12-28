package dev.nyx;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexRendering;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.math.BlockPos;
import org.lwjgl.glfw.GLFW;

public class NyxVisuals implements ClientModInitializer {
    public static KeyBinding zoomKey;
    private static KeyBinding menuKey;
    private static boolean addedNightVision;

    @Override
    public void onInitializeClient() {
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "Menu Nyx", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "Nyx Visuals"));
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "Zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, "Nyx Visuals"));

        HudRenderCallback.EVENT.register((ctx, tick) -> Hud.render(ctx));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menuKey.wasPressed()) {
                if (mc.currentScreen == null) mc.setScreen(new MenuScreen());
            }
            fullbright(mc);
        });

        WorldRenderEvents.BLOCK_OUTLINE.register((world, outline) -> {
            if (!Config.get().on("Obrys bloku") || world.consumers() == null) return true;
            BlockPos pos = outline.blockPos();
            VertexRendering.drawOutline(
                    world.matrixStack(),
                    world.consumers().getBuffer(RenderLayer.getLines()),
                    outline.blockState().getOutlineShape(world.world(), pos),
                    pos.getX() - outline.cameraX(),
                    pos.getY() - outline.cameraY(),
                    pos.getZ() - outline.cameraZ(),
                    Config.get().accent());
            return false;
        });
    }

    /** Lokalny efekt widzenia w ciemnosci; prawdziwego efektu z serwera nie rusza. */
    private static void fullbright(MinecraftClient mc) {
        if (mc.player == null) {
            addedNightVision = false;
            return;
        }
        StatusEffectInstance current = mc.player.getStatusEffect(StatusEffects.NIGHT_VISION);
        if (Config.get().on("Fullbright")) {
            if (current == null) {
                mc.player.addStatusEffect(new StatusEffectInstance(
                        StatusEffects.NIGHT_VISION, StatusEffectInstance.INFINITE, 0, false, false, false));
                addedNightVision = true;
            }
        } else if (addedNightVision) {
            if (current != null && current.isInfinite()) mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
            addedNightVision = false;
        }
    }
}
