package de.zr1everse.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import de.zr1everse.SoundControl;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SoundEngine.class)
public class SoundMixin {
    @Inject(method = "calculateVolume(Lnet/minecraft/client/resources/sounds/SoundInstance;)F",
            at = @At("RETURN"), cancellable = true, require = 0)
    private void zr1$volume(CallbackInfoReturnable<Float> cir,
                            @Local(argsOnly = true) SoundInstance sound) {
        float factor = SoundControl.factor(sound);
        if (factor != 1.0F) cir.setReturnValue(cir.getReturnValueF() * factor);
    }
}
