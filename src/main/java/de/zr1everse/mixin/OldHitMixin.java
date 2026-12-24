package de.zr1everse.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import de.zr1everse.OldHit;
import de.zr1everse.Status;
import net.minecraft.client.renderer.ItemInHandRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Kein Absacken der Waffe nach dem Schlag. */
@Mixin(ItemInHandRenderer.class)
public class OldHitMixin {
    @ModifyExpressionValue(method = "tick", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;getItemSwapScale(F)F"))
    private float zr1$noDip(float original) {
        Status.oldHit = true;
        return OldHit.active() ? 1.0F : original;
    }
}
