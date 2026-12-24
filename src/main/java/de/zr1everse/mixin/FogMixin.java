package de.zr1everse.mixin;

import de.zr1everse.Config;
import de.zr1everse.Status;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.tags.FluidTags;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Schiebt den Nebel in Wasser und Lava weit nach hinten. */
@Mixin(FogRenderer.class)
public class FogMixin {
    private static boolean zr1$clear() {
        Status.fog = true;
        var player = Minecraft.getInstance().player;
        if (player == null || !Config.get.enabled || !Config.get.noFog) return false;
        return Config.get.noFogWater && player.isEyeInFluid(FluidTags.WATER)
                || Config.get.noFogLava && player.isEyeInFluid(FluidTags.LAVA);
    }

    @ModifyVariable(method = "updateBuffer", at = @At("HEAD"), ordinal = 0, argsOnly = true, require = 0)
    private float zr1$start(float value) {
        return zr1$clear() ? 10000.0F : value;
    }

    @ModifyVariable(method = "updateBuffer", at = @At("HEAD"), ordinal = 1, argsOnly = true, require = 0)
    private float zr1$end(float value) {
        return zr1$clear() ? 20000.0F : value;
    }
}
