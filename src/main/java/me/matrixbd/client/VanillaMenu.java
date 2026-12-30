package me.matrixbd.client;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;

/** The normal Minecraft menu, with a button that leads back. */
public class VanillaMenu extends TitleScreen {
    @Override
    protected void init() {
        super.init();
        addRenderableWidget(Button.builder(Component.literal("< Matrix BD menu"), button -> {
            MatrixBDClient.vanillaMenu = false;
            minecraft.gui.setScreen(new MatrixTitleScreen());
        }).bounds(6, 6, 110, 20).build());
    }
}
