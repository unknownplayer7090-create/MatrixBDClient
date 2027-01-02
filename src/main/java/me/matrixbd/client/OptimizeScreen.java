package me.matrixbd.client;

import net.minecraft.client.CloudStatus;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ParticleStatus;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;
import java.util.function.IntFunction;
import java.util.function.IntSupplier;

/** Animated performance menu. It only changes normal Minecraft options and our own mods. */
public class OptimizeScreen extends Screen {
    private static final int W = 400, H = 232, ROW = 23, LIST_H = 161;
    private static final String[] CATEGORIES = {"All", "World", "Details", "Screen"};
    private static final String[] PRESETS = {"Max FPS", "Balanced", "Quality"};

    /** One setting. A setting from 0 to 1 is drawn as a switch, everything else as a slider. */
    private static final class Row {
        final String name, category, info;
        final int min, max, step;
        final IntSupplier get;
        final IntConsumer set;
        final IntFunction<String> show;
        float shownValue = -1, hover;

        Row(String category, String name, String info, int min, int max, int step,
            IntSupplier get, IntConsumer set, IntFunction<String> show) {
            this.category = category;
            this.name = name;
            this.info = info;
            this.min = min;
            this.max = max;
            this.step = step;
            this.get = get;
            this.set = set;
            this.show = show;
        }

        boolean isSwitch() {
            return min == 0 && max == 1;
        }
    }

    private final List<Row> rows = new ArrayList<>();
    private final int[] graph = new int[30];
    private final long opened = System.currentTimeMillis();
    private long lastSample;
    private String category = "All";
    private float scroll;
    private int scrollTarget;
    private Row dragging, pointed;

    public OptimizeScreen() {
        super(Component.literal("Optimize"));
    }

    @Override
    protected void init() {
        rows.clear();
        Options o = minecraft.options;
        add("World", "Render distance", "How far you see. The biggest FPS setting.", 2, 32, 1,
                () -> o.renderDistance().get(), v -> o.renderDistance().set(v), v -> v + " chunks");
        add("World", "Simulation distance", "How far away things keep working.", 5, 16, 1,
                () -> o.simulationDistance().get(), v -> o.simulationDistance().set(v), v -> v + " chunks");
        add("World", "Entity distance", "How far mobs and items are drawn.", 50, 200, 25,
                () -> (int) Math.round(o.entityDistanceScaling().get() * 100),
                v -> o.entityDistanceScaling().set(v / 100.0), v -> v + "%");
        add("World", "Clouds", "Off is fastest.", 0, CloudStatus.values().length - 1, 1,
                () -> o.cloudStatus().get().ordinal(), v -> o.cloudStatus().set(CloudStatus.values()[v]),
                v -> CloudStatus.values()[v].name());
        add("World", "Biome blend", "Smooths grass colors between biomes.", 0, 7, 1,
                () -> o.biomeBlendRadius().get(), v -> o.biomeBlendRadius().set(v), String::valueOf);
        add("Details", "Particles", "Fewer particles help in big fights.", 0, ParticleStatus.values().length - 1, 1,
                () -> o.particles().get().ordinal(), v -> o.particles().set(ParticleStatus.values()[v]),
                v -> ParticleStatus.values()[v].name());
        toggle("Details", "Entity shadows", "Round shadows under mobs.",
                () -> o.entityShadows().get(), v -> o.entityShadows().set(v));
        toggle("Details", "Smooth lighting", "Soft shading on blocks.",
                () -> o.ambientOcclusion().get(), v -> o.ambientOcclusion().set(v));
        toggle("Details", "No Fog", "Hides distance fog.",
                () -> Mod.NO_FOG.on, v -> Mod.NO_FOG.on = v);
        toggle("Screen", "Full brightness", "See in the dark. Some servers forbid it.",
                () -> Mod.FULLBRIGHT.on, v -> Mod.FULLBRIGHT.on = v);
        add("Screen", "FPS limit", "The highest value means unlimited.", 30, 260, 10,
                () -> o.framerateLimit().get(), v -> o.framerateLimit().set(v),
                v -> v >= 260 ? "Unlimited" : v + " FPS");
        toggle("Screen", "VSync", "Stops tearing but limits FPS.",
                () -> o.enableVsync().get(), v -> o.enableVsync().set(v));
        toggle("Screen", "View bobbing", "Camera shake while walking.",
                () -> o.bobView().get(), v -> o.bobView().set(v));
        add("Screen", "Menu blur", "Blur behind menus.", 0, 10, 1,
                () -> o.menuBackgroundBlurriness().get(), v -> o.menuBackgroundBlurriness().set(v),
                v -> v == 0 ? "Off" : String.valueOf(v));
    }

    private void add(String cat, String name, String info, int min, int max, int step,
                     IntSupplier get, IntConsumer set, IntFunction<String> show) {
        rows.add(new Row(cat, name, info, min, max, step, get, set, show));
    }

    private void toggle(String cat, String name, String info,
                        java.util.function.BooleanSupplier get, java.util.function.Consumer<Boolean> set) {
        add(cat, name, info, 0, 1, 1, () -> get.getAsBoolean() ? 1 : 0, v -> set.accept(v == 1),
                v -> v == 1 ? "On" : "Off");
    }

    private void preset(int which) {
        Options o = minecraft.options;
        o.renderDistance().set(new int[]{6, 10, 16}[which]);
        o.simulationDistance().set(new int[]{5, 8, 12}[which]);
        o.entityDistanceScaling().set(new double[]{0.75, 1.0, 1.25}[which]);
        o.cloudStatus().set(which == 0 ? CloudStatus.OFF : CloudStatus.FANCY);
        o.particles().set(which == 0 ? ParticleStatus.MINIMAL : which == 1 ? ParticleStatus.DECREASED : ParticleStatus.ALL);
        o.entityShadows().set(which != 0);
        o.ambientOcclusion().set(which != 0);
        o.biomeBlendRadius().set(new int[]{0, 2, 5}[which]);
        o.framerateLimit().set(which == 2 ? 120 : 260);
        o.enableVsync().set(false);
    }

    private List<Row> shown() {
        return rows.stream().filter(r -> category.equals("All") || r.category.equals(category)).toList();
    }

    private float fit() {
        return Math.min(1f, Math.min(width / (W + 8f), height / (H + 8f)));
    }

    private double localX(double x) {
        return (x - width / 2.0) / fit() + width / 2.0;
    }

    private double localY(double y) {
        return (y - height / 2.0) / fit() + height / 2.0;
    }

    private int left() {
        return (width - W) / 2;
    }

    private int top() {
        return (height - H) / 2;
    }

    private static float ease(float from, float to, float delta) {
        return from + (to - from) * Math.min(1f, delta * 0.4f);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int realX, int realY, float delta) {
        int mouseX = (int) localX(realX), mouseY = (int) localY(realY);
        int x = left(), y = top(), accent = Settings.accent();
        long now = System.currentTimeMillis();
        float open = Math.min(1f, (now - opened) / 300f);
        float rest = (1 - open) * (1 - open) * (1 - open);

        g.pose().pushMatrix();
        g.pose().translate(width / 2f, height / 2f + rest * 60);
        g.pose().scale(fit() * (1 - rest * 0.15f), fit() * (1 - rest * 0.15f));
        g.pose().translate(-width / 2f, -height / 2f);

        Ui.round(g, x, y, W, H, 0xF0101226);
        g.fillGradient(x + 2, y + 2, x + W - 2, y + H / 2, (accent & 0xFFFFFF) | 0x30000000, 0x00000000);
        for (int i = 0; i < 30; i++) {
            int px = x + 4 + (i * 97 + 13) % (W - 8);
            int py = y + H - 4 - (int) ((now / (40 + i % 5 * 14) + i * 47L) % (H - 8));
            g.fill(px, py, px + 1, py + 1, (accent & 0xFFFFFF) | 0xA0000000);
        }

        // Categories and menu color
        Ui.centered(g, font, "Matrix BD", x + 38, y + 10, accent);
        Ui.centered(g, font, "Optimize", x + 38, y + 21, Ui.GREY);
        for (int i = 0; i < CATEGORIES.length; i++) {
            int cy = y + 40 + i * 24;
            boolean selected = category.equals(CATEGORIES[i]);
            boolean hover = Ui.in(mouseX, mouseY, x + 6, cy, 64, 20);
            Ui.round(g, x + (hover ? 8 : 6), cy, 64, 20, selected ? accent : hover ? 0x50FFFFFF : 0x20FFFFFF);
            Ui.centered(g, font, CATEGORIES[i], x + (hover ? 40 : 38), cy + 6, selected ? 0xFF000000 : Ui.WHITE);
        }
        g.text(font, "Colour", x + 8, y + H - 34, Ui.GREY);
        for (int i = 0; i < 5; i++) {
            int cx = x + 7 + i * 13;
            if (i == Settings.color) Ui.round(g, cx - 1, y + H - 22, 13, 13, Ui.WHITE);
            Ui.round(g, cx, y + H - 21, 11, 11, Settings.colorAt(i));
        }

        // Presets
        for (int i = 0; i < PRESETS.length; i++) {
            Ui.button(g, font, x + 78 + i * 68, y + 8, 64, 20, PRESETS[i], mouseX, mouseY);
        }

        // Settings list with smooth scrolling
        scroll = ease(scroll, scrollTarget, delta);
        int listX = x + 78, listY = y + 36;
        pointed = null;
        List<Row> list = shown();
        for (int i = 0; i < list.size(); i++) {
            Row row = list.get(i);
            int ry = listY + Math.round((i - scroll) * ROW);
            if (ry < listY - 2 || ry + 20 > listY + LIST_H + 2) continue;
            boolean hover = row == dragging || Ui.in(mouseX, mouseY, listX, ry, 200, 20);
            if (hover) pointed = row;
            row.hover = ease(row.hover, hover ? 1 : 0, delta);
            int rx = listX + Math.round(row.hover * 3);
            Ui.round(g, rx, ry, 200, 20, hover ? 0x48FFFFFF : 0x22FFFFFF);
            g.text(font, row.name, rx + 6, ry + 6, Ui.WHITE);

            float target = (row.get.getAsInt() - row.min) / (float) (row.max - row.min);
            row.shownValue = row.shownValue < 0 ? target : ease(row.shownValue, target, delta);
            String value = row.show.apply(row.get.getAsInt());
            if (row.isSwitch()) {
                g.text(font, value, rx + 166 - font.width(value), ry + 6, Ui.GREY);
                Ui.round(g, rx + 172, ry + 5, 22, 10, row.get.getAsInt() == 1 ? accent : 0xFF45454F);
                Ui.round(g, rx + 173 + Math.round(row.shownValue * 12), ry + 6, 8, 8, Ui.WHITE);
            } else {
                g.text(font, value, rx + 194 - font.width(value), ry + 3, Ui.WHITE);
                int knob = rx + 118 + Math.round(row.shownValue * 74);
                g.fill(rx + 118, ry + 14, rx + 192, ry + 16, 0xFF45454F);
                g.fill(rx + 118, ry + 14, knob, ry + 16, accent);
                Ui.round(g, knob - 3, ry + 12, 6, 6, Ui.WHITE);
            }
        }
        int hidden = Math.max(0, list.size() - LIST_H / ROW);
        if (hidden > 0) {
            int bar = LIST_H * (LIST_H / ROW) / list.size();
            int by = listY + Math.round((LIST_H - bar) * Math.min(1f, scroll / hidden));
            Ui.round(g, listX + 205, by, 3, bar, accent);
        }

        // Live FPS, memory and help text
        int px = x + 290;
        if (now - lastSample > 150) {
            lastSample = now;
            System.arraycopy(graph, 1, graph, 0, graph.length - 1);
            graph[graph.length - 1] = minecraft.getFps();
        }
        Ui.round(g, px, y + 8, 104, H - 40, 0x28FFFFFF);
        g.text(font, minecraft.getFps() + " FPS", px + 8, y + 16, accent);
        int best = 1;
        for (int value : graph) best = Math.max(best, value);
        for (int i = 0; i < graph.length; i++) {
            int tall = graph[i] * 40 / best;
            g.fill(px + 7 + i * 3, y + 72 - tall, px + 9 + i * 3, y + 72, (accent & 0xFFFFFF) | 0xC0000000);
        }
        Runtime r = Runtime.getRuntime();
        g.text(font, "Memory", px + 8, y + 80, Ui.GREY);
        g.text(font, (r.totalMemory() - r.freeMemory()) / 1048576 + " / " + r.maxMemory() / 1048576 + " MB",
                px + 8, y + 91, Ui.WHITE);
        String help = pointed == null ? "Point at a setting to see what it does." : pointed.info;
        int line = y + 110;
        String text = "";
        for (String word : help.split(" ")) {
            String longer = text.isEmpty() ? word : text + " " + word;
            if (font.width(longer) > 90 && !text.isEmpty()) {
                g.text(font, text, px + 8, line, Ui.GREY);
                line += 11;
                text = word;
            } else {
                text = longer;
            }
        }
        g.text(font, text, px + 8, line, Ui.GREY);

        Ui.button(g, font, x + 78, y + H - 28, 200, 20, "Minecraft settings", mouseX, mouseY);
        Ui.button(g, font, px, y + H - 28, 104, 20, "Done", mouseX, mouseY);
        g.pose().popMatrix();
    }

    private void drag(double mouseX) {
        int rx = left() + 81;
        float part = (float) Math.max(0, Math.min(1, (mouseX - rx - 118) / 74.0));
        int value = dragging.min + Math.round(part * (dragging.max - dragging.min) / dragging.step) * dragging.step;
        if (value != dragging.get.getAsInt()) dragging.set.accept(value);
    }

    private void saveAll() {
        minecraft.options.save();
        Mod.save();
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = localX(event.x()), my = localY(event.y());
        int x = left(), y = top();
        for (int i = 0; i < CATEGORIES.length; i++) {
            if (Ui.in(mx, my, x + 6, y + 40 + i * 24, 64, 20)) {
                category = CATEGORIES[i];
                scrollTarget = 0;
                scroll = 0;
                return true;
            }
        }
        for (int i = 0; i < 5; i++) {
            if (Ui.in(mx, my, x + 7 + i * 13, y + H - 21, 11, 11)) {
                Settings.color = i;
                saveAll();
                return true;
            }
        }
        for (int i = 0; i < PRESETS.length; i++) {
            if (Ui.in(mx, my, x + 78 + i * 68, y + 8, 64, 20)) {
                preset(i);
                saveAll();
                return true;
            }
        }
        if (Ui.in(mx, my, x + 78, y + H - 28, 200, 20)) {
            saveAll();
            minecraft.gui.setScreen(new OptionsScreen(this, minecraft.options, false));
            return true;
        }
        if (Ui.in(mx, my, x + 290, y + H - 28, 104, 20)) {
            onClose();
            return true;
        }
        List<Row> list = shown();
        for (int i = 0; i < list.size(); i++) {
            Row row = list.get(i);
            int ry = y + 36 + Math.round((i - scroll) * ROW);
            if (ry < y + 34 || ry + 20 > y + 36 + LIST_H + 2 || !Ui.in(mx, my, x + 78, ry, 203, 20)) continue;
            if (row.isSwitch()) {
                row.set.accept(1 - row.get.getAsInt());
                saveAll();
            } else {
                dragging = row;
                drag(mx);
            }
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (dragging == null) return super.mouseDragged(event, dragX, dragY);
        drag(localX(event.x()));
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (dragging != null) {
            dragging = null;
            saveAll();
        }
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int max = Math.max(0, shown().size() - LIST_H / ROW);
        scrollTarget = Math.max(0, Math.min(max, scrollTarget - (int) Math.signum(scrollY)));
        return true;
    }

    @Override
    public void removed() {
        saveAll();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
