package de.zr1everse;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class OldHitScreen extends ZScreen {
    @Override protected int baseWidth() { return 240; }
    @Override protected String pageName() { return "1.8 Hit"; }
    @Override protected ItemStack pageIcon() { return new ItemStack(Items.DIAMOND_SWORD); }

    @Override
    protected void init() {
        super.init();
        int w = panelW - 20;
        button(left + 10, top + 32, w, 20, () -> "1.8 Hit " + (Config.get.oldHit ? "On" : "Off"),
                () -> Config.get.oldHit = !Config.get.oldHit);
        button(left + 10, top + 62, w, 18, () -> "All items", () -> Config.get.oldHitAll = true)
                .selectedWhen(() -> Config.get.oldHitAll);
        button(left + 10, top + 83, w, 18, () -> "Only selected items", () -> Config.get.oldHitAll = false)
                .selectedWhen(() -> !Config.get.oldHitAll);
        button(left + 10, top + 104, w, 18, () -> "Choose items",
                () -> minecraft.setScreen(new PickScreen(true)));
        backButton(() -> {
            Config.get.oldHit = false;
            Config.get.oldHitAll = true;
            Config.get.oldHitItems.clear();
            Config.save();
        });
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(font, Config.get.oldHitItems.size() + " items selected",
                left + panelW / 2, top + 132, 0xFFFFFFFF);
        g.drawCenteredString(font, Status.oldHit ? "Status: aktiv" : "Status: nicht erkannt",
                left + panelW / 2, top + 148, Status.oldHit ? 0xFF7CFF9A : 0xFFFFD36B);
    }
}
