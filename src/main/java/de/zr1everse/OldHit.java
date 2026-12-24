package de.zr1everse;

import net.minecraft.client.Minecraft;

public class OldHit {
    /** true = Item in der Hand bleibt nach einem Schlag oben, wie in 1.8. */
    public static boolean active() {
        Config c = Config.get;
        var player = Minecraft.getInstance().player;
        if (!c.enabled || !c.oldHit || player == null || player.getMainHandItem().isEmpty()) return false;
        return c.oldHitAll || c.oldHitItems.contains(DropGuard.id(player.getMainHandItem()));
    }
}
