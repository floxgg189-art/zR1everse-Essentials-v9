package de.zr1everse;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class FireScreen extends ZScreen {
    @Override protected String pageName() { return "Low Fire"; }
    @Override protected ItemStack pageIcon() { return new ItemStack(Items.FLINT_AND_STEEL); }

    @Override
    protected void init() {
        super.init();
        int w = panelW / 2 - 14;
        button(left + 10, top + 32, w, 20, () -> "Low Fire " + (Config.get.lowFire ? "On" : "Off"),
                () -> Config.get.lowFire = !Config.get.lowFire);
        addRenderableWidget(new ZSlider(left + 10, top + 60, w, "Height",
                () -> Config.get.fireHeight, v -> Config.get.fireHeight = v, 100));
        button(left + 10, top + 88, w, 18, () -> "Hide fire: " + (Config.get.hideFire ? "ON" : "OFF"),
                () -> Config.get.hideFire = !Config.get.hideFire);
        backButton(() -> {
            Config.get.lowFire = false;
            Config.get.hideFire = false;
            Config.get.fireHeight = 50;
        });
    }

    /** Vorschau: ein kleiner Bildschirm mit Flammen in der eingestellten Hoehe. */
    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        int x = left + panelW / 2 + 4;
        int y = top + 42;
        int w = panelW / 2 - 14;
        int h = panelH - 74;
        g.drawCenteredString(font, "Preview", x + w / 2, top + 30, 0xFFFFFFFF);
        g.fill(x, y, x + w, y + h, 0xFF7FB6FF);
        g.fill(x, y + h * 3 / 5, x + w, y + h, 0xFF5E8C3A);

        int percent = !Config.get.lowFire ? 100 : Config.get.hideFire ? 0 : Config.get.fireHeight;
        int max = h * 2 / 3 * percent / 100;
        double time = System.currentTimeMillis() / 130.0;
        for (int fx = 0; fx < w; fx += 3) {
            // Flammen links und rechts wie im Spiel, in der Mitte frei
            double side = 0.45 + 0.55 * Math.abs(fx - w / 2.0) / (w / 2.0);
            double flicker = 0.75 + 0.25 * Math.sin(time + fx * 0.9) * Math.sin(time * 0.7 + fx * 0.37);
            int flame = (int) (max * side * flicker);
            if (flame <= 0) continue;
            int right = Math.min(x + fx + 3, x + w);
            g.fill(x + fx, y + h - flame, right, y + h, 0xD0E8540E);
            g.fill(x + fx, y + h - flame * 2 / 3, right, y + h, 0xE0FF9A1F);
            g.fill(x + fx, y + h - flame / 3, right, y + h, 0xF0FFE066);
        }
        g.fill(x + w / 2 - 3, y + h / 2, x + w / 2 + 4, y + h / 2 + 1, 0xFFFFFFFF);
        g.fill(x + w / 2, y + h / 2 - 3, x + w / 2 + 1, y + h / 2 + 4, 0xFFFFFFFF);
    }
}
