package de.zr1everse;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

public class ZButton extends AbstractWidget {
    private final Supplier<String> label;
    private final Runnable action;
    private final ItemStack icon;
    private BooleanSupplier selected = () -> false;
    private BiConsumer<GuiGraphics, ZButton> decoration = (g, button) -> { };
    private float hover;
    private long lastFrame;

    public ZButton(int x, int y, int w, int h, Supplier<String> label, ItemStack icon, Runnable action) {
        super(x, y, w, h, Component.literal(label.get()));
        this.label = label;
        this.icon = icon;
        this.action = action;
    }

    public ZButton selectedWhen(BooleanSupplier value) {
        selected = value;
        return this;
    }

    /** Zusatzzeichnung, die beim Vergroessern mitwaechst. */
    public ZButton decorate(BiConsumer<GuiGraphics, ZButton> value) {
        decoration = value;
        return this;
    }

    @Override
    public void playDownSound(SoundManager sounds) {
        sounds.play(SimpleSoundInstance.forUI(SoundEvents.AMETHYST_BLOCK_CHIME, 1.5F, 1.0F));
        sounds.play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.2F));
    }

    @Override
    protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float delta) {
        // weich wachsen und wieder schrumpfen, unabhaengig von der Bildrate
        long now = System.currentTimeMillis();
        float step = Math.min(1.0F, (now - lastFrame) / 120.0F);
        lastFrame = now;
        hover = isHovered() ? Math.min(1.0F, hover + step) : Math.max(0.0F, hover - step);
        float grow = (height >= 40 ? 7.0F : 3.0F) * hover * (2.0F - hover);

        g.pose().pushMatrix();
        g.pose().translate(getX() + width / 2.0F, getY() + height / 2.0F);
        g.pose().scale((width + grow) / width, (height + grow) / height);
        g.pose().translate(-(getX() + width / 2.0F), -(getY() + height / 2.0F));

        boolean active = isHoveredOrFocused() || selected.getAsBoolean();
        ZScreen.round(g, getX(), getY(), width, height, ZScreen.button(active));
        var font = Minecraft.getInstance().font;
        int cx = getX() + width / 2;
        String text = label.get();
        if (icon != null && text.isEmpty()) {
            g.renderItem(icon, cx - 8, getY() + (height - 16) / 2);
        } else if (icon != null) {
            String[] lines = text.split("\n");
            int y = getY() + (height - 20 - lines.length * 10) / 2;
            g.renderItem(icon, cx - 8, y);
            for (int i = 0; i < lines.length; i++) {
                g.drawCenteredString(font, lines[i], cx, y + 20 + i * 10, 0xFFFFFFFF);
            }
        } else {
            g.drawCenteredString(font, text, cx, getY() + (height - 8) / 2, 0xFFFFFFFF);
        }
        decoration.accept(g, this);
        g.pose().popMatrix();
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        action.run();
        Config.save();
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
