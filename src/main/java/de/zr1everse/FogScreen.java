package de.zr1everse;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class FogScreen extends ZScreen {
    @Override protected String pageName() { return "No Fog"; }
    @Override protected ItemStack pageIcon() { return new ItemStack(Items.WATER_BUCKET); }

    @Override
    protected void init() {
        super.init();
        int third = (panelW - 32) / 3;
        button(left + 10, top + 32, third, 18, () -> "No Fog " + (Config.get.noFog ? "On" : "Off"),
                () -> Config.get.noFog = !Config.get.noFog);
        button(left + 16 + third, top + 32, third, 18, () -> "Water: " + (Config.get.noFogWater ? "ON" : "OFF"),
                () -> Config.get.noFogWater = !Config.get.noFogWater);
        button(left + 22 + third * 2, top + 32, third, 18, () -> "Lava: " + (Config.get.noFogLava ? "ON" : "OFF"),
                () -> Config.get.noFogLava = !Config.get.noFogLava);
        backButton(() -> {
            Config.get.noFog = false;
            Config.get.noFogWater = true;
            Config.get.noFogLava = true;
        });
    }

    /** Zwei Beispielbilder fuer Wasser und Lava: links aus, rechts an. */
    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        int w = panelW / 2 - 14;
        int h = (panelH - 112) / 2;
        for (int column = 0; column < 2; column++) {
            boolean clear = column == 1;
            int x = left + 10 + column * (w + 8);
            g.drawCenteredString(font, clear ? "Fog Off (an)" : "Normal (aus)", x + w / 2, top + 56,
                    clear == Config.get.noFog ? 0xFF7CFF9A : 0xFFFFFFFF);
            scene(g, x, top + 68, w, h, false, clear);
            scene(g, x, top + 72 + h, w, h, true, clear);
        }
    }

    private void scene(GuiGraphics g, int x, int y, int w, int h, boolean lava, boolean clear) {
        g.enableScissor(x, y, x + w, y + h);
        g.fill(x, y, x + w, y + h, lava ? 0xFF8A2A05 : 0xFF1E4F8C);
        // Boden und zwei Bloecke in der Ferne
        g.fill(x, y + h * 2 / 3, x + w, y + h, lava ? 0xFF5A2A20 : 0xFFB9A66B);
        g.renderItem(new ItemStack(Items.OBSIDIAN), x + w / 4 - 8, y + h * 2 / 3 - 12);
        g.renderItem(new ItemStack(Items.CHEST), x + w * 2 / 3, y + h * 2 / 3 - 10);
        if (!clear) {
            g.fill(x, y, x + w, y + h, lava ? 0xE8C04A08 : 0xC8123A70);
        } else {
            g.fill(x, y, x + w, y + h, lava ? 0x30FF7A10 : 0x202A7BD0);
        }
        g.drawString(font, lava ? "Lava" : "Water", x + 4, y + 4, 0xFFFFFFFF, true);
        g.disableScissor();
    }
}
