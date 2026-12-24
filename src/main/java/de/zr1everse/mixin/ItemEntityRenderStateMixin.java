package de.zr1everse.mixin;

import de.zr1everse.LootState;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ItemEntityRenderState.class)
public class ItemEntityRenderStateMixin implements LootState {
    @Unique private int zr1$percentValue;
    @Unique private float zr1$spinValue;
    @Unique private float zr1$bobValue;
    @Unique private float zr1$yawValue;
    @Unique private float zr1$pitchValue;
    @Unique private boolean zr1$flatValue;

    @Override
    public void zr1$set(int percent, float spin, float bobFix, float facing, float pitch, boolean flatItem) {
        zr1$percentValue = percent;
        zr1$spinValue = spin;
        zr1$bobValue = bobFix;
        zr1$yawValue = facing;
        zr1$pitchValue = pitch;
        zr1$flatValue = flatItem;
    }

    @Override
    public void zr1$facing(float facing, float pitch) {
        zr1$yawValue = facing;
        zr1$pitchValue = pitch;
    }

    @Override public int zr1$percent() { return zr1$percentValue == 0 ? 100 : zr1$percentValue; }
    @Override public float zr1$spin() { return zr1$spinValue; }
    @Override public float zr1$bobFix() { return zr1$bobValue; }
    @Override public float zr1$yaw() { return zr1$yawValue; }
    @Override public float zr1$pitch() { return zr1$pitchValue; }
    @Override public boolean zr1$flatItem() { return zr1$flatValue; }
}
