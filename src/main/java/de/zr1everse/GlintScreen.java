package de.zr1everse;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;

public class GlintScreen extends ZScreen {
    private static final int[] COLORS = {0xFF3030, 0xFF8C1A, 0xFFE23B, 0x4CFF4C, 0x20E0C0, 0x8FDCFF,
            0x2F6BFF, 0x8A3CFF, 0xFF4FD8, 0xFFFFFF};
    private int page;
    private String hex = "";

    @Override protected String pageName() { return "Custom Glint"; }
    @Override protected ItemStack pageIcon() { return new ItemStack(Items.ENCHANTED_BOOK); }

    @Override
    protected void init() {
        super.init();
        int w = panelW / 2 - 14;
        List<String> packs = Glint.packs();
        int perPage = Math.max(1, (panelH - 90) / 19);
        int pages = (packs.size() + perPage - 1) / perPage;
        page = Math.floorMod(page, pages);

        for (int i = 0; i < perPage && page * perPage + i < packs.size(); i++) {
            String pack = packs.get(page * perPage + i);
            String name = pack.isEmpty() ? "Aktives Pack" : pack.replace(".zip", "").replaceAll("\u00a7.", "");
            String label = font.width(name) > w - 10 ? font.plainSubstrByWidth(name, w - 18) + "..." : name;
            button(left + 10, top + 30 + i * 19, w, 17, () -> label, () -> {
                Config.get.glintPack = pack;
                Glint.apply();
            }).selectedWhen(() -> Config.get.glintPack.equals(pack));
        }
        if (pages > 1) {
            button(left + 10, top + panelH - 48, w, 17, () -> "Seite " + (page + 1) + "/" + pages + " >", () -> {
                page++;
                rebuildWidgets();
            });
        }

        int x = left + panelW / 2 + 4;
        for (int i = 0; i < COLORS.length; i++) {
            int color = COLORS[i];
            button(x + (i % 5) * (w / 5), top + 30 + (i / 5) * 18, w / 5 - 3, 15, () -> "", () -> setColor(color));
        }
        button(x, top + 68, w / 2 - 2, 16, () -> "Originalfarbe", () -> setColor(-1));
        EditBox box = new EditBox(font, x + w / 2 + 2, top + 68, w / 2 - 2, 16, Component.literal("Hex"));
        box.setMaxLength(7);
        box.setHint(Component.literal("#8FDCFF"));
        box.setValue(hex);
        box.setResponder(text -> {
            hex = text;
            String digits = text.replace("#", "");
            if (digits.matches("[0-9a-fA-F]{6}")) {
                setColor(Integer.parseInt(digits, 16));
                Config.save();
            }
        });
        addRenderableWidget(box);

        backButton(() -> {
            Config.get.glintPack = "";
            hex = "";
            setColor(-1);
            Config.save();
        });
    }

    private void setColor(int color) {
        Config.get.glintColor = color;
        Glint.apply();
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        int w = panelW / 2 - 14;
        int x = left + panelW / 2 + 4;
        for (int i = 0; i < COLORS.length; i++) {
            int bx = x + (i % 5) * (w / 5);
            int by = top + 30 + (i / 5) * 18;
            g.fill(bx + 2, by + 2, bx + w / 5 - 5, by + 13, 0xFF000000 | COLORS[i]);
            if (Config.get.glintColor == COLORS[i]) g.fill(bx + 2, by + 14, bx + w / 5 - 5, by + 15, 0xFFFFFFFF);
        }
        ItemStack sword = new ItemStack(Items.DIAMOND_SWORD);
        sword.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
        float scale = Math.max(1.5F, Math.min(5.0F, (panelH - 124) / 16.0F));
        g.pose().pushMatrix();
        g.pose().translate(x + w / 2.0F, top + 90 + (panelH - 120) / 2.0F);
        g.pose().scale(scale, scale);
        g.renderItem(sword, -8, -8);
        g.pose().popMatrix();
    }
}
