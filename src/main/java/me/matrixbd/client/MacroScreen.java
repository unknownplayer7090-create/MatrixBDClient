package me.matrixbd.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** One key sends one command, once per press. */
public class MacroScreen extends Screen {
    private int waiting = -1;

    public MacroScreen() {
        super(Component.literal("Macros"));
    }

    private static String key(int code) {
        return code == 0 ? "None" : InputConstants.Type.KEYSYM.getOrCreate(code).getDisplayName().getString();
    }

    private int rowY(int i) {
        return height / 2 - 50 + i * 24;
    }

    private String label(int i) {
        int slot = i / 2;
        if (i % 2 == 0) return "Key " + (slot + 1) + ": " + (waiting == slot ? "..." : key(Settings.macroKeys[slot]));
        String command = Settings.macroCommands[slot];
        return command.isEmpty() ? "Paste command " + (slot + 1) : "/" + command;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        Ui.round(g, width / 2 - 110, height / 2 - 80, 220, 160, Settings.panel());
        Ui.centered(g, font, "Macros (copy a command, then paste)", width / 2, height / 2 - 68, Settings.accent());
        for (int i = 0; i < 4; i++) {
            Ui.button(g, font, width / 2 - 95, rowY(i), 190, 20, label(i), mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        for (int i = 0; i < 4; i++) {
            if (!Ui.in(event.x(), event.y(), width / 2 - 95, rowY(i), 190, 20)) continue;
            if (i % 2 == 0) {
                waiting = i / 2;
            } else {
                String text = minecraft.keyboardHandler.getClipboard().trim();
                if (text.startsWith("/")) text = text.substring(1);
                Settings.macroCommands[i / 2] = text.length() > 100 || text.contains("\n") ? "" : text;
                Mod.save();
            }
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (waiting < 0) return super.keyPressed(event);
        int code = event.key();
        Settings.macroKeys[waiting] = code == 256 || code == 261 || code == Settings.menuKey ? 0 : Math.max(0, code);
        waiting = -1;
        Mod.save();
        return true;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
