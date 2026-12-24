package de.zr1everse.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import de.zr1everse.Config;
import de.zr1everse.Status;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Feuer auf dem Bildschirm tiefer setzen oder ausblenden; Wasser-Overlay bei No Fog aus. */
@Mixin(ScreenEffectRenderer.class)
public class FireMixin {
    @Inject(method = "renderFire", at = @At("HEAD"), cancellable = true, require = 0)
    private static void zr1$fire(CallbackInfo ci, @Local(argsOnly = true) PoseStack pose) {
        Status.fire = true;
        boolean low = Config.get.enabled && Config.get.lowFire;
        if (low && Config.get.hideFire) {
            ci.cancel();
            return;
        }
        pose.pushPose();
        if (low) pose.translate(0.0F, -(100 - Config.get.fireHeight) / 100.0F * 0.6F, 0.0F);
    }

    @Inject(method = "renderFire", at = @At("RETURN"), require = 0)
    private static void zr1$fireEnd(CallbackInfo ci, @Local(argsOnly = true) PoseStack pose) {
        pose.popPose();
    }

    @Inject(method = "renderWater", at = @At("HEAD"), cancellable = true, require = 0)
    private static void zr1$water(CallbackInfo ci) {
        if (Config.get.enabled && Config.get.noFog && Config.get.noFogWater) ci.cancel();
    }
}
