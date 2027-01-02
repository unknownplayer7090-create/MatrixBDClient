package me.matrixbd.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.List;

public class WaypointScreen extends Screen {
    private final long opened = System.currentTimeMillis();
    private EditBox name;

    public WaypointScreen() {
        super(Component.literal("Waypoints"));
    }

    @Override
    protected void init() {
        name = new EditBox(font, width / 2 - 120, height / 2 - 80, 160, 18, Component.literal("Name"));
        name.setMaxLength(16);
        addRenderableWidget(name);
        setInitialFocus(name);
    }

    private int rowY(int i) {
        return height / 2 - 54 + i * 22;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        Fx.begin(g, width, height, opened);
        Ui.round(g, width / 2 - 132, height / 2 - 108, 264, 216, Settings.panel());
        Ui.centered(g, font, "Waypoints (type a name, then Add)", width / 2, height / 2 - 98, Settings.accent());
        Ui.button(g, font, width / 2 + 46, height / 2 - 80, 74, 18, "Add here", mouseX, mouseY);
        if (minecraft.player == null) {
            Fx.end(g);
            return;
        }
        List<Waypoints.Point> points = Waypoints.list(minecraft);
        for (int i = 0; i < points.size(); i++) {
            Waypoints.Point p = points.get(i);
            g.text(font, p.name(), width / 2 - 120, rowY(i) + 2, Settings.colorAt(p.color()));
            // click the square to change the color
            Ui.round(g, width / 2 + 54, rowY(i) + 3, 16, 16, Settings.colorAt(p.color()));
            g.text(font, p.x() + " " + p.y() + " " + p.z() + "  (" + p.distance(minecraft) + "m)",
                    width / 2 - 120, rowY(i) + 12, Ui.GREY);
            Ui.button(g, font, width / 2 + 76, rowY(i) + 2, 44, 18, "Delete", mouseX, mouseY);
        }
        Ui.button(g, font, width / 2 - 40, height / 2 + 82, 80, 18, "Back", mouseX, mouseY);
        Ui.button(g, font, width / 2 + 46, height / 2 + 82, 80, 18, "Copy XYZ", mouseX, mouseY);
        super.extractRenderState(g, mouseX, mouseY, delta);
        Fx.end(g);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (minecraft.player == null) return super.mouseClicked(event, doubleClick);
        List<Waypoints.Point> points = Waypoints.list(minecraft);
        if (Ui.in(event.x(), event.y(), width / 2 + 46, height / 2 + 82, 80, 18)) {
            minecraft.keyboardHandler.setClipboard(minecraft.player.getBlockX() + " "
                    + minecraft.player.getBlockY() + " " + minecraft.player.getBlockZ());
            Tools.popup("Position copied");
            return true;
        }
        if (Ui.in(event.x(), event.y(), width / 2 + 46, height / 2 - 80, 74, 18)) {
            if (points.stream().filter(p -> !p.name().equals("Death")).count() < Waypoints.MAX) {
                // commas and semicolons separate the saved values, so they are removed from names
                String text = name.getValue().replaceAll("[,;]", "").trim();
                points.add(new Waypoints.Point(text.isEmpty() ? "Point " + (points.size() + 1) : text,
                        minecraft.player.getBlockX(), minecraft.player.getBlockY(), minecraft.player.getBlockZ(), 0));
                Waypoints.save(minecraft, points);
                Mod.WAYPOINTS.on = true;
                Mod.save();
                name.setValue("");
            }
            return true;
        }
        for (int i = 0; i < points.size(); i++) {
            if (Ui.in(event.x(), event.y(), width / 2 + 54, rowY(i) + 3, 16, 16)) {
                Waypoints.Point p = points.get(i);
                points.set(i, new Waypoints.Point(p.name(), p.x(), p.y(), p.z(), (p.color() + 1) % 5));
                Waypoints.save(minecraft, points);
                return true;
            }
            if (Ui.in(event.x(), event.y(), width / 2 + 76, rowY(i) + 2, 44, 18)) {
                points.remove(i);
                Waypoints.save(minecraft, points);
                return true;
            }
        }
        if (Ui.in(event.x(), event.y(), width / 2 - 40, height / 2 + 82, 80, 18)) {
            minecraft.gui.setScreen(new ModMenuScreen(false));
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
