package de.zr1everse;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class SoundScreen extends ZScreen {
    @Override protected String pageName() { return "Sound Settings"; }
    @Override protected ItemStack pageIcon() { return new ItemStack(Items.NOTE_BLOCK); }

    @Override
    protected void init() {
        super.init();
        int w = panelW / 2 - 14;
        for (int i = 0; i < SoundControl.GROUPS.length; i++) {
            String key = SoundControl.GROUPS[i][0];
            String name = SoundControl.GROUPS[i][1];
            int x = left + 10 + (i % 2) * (w + 8);
            int y = top + 32 + (i / 2) * 46;
            addRenderableWidget(new ZSlider(x, y, w, name,
                    () -> Config.get.sounds.getOrDefault(key, 100),
                    v -> Config.get.sounds.put(key, v), 100).min(0));
            button(x, y + 22, w, 16, () -> Config.get.sounds.getOrDefault(key, 100) == 0 ? "Aus" : "An", () -> {
                if (Config.get.sounds.getOrDefault(key, 100) == 0) Config.get.sounds.remove(key);
                else Config.get.sounds.put(key, 0);
            });
        }
        backButton(() -> {
            Config.get.sounds.clear();
            Config.save();
        });
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(font, Status.sound ? "Status: aktiv" : "Status: noch nicht erkannt",
                left + panelW / 2, top + 174, Status.sound ? 0xFF7CFF9A : 0xFFFFD36B);
    }
}
