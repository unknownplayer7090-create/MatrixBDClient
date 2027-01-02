package me.matrixbd.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class YouTubeScreen extends Screen {
    private final long opened = System.currentTimeMillis();
    private EditBox code;
    private String message = "Enter the unlock code";

    public YouTubeScreen() {
        super(Component.literal("YouTube"));
    }

    @Override
    protected void init() {
        if (Settings.youtubeUnlocked) return;
        code = new EditBox(font, width / 2 - 90, height / 2 - 40, 180, 20, Component.literal("Code"));
        code.setMaxLength(40);
        addRenderableWidget(code);
        setInitialFocus(code);
    }

    private String[] buttons() {
        if (!Settings.youtubeUnlocked) return new String[]{"Unlock", "Back"};
        return new String[]{"Paste API key" + (Settings.apiKey.isEmpty() ? "" : " (saved)"),
                "Paste live link" + (Settings.videoId.isEmpty() ? "" : " (saved)"),
                "Like counter: " + (Mod.YT_LIKES.on ? "On" : "Off"),
                "Live chat: " + (Mod.YT_CHAT.on ? "On" : "Off"),
                "Watching now: " + (Mod.YT_VIEWERS.on ? "On" : "Off"),
                "Subscribers: " + (Mod.YT_SUBS.on ? "On" : "Off"),
                "Like goal: " + (Mod.YT_GOAL.on ? "On" : "Off"),
                "Live time: " + (Mod.YT_UPTIME.on ? "On" : "Off"),
                "Goal: " + Settings.likeGoal + " likes", "Back"};
    }

    private int colX(int i) {
        return Settings.youtubeUnlocked ? width / 2 - 148 + (i % 2) * 150 : width / 2 - 90;
    }

    private int colW() {
        return Settings.youtubeUnlocked ? 146 : 180;
    }

    private int rowY(int i) {
        return Settings.youtubeUnlocked ? height / 2 - 62 + (i / 2) * 24 : height / 2 - 12 + i * 24;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        Fx.begin(g, width, height, opened);
        Ui.round(g, width / 2 - 160, height / 2 - 100, 320, 200, Settings.panel());
        Ui.centered(g, font, "YouTube Live", width / 2, height / 2 - 90, 0xFFFF4050);
        String info = Settings.youtubeUnlocked ? YouTube.status : message;
        Ui.centered(g, font, info, width / 2, height / 2 - 76, Ui.GREY);
        String[] buttons = buttons();
        for (int i = 0; i < buttons.length; i++) {
            Ui.button(g, font, colX(i), rowY(i), colW(), 20, buttons[i], mouseX, mouseY);
        }
        super.extractRenderState(g, mouseX, mouseY, delta);
        Fx.end(g);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        String[] buttons = buttons();
        for (int i = 0; i < buttons.length; i++) {
            if (!Ui.in(event.x(), event.y(), colX(i), rowY(i), colW(), 20)) continue;
            if (i == buttons.length - 1) {
                minecraft.gui.setScreen(new ModMenuScreen(false));
                return true;
            }
            if (!Settings.youtubeUnlocked) {
                if (YouTube.checkCode(code.getValue())) {
                    Settings.youtubeUnlocked = true;
                    Mod.save();
                    rebuildWidgets();
                } else {
                    message = "Wrong code";
                }
                return true;
            }
            String clipboard = minecraft.keyboardHandler.getClipboard().trim();
            switch (i) {
                case 0 -> Settings.apiKey = clipboard.matches("[A-Za-z0-9_-]{20,100}") ? clipboard : "";
                case 1 -> Settings.videoId = YouTube.videoId(clipboard);
                case 2 -> Mod.YT_LIKES.on = !Mod.YT_LIKES.on;
                case 3 -> Mod.YT_CHAT.on = !Mod.YT_CHAT.on;
                case 4 -> Mod.YT_VIEWERS.on = !Mod.YT_VIEWERS.on;
                case 5 -> Mod.YT_SUBS.on = !Mod.YT_SUBS.on;
                case 6 -> Mod.YT_GOAL.on = !Mod.YT_GOAL.on;
                case 7 -> Mod.YT_UPTIME.on = !Mod.YT_UPTIME.on;
                default -> Settings.likeGoal = Settings.likeGoal >= 1000 ? 50 : Settings.likeGoal * 2;
            }
            YouTube.restart();
            Mod.save();
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
