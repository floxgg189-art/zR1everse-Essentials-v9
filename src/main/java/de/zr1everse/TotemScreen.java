package de.zr1everse;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class TotemScreen extends ZScreen {
    @Override protected String pageName() { return "Totem"; }
    @Override protected ItemStack pageIcon() { return new ItemStack(Items.TOTEM_OF_UNDYING); }

    @Override
    protected void init() {
        super.init();
        int w = panelW / 2 - 14;
        addRenderableWidget(new ZSlider(left + 10, top + 32, w, "Totem Size",
                () -> Config.get.totemSize, v -> Config.get.totemSize = v, 200));
        button(left + 10, top + 60, w, 18, () -> "Totem Pop " + (Config.get.totemPopOn ? "On" : "Off"),
                () -> Config.get.totemPopOn = !Config.get.totemPopOn);
        addRenderableWidget(new ZSlider(left + 10, top + 82, w, "Pop Size",
                () -> Config.get.totemPopSize, v -> Config.get.totemPopSize = v, 200));
        button(left + 10, top + 110, w, 18, () -> "Replay", () -> play(false));
        button(left + 10, top + 132, w, 18, () -> "Test in game", () -> play(true));
        backButton(() -> {
            Config.get.totemSize = 100;
            Config.get.totemPopOn = true;
            Config.get.totemPopSize = 100;
        });
    }

    /** Spielt den Totem-Pop nur lokal ab, es geht nichts an den Server. */
    private void play(boolean closeMenu) {
        var connection = minecraft.getConnection();
        if (connection == null || minecraft.player == null) return;
        var packet = new ClientboundEntityEventPacket(minecraft.player, (byte) 35);
        if (closeMenu) minecraft.setScreen(null);
        connection.handleEntityEvent(packet);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        preview(g, left + panelW / 2 + 4, top + 30, panelW / 2 - 14, panelH - 62,
                new ItemStack(Items.TOTEM_OF_UNDYING), Config.get.totemSize,
                "Totem " + Config.get.totemSize + "%", -1);
    }
}
