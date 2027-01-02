package me.matrixbd.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/** Settings of one mod. Only mods that need a key show a keybind. */
public class ModSettingsScreen extends Screen {
    private final long opened = System.currentTimeMillis();
    private final Mod mod;
    private boolean listening;

    public ModSettingsScreen(Mod mod) {
        super(Component.literal(mod.label));
        this.mod = mod;
    }

    private boolean needsKey() {
        return mod == Mod.ZOOM || mod == Mod.FREELOOK || mod == Mod.SPRINT || mod == Mod.SNEAK
                || mod == Mod.FULLBRIGHT;
    }

    // Zoom and freelook are held; the others are switched on and off by their key
    private int key() {
        return mod == Mod.ZOOM ? Settings.zoomKey : mod == Mod.FREELOOK ? Settings.freelookKey : mod.key;
    }

    private void setKey(int key) {
        if (mod == Mod.ZOOM) Settings.zoomKey = key;
        else if (mod == Mod.FREELOOK) Settings.freelookKey = key;
        else mod.key = key;
    }

    private List<String> rows() {
        List<String> rows = new ArrayList<>();
        rows.add("Enabled: " + (mod.on ? "Yes" : "No"));
        if (needsKey()) {
            String name = listening ? "press a key..." : key() == 0 ? "None"
                    : InputConstants.Type.KEYSYM.getOrCreate(key()).getDisplayName().getString();
            rows.add((mod == Mod.ZOOM || mod == Mod.FREELOOK ? "Hold key: " : "Toggle key: ") + name);
        }
        if (mod.hud) {
            rows.add("Color: " + (mod.color < 0 ? "Theme" : Settings.COLOR_NAMES[mod.color]));
            rows.add("Background: " + (mod.background ? "On" : "Off"));
            rows.add("Opacity: " + (mod.opacity < 0 ? "Default" : mod.opacity + "%"));
            rows.add("Size: " + Math.round(mod.scale * 100) + "%");
            rows.add("Reset this mod");
        }
        if (mod == Mod.CROSSHAIR) {
            rows.add("Style: " + Crosshair.STYLES[Settings.crosshair]);
            rows.add("Color: " + (mod.color < 0 ? "Theme" : Settings.COLOR_NAMES[mod.color]));
            rows.add("Size: " + Math.round(mod.scale * 100) + "%");
        }
        rows.add("Back");
        return rows;
    }

    private int rowY(int i) {
        return height / 2 - 70 + i * 24;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        Fx.begin(g, width, height, opened);
        List<String> rows = rows();
        Ui.round(g, width / 2 - 100, height / 2 - 100, 200, 38 + rows.size() * 24, Settings.panel());
        Ui.centered(g, font, mod.label, width / 2, height / 2 - 88, mod.accent());
        for (int i = 0; i < rows.size(); i++) {
            Ui.button(g, font, width / 2 - 90, rowY(i), 180, 20, rows.get(i), mouseX, mouseY);
        }
        Fx.end(g);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        List<String> rows = rows();
        for (int i = 0; i < rows.size(); i++) {
            if (!Ui.in(event.x(), event.y(), width / 2 - 90, rowY(i), 180, 20)) continue;
            String row = rows.get(i);
            if (row.equals("Back")) {
                minecraft.gui.setScreen(new ModMenuScreen(false));
                return true;
            }
            if (row.startsWith("Enabled")) mod.on = !mod.on;
            else if (row.startsWith("Hold key") || row.startsWith("Toggle key")) listening = true;
            else if (row.startsWith("Color")) mod.color = mod.color >= Settings.COLOR_NAMES.length - 1 ? -1 : mod.color + 1;
            else if (row.startsWith("Background")) mod.background = !mod.background;
            else if (row.startsWith("Opacity")) mod.opacity = mod.opacity >= 100 ? -1 : mod.opacity < 0 ? 0 : mod.opacity + 25;
            else if (row.startsWith("Size")) mod.scale = mod.scale >= 1.95f ? 0.5f : mod.scale + 0.1f;
            else if (row.startsWith("Style")) Settings.crosshair = (Settings.crosshair + 1) % Crosshair.STYLES.length;
            else mod.reset();
            Mod.save();
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (!listening) return super.keyPressed(event);
        int key = event.key();
        // Esc, Delete and Backspace remove the keybind. The menu key stays reserved.
        setKey(key == 256 || key == 261 || key == 259 || key == Settings.menuKey ? 0 : Math.max(0, key));
        listening = false;
        Mod.save();
        return true;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
