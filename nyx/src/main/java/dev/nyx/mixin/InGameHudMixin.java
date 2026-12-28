package dev.nyx.mixin;

import dev.nyx.Config;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public class InGameHudMixin {
    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void nyx$crosshair(DrawContext ctx, RenderTickCounter tick, CallbackInfo ci) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!Config.get().on("Celownik") || !mc.options.getPerspective().isFirstPerson()) return;
        int x = ctx.getScaledWindowWidth() / 2;
        int y = ctx.getScaledWindowHeight() / 2;
        int color = Config.get().accent();
        ctx.fill(x - 6, y, x - 2, y + 1, color);
        ctx.fill(x + 3, y, x + 7, y + 1, color);
        ctx.fill(x, y - 6, x + 1, y - 2, color);
        ctx.fill(x, y + 3, x + 1, y + 7, color);
        ci.cancel();
    }
}
