package dev.nyx.mixin;

import dev.nyx.Config;
import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameOverlayRenderer.class)
public class InGameOverlayRendererMixin {
    @Inject(method = "renderFireOverlay", at = @At("HEAD"))
    private static void nyx$lowerFire(MatrixStack matrices, VertexConsumerProvider consumers, CallbackInfo ci) {
        matrices.push();
        if (Config.get().on("Niski ogien")) matrices.translate(0.0f, -0.3f, 0.0f);
    }

    @Inject(method = "renderFireOverlay", at = @At("RETURN"))
    private static void nyx$restoreFire(MatrixStack matrices, VertexConsumerProvider consumers, CallbackInfo ci) {
        matrices.pop();
    }
}
