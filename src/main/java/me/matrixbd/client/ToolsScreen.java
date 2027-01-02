package me.matrixbd.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;
import net.minecraft.world.item.ItemStack;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class ToolsScreen extends Screen {
    private final long opened = System.currentTimeMillis();
    private EditBox search;
    private boolean chat;

    public ToolsScreen() {
        super(Component.literal("Tools"));
    }

    @Override
    protected void init() {
        search = new EditBox(font, width / 2 - 140, height / 2 - 28, 190, 18, Component.literal("Search"));
        search.setMaxLength(30);
        addRenderableWidget(search);
    }

    private String[] buttons() {
        return new String[]{"Screenshots", "/spawn", "/home", "Stopwatch " + Tools.stopwatch(),
                "Timer +1 min " + Tools.timer(), "Reset times"};
    }

    private int bx(int i) {
        return width / 2 - 140 + (i % 3) * 95;
    }

    private int by(int i) {
        return height / 2 - 80 + (i / 3) * 24;
    }

    private List<String> results() {
        String word = search.getValue().toLowerCase();
        List<String> found = new ArrayList<>();
        if (chat) {
            for (String line : Tools.CHAT) {
                if (line.toLowerCase().contains(word)) found.add(line);
                if (found.size() == 8) break;
            }
        } else if (minecraft.player != null && !word.isEmpty()) {
            for (int i = 0; i < 36 && found.size() < 8; i++) {
                ItemStack stack = minecraft.player.getInventory().getItem(i);
                String name = stack.getHoverName().getString();
                if (stack.isEmpty() || !name.toLowerCase().contains(word)) continue;
                String place = i < 9 ? "hotbar " + (i + 1) : "row " + (i / 9) + ", slot " + (i % 9 + 1);
                found.add(stack.getCount() + " x " + name + "  -  " + place);
            }
        }
        return found;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        Fx.begin(g, width, height, opened);
        Ui.round(g, width / 2 - 150, height / 2 - 108, 300, 216, Settings.panel());
        Ui.centered(g, font, "Tools", width / 2, height / 2 - 98, Settings.accent());
        String[] buttons = buttons();
        for (int i = 0; i < buttons.length; i++) {
            Ui.button(g, font, bx(i), by(i), 90, 20, buttons[i], mouseX, mouseY);
        }
        Ui.button(g, font, width / 2 + 56, height / 2 - 28, 84, 18, chat ? "In: Chat" : "In: Inventory", mouseX, mouseY);
        List<String> found = results();
        for (int i = 0; i < found.size(); i++) {
            g.text(font, font.plainSubstrByWidth(found.get(i), 280), width / 2 - 140, height / 2 - 4 + i * 11, Ui.WHITE);
        }
        if (found.isEmpty()) g.text(font, "Type above to search", width / 2 - 140, height / 2 - 4, Ui.GREY);
        Ui.button(g, font, width / 2 - 40, height / 2 + 86, 80, 18, "Back", mouseX, mouseY);
        super.extractRenderState(g, mouseX, mouseY, delta);
        Fx.end(g);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        for (int i = 0; i < 6; i++) {
            if (!Ui.in(event.x(), event.y(), bx(i), by(i), 90, 20)) continue;
            switch (i) {
                case 0 -> {
                    File folder = new File(minecraft.gameDirectory, "screenshots");
                    folder.mkdirs();
                    Util.getPlatform().openFile(folder);
                }
                case 1, 2 -> {
                    if (minecraft.player != null) minecraft.player.connection.sendCommand(i == 1 ? "spawn" : "home");
                    onClose();
                }
                case 3 -> Tools.toggleWatch();
                case 4 -> Tools.addMinute();
                default -> Tools.reset();
            }
            if (i == 3) Mod.STOPWATCH.on = true;
            if (i == 4) Mod.TIMER.on = true;
            return true;
        }
        if (Ui.in(event.x(), event.y(), width / 2 + 56, height / 2 - 28, 84, 18)) {
            chat = !chat;
            return true;
        }
        if (Ui.in(event.x(), event.y(), width / 2 - 40, height / 2 + 86, 80, 18)) {
            minecraft.gui.setScreen(new LauncherScreen());
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
