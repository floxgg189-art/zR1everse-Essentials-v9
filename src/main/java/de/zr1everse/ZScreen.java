package de.zr1everse;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import net.minecraft.world.entity.item.ItemEntity;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Gemeinsames Fenster: abgerundet, halbtransparent, Schnee. */
public abstract class ZScreen extends Screen {
    protected int left, top, panelW, panelH;

    protected ZScreen() {
        super(Component.literal("zR1everse Essentials"));
    }

    protected int baseWidth() { return 360; }
    protected int baseHeight() { return 232; }
    protected String pageName() { return ""; }
    protected ItemStack pageIcon() { return ItemStack.EMPTY; }

    protected int s(int value) {
        return value * Config.get.menuScale / 100;
    }

    @Override
    protected void init() {
        panelW = Math.min(s(baseWidth()), width - 16);
        panelH = Math.min(s(baseHeight()), height - 12);
        left = (width - panelW) / 2;
        top = (height - panelH) / 2;
    }

    static final String[] DESIGNS = {"Frost", "Nacht", "Cherry", "Summer Beach"};
    static final String[] EDITIONS = {"Snow Edition", "Night Edition", "Cherry Edition", "Summer Edition"};

    static int design() {
        return Math.floorMod(Config.get.design, DESIGNS.length);
    }

    static int button(boolean active) {
        return switch (design()) {
            case 1 -> active ? 0xE02A5A96 : 0xA80A1428;
            case 2 -> active ? 0xE8D4628E : 0xB0702A4C;
            case 3 -> active ? 0xE81FA9B8 : 0xB00E5F77;
            default -> active ? 0xE05A93C8 : 0xA81C3A60;
        };
    }

    private static int panelColor() {
        return switch (design()) {
            case 1 -> 0xC00E1C36;
            case 2 -> 0xB8B9577F;
            case 3 -> 0xB82C93B5;
            default -> 0xB86C93BC;
        };
    }

    static void round(GuiGraphics g, int x, int y, int w, int h, int color) {
        g.fill(x + 3, y, x + w - 3, y + 1, color);
        g.fill(x + 1, y + 1, x + w - 1, y + 3, color);
        g.fill(x, y + 3, x + w, y + h - 3, color);
        g.fill(x + 1, y + h - 3, x + w - 1, y + h - 1, color);
        g.fill(x + 3, y + h - 1, x + w - 3, y + h, color);
    }

    /** Ohne Weichzeichner, damit man die Welt wie im Vorbild sieht. */
    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        round(g, left, top, panelW, panelH, panelColor());

        switch (design()) {
            case 2 -> petals(g);
            case 3 -> beach(g);
            default -> snow(g);
        }
    }

    /** Weich fallender Schnee: Positionen in Bruchteilen von Pixeln, runde Flocken. */
    private void snow(GuiGraphics g) {
        double time = System.currentTimeMillis() / 1000.0;
        for (int i = 0; i < 70; i++) {
            float depth = (i * 37 % 100) / 100.0F; // 0 = weit weg, 1 = nah
            double speed = 6 + depth * 14;
            double fall = (time * speed + i * 53.7) % (panelH - 8);
            double sway = Math.sin(time * (0.5 + depth * 0.5) + i * 1.7) * (2 + depth * 4);
            float x = (float) (left + 9 + (i * 97.3) % (panelW - 18) + sway);
            float y = (float) (top + 4 + fall);
            // sanft ein- und ausblenden statt aufzutauchen
            float fade = (float) Math.min(1, Math.min(fall, panelH - 8 - fall) / 14);

            if (i % 14 == 0) {
                crystal(g, x, y, 2.5F + depth, (float) (time * 0.6 + i), fade * 0.9F);
            } else {
                float radius = 0.45F + depth * 1.05F;
                float alpha = fade * (0.45F + depth * 0.5F);
                dot(g, x, y, radius * 1.7F, alpha * 0.25F); // weicher Rand
                dot(g, x, y, radius, alpha);
            }
        }
    }

    /** Kirschblueten-Blaetter, die trudelnd fallen. */
    private void petals(GuiGraphics g) {
        double time = System.currentTimeMillis() / 1000.0;
        for (int i = 0; i < 40; i++) {
            float depth = (i * 37 % 100) / 100.0F;
            double fall = (time * (8 + depth * 14) + i * 53.7) % (panelH - 12);
            double sway = Math.sin(time * (0.7 + depth * 0.6) + i * 1.7) * (4 + depth * 6);
            float x = (float) (left + 16 + (i * 97.3) % (panelW - 32) + sway);
            float y = (float) (top + 6 + fall);
            float fade = (float) Math.min(1, Math.min(fall, panelH - 12 - fall) / 14);
            float flip = 0.35F + 0.65F * (float) Math.abs(Math.sin(time * 1.6 + i));
            petal(g, x, y, 2.2F + depth * 1.8F, (float) (time * (0.4 + depth) + i), flip,
                    fade * 0.9F, i % 3 == 0 ? 0xFFDCEA : 0xFFA9C9);
        }
    }

    private static void petal(GuiGraphics g, float x, float y, float size, float angle, float flip,
                              float alpha, int rgb) {
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().rotate(angle);
        g.pose().scale(flip, 1.0F);
        dot(g, 0, 0, size * 0.75F, alpha, rgb);
        dot(g, 0, size * 0.55F, size * 0.45F, alpha, rgb);
        g.pose().popMatrix();
    }

    private static void blossom(GuiGraphics g, float x, float y, float size, float angle) {
        for (int i = 0; i < 5; i++) {
            double a = angle + Math.PI * 2 * i / 5;
            petal(g, x + (float) Math.cos(a) * size * 0.8F, y + (float) Math.sin(a) * size * 0.8F,
                    size * 0.75F, (float) (a + Math.PI / 2), 1.0F, 0.95F, 0xFFB7D2);
        }
        dot(g, x, y, size * 0.35F, 1.0F, 0xFFD86B);
    }

    /** Sommer: aufsteigende Blasen und Wellen am unteren Rand. */
    private void beach(GuiGraphics g) {
        double time = System.currentTimeMillis() / 1000.0;
        for (int i = 0; i < 35; i++) {
            float depth = (i * 37 % 100) / 100.0F;
            double rise = (time * (6 + depth * 12) + i * 53.7) % (panelH - 12);
            double sway = Math.sin(time * (0.8 + depth) + i * 1.7) * 3;
            float x = (float) (left + 9 + (i * 97.3) % (panelW - 18) + sway);
            float y = (float) (top + panelH - 6 - rise);
            float fade = (float) Math.min(1, Math.min(rise, panelH - 12 - rise) / 14);
            dot(g, x, y, 0.8F + depth * 1.6F, fade * 0.3F);
            dot(g, x - 0.4F, y - 0.4F, 0.4F + depth * 0.4F, fade * 0.8F);
        }
        for (int x = 4; x < panelW - 4; x += 2) {
            double wave = Math.sin(x / 14.0 + time * 2) * 2 + Math.sin(x / 31.0 - time) * 2;
            int y = top + panelH - 9 + (int) Math.round(wave);
            g.fill(left + x, y, left + x + 2, y + 1, 0xD0FFFFFF);
            g.fill(left + x, y + 1, left + x + 2, top + panelH - 3, 0x805FD8E8);
        }
    }

    private static void sun(GuiGraphics g, float x, float y, float turn) {
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().rotate(turn);
        for (int i = 0; i < 8; i++) {
            g.pose().pushMatrix();
            g.pose().rotate((float) (Math.PI / 4 * i));
            g.fill(8, -1, 12, 1, 0xFFFFD447);
            g.pose().popMatrix();
        }
        g.pose().popMatrix();
        disc(g, x, y, 6, 0xFFFFC928);
        disc(g, x - 1, y - 1, 3, 0xFFFFE88A);
    }

    private static void disc(GuiGraphics g, float x, float y, int radius, int color) {
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(0.125F, 0.125F);
        int r = radius * 8;
        for (int row = -r; row < r; row += 2) {
            int half = (int) Math.round(Math.sqrt(Math.max(0, r * r - (row + 1) * (row + 1))));
            g.fill(-half, row, half, row + 2, color);
        }
        g.pose().popMatrix();
    }

    private static int white(float alpha, int rgb) {
        return (int) (Math.max(0, Math.min(1, alpha)) * 255) << 24 | rgb;
    }

    /** Runder Punkt, achtmal feiner gezeichnet als die GUI-Pixel. */
    private static void dot(GuiGraphics g, float x, float y, float radius, float alpha) {
        dot(g, x, y, radius, alpha, 0xFFFFFF);
    }

    private static void dot(GuiGraphics g, float x, float y, float radius, float alpha, int rgb) {
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(0.125F, 0.125F);
        int r = Math.max(2, Math.round(radius * 8));
        int color = white(alpha, rgb);
        for (int row = -r; row < r; row += 2) {
            double mid = row + 1;
            int half = (int) Math.round(Math.sqrt(Math.max(0, r * r - mid * mid)));
            if (half > 0) g.fill(-half, row, half, row + 2, color);
        }
        g.pose().popMatrix();
    }

    /** Sechsarmiger Schneekristall mit Verzweigungen. */
    private static void crystal(GuiGraphics g, float x, float y, float size, float angle, float alpha) {
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().rotate(angle);
        g.pose().scale(size / 48.0F, size / 48.0F);
        int main = white(alpha, 0xFFFFFF);
        int ice = white(alpha * 0.85F, 0xCDEBFF);
        int width = size < 5 ? 3 : 2;
        for (int arm = 0; arm < 6; arm++) {
            g.pose().pushMatrix();
            g.pose().rotate((float) (Math.PI / 3 * arm));
            g.fill(0, -width, 48, width, main);
            branch(g, 18, 17, width, ice);
            branch(g, 32, 11, width, ice);
            g.pose().popMatrix();
        }
        g.pose().popMatrix();
    }

    private static void branch(GuiGraphics g, int at, int length, int width, int color) {
        for (int side = -1; side <= 1; side += 2) {
            g.pose().pushMatrix();
            g.pose().translate(at, 0);
            g.pose().rotate((float) (side * Math.PI / 4));
            g.fill(0, -width + 1, length, width - 1, color);
            g.pose().popMatrix();
        }
    }

    /** Kristalle in den oberen Ecken, langsam drehend. */
    private void corner(GuiGraphics g, int x, int y, int dir) {
        float turn = (float) (System.currentTimeMillis() % 60000 / 60000.0 * Math.PI * 2) * dir;
        float pulse = 0.85F + 0.15F * (float) Math.sin(System.currentTimeMillis() / 700.0);
        if (design() == 2) {
            blossom(g, x, y, 6, turn);
            blossom(g, x + 14 * dir, y - 3, 3.5F, -turn * 2);
            blossom(g, x + 3 * dir, y + 13, 3, turn * 3);
            return;
        }
        if (design() == 3) {
            if (dir > 0) sun(g, x + 2, y + 6, turn * 3);
            else g.renderItem(new ItemStack(Items.TROPICAL_FISH), x - 8, y - 2);
            return;
        }
        dot(g, x, y, 6, 0.08F);
        crystal(g, x, y, 9, turn, pulse);
        crystal(g, x + 14 * dir, y - 3, 5, -turn * 2, pulse * 0.85F);
        crystal(g, x + 3 * dir, y + 13, 4, turn * 3, pulse * 0.7F);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        corner(g, left + 6, top + 3, 1);
        corner(g, left + panelW - 7, top + 3, -1);
        if (pageName().isEmpty()) {
            drawTitle(g);
        } else {
            g.renderItem(pageIcon(), left + 24, top + 8);
            g.drawString(font, pageName(), left + 46, top + 12, 0xFFFFFFFF, true);
        }
    }

    private void drawTitle(GuiGraphics g) {
        String name = "zR1everse";
        Component rest = Component.literal(" Essentials").withStyle(ChatFormatting.BOLD);
        int total = font.width(rest);
        for (char c : name.toCharArray()) total += font.width(bold(c));

        g.pose().pushMatrix();
        g.pose().translate(left + panelW / 2.0F - total * 0.75F, top + 9);
        g.pose().scale(1.5F, 1.5F);
        int x = 0;
        double glint = (System.currentTimeMillis() % 2200) / 2200.0 * (name.length() + 8) - 4;
        for (int i = 0; i < name.length(); i++) {
            double mix = Math.max(0, 1 - Math.abs(i - glint) / 2.0);
            int red = (int) (0x6F + (0xFF - 0x6F) * mix);
            int green = (int) (0xD4 + (0xFF - 0xD4) * mix);
            Component letter = bold(name.charAt(i));
            g.drawString(font, letter, x, 0, 0xFF000000 | red << 16 | green << 8 | 0xFF, true);
            x += font.width(letter);
        }
        g.drawString(font, rest, x, 0, 0xFFFFFFFF, true);
        g.pose().popMatrix();
    }

    private static Component bold(char c) {
        return Component.literal(String.valueOf(c)).withStyle(ChatFormatting.BOLD);
    }

    /** Vorschau ueber einem Grasblock. style -1 = schweben, sonst Dropped-Loot-Modus. */
    protected void preview(GuiGraphics g, int x, int y, int w, int h, ItemStack stack, int percent,
                           String text, int style) {
        g.drawCenteredString(font, text, x + w / 2, y, 0xFFFFFFFF);
        round(g, x, y + 12, w, h - 12, button(false));
        g.enableScissor(x, y + 13, x + w, y + h - 1);

        int cx = x + w / 2;
        int blockTop = y + h - 62;
        scaled(g, new ItemStack(Items.GRASS_BLOCK), cx, blockTop + 28, 3.5F, 3.5F);

        double time = System.currentTimeMillis() / 1000.0;
        float scale = 2.0F * percent / 100.0F;
        float bob = (style == 2 || style == 5) ? 0 : (float) Math.sin(time * 2.5) * 3;
        float cy = blockTop - 8 * scale + 2 + bob;
        float sx = 1;
        if (style == 0 || style == 3) sx = (float) Math.max(0.12, Math.abs(Math.cos(time * 2)));
        if (style == 2 || style == 5) sx = 0.7F;

        if (style == 6) {
            scaled(g, stack, cx, blockTop + 14, scale, scale * 0.35F);
        } else {
            if (style >= 0 && style <= 2) {
                // 3D: versetzte Schichten zeigen die Dicke
                float depth = style == 0 ? (float) Math.sin(time * 2) * 3 : 3;
                scaled(g, stack, cx + depth * scale, cy, scale * sx, scale);
                scaled(g, stack, cx + depth * scale / 2, cy, scale * sx, scale);
            }
            scaled(g, stack, cx, cy, scale * sx, scale);
        }
        g.disableScissor();
    }

    private ItemEntity previewEntity;

    /** Echtes Boden-Item ueber einem Grasblock, mit demselben Renderer wie in der Welt. */
    protected void groundPreview(GuiGraphics g, int x, int y, int w, int h, ItemStack stack, String text) {
        g.drawCenteredString(font, text, x + w / 2, y, 0xFFFFFFFF);
        round(g, x, y + 12, w, h - 12, button(false));
        g.enableScissor(x, y + 13, x + w, y + h - 1);

        int cx = x + w / 2;
        int blockTop = y + h - 62;
        scaled(g, new ItemStack(Items.GRASS_BLOCK), cx, blockTop + 28, 3.5F, 3.5F);

        if (minecraft.level != null) {
            if (previewEntity == null || !ItemStack.isSameItem(previewEntity.getItem(), stack)) {
                previewEntity = new ItemEntity(minecraft.level, 0, 0, 0, stack.copy());
            }
            previewEntity.tickCount = (int) (System.currentTimeMillis() / 50 % 100000);
            var renderer = minecraft.getEntityRenderDispatcher().getRenderer(previewEntity);
            EntityRenderState state = renderer.createRenderState(previewEntity, 1.0F);
            state.lightCoords = 15728880;
            // In der Vorschau schaut die Kamera immer von vorne
            if (state instanceof ItemEntityRenderState) ((LootState) (Object) state).zr1$facing(180.0F, 25.0F);
            Quaternionf rotation = new Quaternionf().rotateZ((float) Math.PI).rotateX(-0.45F);
            g.submitEntityRenderState(state, 60.0F, new Vector3f(), rotation, null,
                    x, blockTop + 14 - 75, x + w, blockTop + 14 + 75);
        }
        g.disableScissor();
    }

    /** Umschalter oben rechts auf den Seiten fuer Boden-Items. */
    protected void lootTabs(boolean sizePage) {
        button(left + panelW - 130, top + 8, 52, 16, () -> "Style",
                () -> minecraft.setScreen(new LootScreen())).selectedWhen(() -> !sizePage);
        button(left + panelW - 74, top + 8, 52, 16, () -> "Size",
                () -> minecraft.setScreen(new ItemScaleScreen())).selectedWhen(() -> sizePage);
    }

    private void scaled(GuiGraphics g, ItemStack stack, float cx, float cy, float sx, float sy) {
        g.pose().pushMatrix();
        g.pose().translate(cx, cy);
        g.pose().scale(sx, sy);
        g.renderItem(stack, -8, -8);
        g.pose().popMatrix();
    }

    protected ZButton button(int x, int y, int w, int h, java.util.function.Supplier<String> label, Runnable action) {
        return addRenderableWidget(new ZButton(x, y, w, h, label, null, action));
    }

    protected void backButton(Runnable reset) {
        int w = Math.min(100, (panelW - 26) / 2);
        int y = top + panelH - 26;
        button(left + 10, y, w, 18, () -> "Back", () -> minecraft.setScreen(new MainScreen()));
        if (reset != null) {
            button(left + panelW - 10 - w, y, w, 18, () -> "Reset to default", () -> {
                reset.run();
                rebuildWidgets();
            });
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
