package me.matrixbd.client;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

final class Hud {
    private static final ArrayDeque<Long> LEFT = new ArrayDeque<>();
    private static final ArrayDeque<Long> RIGHT = new ArrayDeque<>();
    private static final long START = System.currentTimeMillis();
    private static boolean leftDown, rightDown;
    static double speed, topSpeed;
    private static int bestCps;

    static void countClicks(Minecraft mc) {
        long now = System.currentTimeMillis();
        boolean left = mc.options.keyAttack.isDown();
        boolean right = mc.options.keyUse.isDown();
        if (left && !leftDown) LEFT.add(now);
        if (right && !rightDown) RIGHT.add(now);
        leftDown = left;
        rightDown = right;
        while (!LEFT.isEmpty() && now - LEFT.peek() > 1000) LEFT.poll();
        while (!RIGHT.isEmpty() && now - RIGHT.peek() > 1000) RIGHT.poll();
        bestCps = Math.max(bestCps, LEFT.size());
    }

    static int width(Mod m, Minecraft mc) {
        return switch (m) {
            case KEYS -> 64;
            case ARMOR -> 40;
            case EFFECTS -> 130;
            case YT_CHAT -> 170;
            case WAYPOINTS -> 130;
            default -> mc.font.width(m.label + "  " + value(m, mc)) + 14;
        };
    }

    static int height(Mod m) {
        return switch (m) {
            case KEYS -> 86;
            case ARMOR -> 94;
            case EFFECTS -> 50;
            case YT_CHAT -> 102;
            case WAYPOINTS -> 38;
            default -> 12;
        };
    }

    static int scaledWidth(Mod m, Minecraft mc) {
        return Math.round(width(m, mc) * m.scale);
    }

    static int scaledHeight(Mod m) {
        return Math.round(height(m) * m.scale);
    }

    // Saved positions are kept on screen, whatever the window size is
    static int screenX(Mod m, Minecraft mc, int screenWidth) {
        return Math.max(0, Math.min(m.x, screenWidth - scaledWidth(m, mc)));
    }

    static int screenY(Mod m, int screenHeight) {
        return Math.max(0, Math.min(m.y, screenHeight - scaledHeight(m)));
    }

    static void draw(Mod m, GuiGraphicsExtractor g, Minecraft mc, boolean editing) {
        g.pose().pushMatrix();
        g.pose().translate(screenX(m, mc, g.guiWidth()), screenY(m, g.guiHeight()));
        g.pose().scale(m.scale, m.scale);
        drawBox(m, g, mc, editing);
        g.pose().popMatrix();
    }

    // Which way to walk, compared with where you look
    private static String arrow(Minecraft mc, Waypoints.Point p) {
        double to = Math.toDegrees(Math.atan2(p.z() + 0.5 - mc.player.getZ(), p.x() + 0.5 - mc.player.getX())) - 90;
        int step = (int) Math.round(net.minecraft.util.Mth.wrapDegrees(to - mc.player.getYRot()) / 45.0);
        String arrows = "\u2191\u2197\u2192\u2198\u2193\u2199\u2190\u2196";
        return String.valueOf(arrows.charAt(Math.floorMod(step, 8)));
    }

    private static void text(GuiGraphicsExtractor g, Minecraft mc, String text, int x, int y, int color) {
        g.text(mc.font, text, x, y, color, Settings.textShadow);
    }

    private static int back(Mod m) {
        if (!m.background) return 0;
        return m.opacity < 0 ? Settings.hudBackground() : ((m.opacity * 255 / 100) << 24) | 0x101020;
    }

    private static void drawBox(Mod m, GuiGraphicsExtractor g, Minecraft mc, boolean editing) {
        int x = 0;
        int y = 0;
        int w = width(m, mc);
        switch (m) {
            case KEYS -> {
                key(m, g, mc, mc.options.keyUp, "W", x + 22, y, 20);
                key(m, g, mc, mc.options.keyLeft, "A", x, y + 22, 20);
                key(m, g, mc, mc.options.keyDown, "S", x + 22, y + 22, 20);
                key(m, g, mc, mc.options.keyRight, "D", x + 44, y + 22, 20);
                key(m, g, mc, mc.options.keyAttack, "LMB", x, y + 44, 31);
                key(m, g, mc, mc.options.keyUse, "RMB", x + 33, y + 44, 31);
                key(m, g, mc, mc.options.keyJump, "SPACE", x, y + 66, 64);
            }
            case ARMOR -> {
                EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS,
                        EquipmentSlot.FEET, EquipmentSlot.MAINHAND};
                int row = y;
                for (EquipmentSlot slot : slots) {
                    ItemStack stack = mc.player.getItemBySlot(slot);
                    if (stack.isEmpty()) {
                        if (!editing) continue;
                        stack = new ItemStack(Items.BARRIER);
                    }
                    Ui.round(g, x, row, 40, 18, back(m));
                    g.item(stack, x + 2, row + 1);
                    if (stack.isDamageableItem()) {
                        int percent = 100 - stack.getDamageValue() * 100 / stack.getMaxDamage();
                        text(g, mc, String.valueOf(percent), x + 21, row + 5, percent < 25 ? 0xFFFF5050 : Ui.WHITE);
                    }
                    row += 19;
                }
            }
            case YT_CHAT -> {
                Ui.round(g, x, y, w, 102, back(m));
                text(g, mc, "LIVE CHAT", x + 5, y + 3, 0xFFFF4050);
                List<String> chat = YouTube.chat;
                if (chat.isEmpty()) text(g, mc, mc.font.plainSubstrByWidth(YouTube.status, w - 10), x + 5, y + 15, Ui.GREY);
                for (int i = 0; i < chat.size(); i++) {
                    text(g, mc, mc.font.plainSubstrByWidth(chat.get(i), w - 10), x + 5, y + 15 + i * 11, Ui.WHITE);
                }
            }
            case WAYPOINTS -> {
                // the three nearest saved places
                var points = new ArrayList<>(Waypoints.list(mc));
                points.sort(java.util.Comparator.comparingInt(p -> p.distance(mc)));
                Ui.round(g, x, y, w, 38, back(m));
                if (points.isEmpty()) text(g, mc, "No waypoints yet", x + 5, y + 3, Ui.GREY);
                for (int i = 0; i < Math.min(3, points.size()); i++) {
                    String line = arrow(mc, points.get(i)) + " " + points.get(i).name() + "  " + points.get(i).distance(mc) + "m";
                    text(g, mc, mc.font.plainSubstrByWidth(line, w - 10), x + 5, y + 3 + i * 11, Settings.colorAt(points.get(i).color()));
                }
            }
            case EFFECTS -> {
                List<String> lines = new ArrayList<>();
                for (MobEffectInstance effect : mc.player.getActiveEffects()) {
                    if (Mod.FULLBRIGHT.on && effect.isInfiniteDuration()
                            && effect.getEffect().equals(MobEffects.NIGHT_VISION)) continue;
                    String time = effect.isInfiniteDuration() ? "**"
                            : String.format("%d:%02d", effect.getDuration() / 1200, effect.getDuration() / 20 % 60);
                    String level = effect.getAmplifier() > 0 ? " " + (effect.getAmplifier() + 1) : "";
                    lines.add(effect.getEffect().value().getDisplayName().getString() + level + "  " + time);
                }
                if (lines.isEmpty() && editing) lines.add("Potion Effects");
                for (int i = 0; i < Math.min(4, lines.size()); i++) {
                    Ui.round(g, x, y + i * 13, w, 12, back(m));
                    text(g, mc, lines.get(i), x + 5, y + i * 13 + 2, Ui.WHITE);
                }
            }
            default -> {
                Ui.round(g, x, y, w, 12, back(m));
                text(g, mc, m.label, x + 5, y + 2, m.accent());
                text(g, mc, value(m, mc), x + 5 + mc.font.width(m.label + "  "), y + 2, Ui.WHITE);
            }
        }
    }

    private static void key(Mod m, GuiGraphicsExtractor g, Minecraft mc, KeyMapping key, String label, int x, int y, int w) {
        boolean down = key.isDown();
        Ui.round(g, x, y, w, 20, down ? m.accent() : back(m));
        Ui.centered(g, mc.font, label, x + w / 2, y + 6, down ? 0xFF000000 : Ui.WHITE);
    }

    private static int count(Minecraft mc, Item item) {
        int total = 0;
        for (int i = 0; i < mc.player.getInventory().getContainerSize(); i++) {
            ItemStack stack = mc.player.getInventory().getItem(i);
            if (stack.is(item)) total += stack.getCount();
        }
        return total;
    }

    private static String netherXZ(Minecraft mc) {
        boolean nether = mc.level.dimension() == Level.NETHER;
        int x = mc.player.getBlockX();
        int z = mc.player.getBlockZ();
        return nether ? "OW " + x * 8 + " " + z * 8 : "N " + Math.floorDiv(x, 8) + " " + Math.floorDiv(z, 8);
    }

    private static String freeSlots(Minecraft mc) {
        int free = 0;
        for (int i = 0; i < 36; i++) {
            if (mc.player.getInventory().getItem(i).isEmpty()) free++;
        }
        return String.valueOf(free);
    }

    private static String durability(ItemStack stack) {
        return stack.isDamageableItem() ? String.valueOf(stack.getMaxDamage() - stack.getDamageValue()) : "-";
    }

    private static String entities(Minecraft mc) {
        int total = 0;
        for (var ignored : mc.level.entitiesForRendering()) total++;
        return String.valueOf(total);
    }

    private static String value(Mod m, Minecraft mc) {
        return switch (m) {
            case FPS -> String.valueOf(mc.getFps());
            case PING -> {
                PlayerInfo info = mc.getConnection() == null ? null
                        : mc.getConnection().getPlayerInfo(mc.player.getUUID());
                yield (info == null ? 0 : info.getLatency()) + " ms";
            }
            case CPS -> LEFT.size() + " | " + RIGHT.size();
            case COORDS -> mc.player.getBlockX() + " " + mc.player.getBlockY() + " " + mc.player.getBlockZ();
            case DIRECTION -> mc.player.getDirection().getName().toUpperCase();
            case CLOCK -> LocalTime.now().format(DateTimeFormatter.ofPattern("hh:mm a"));
            case RAM -> (Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()) / 1048576 + " MB";
            case HEALTH -> String.format("%.1f", mc.player.getHealth() + mc.player.getAbsorptionAmount());
            case FOOD -> String.valueOf(mc.player.getFoodData().getFoodLevel());
            case ARROWS -> String.valueOf(count(mc, Items.ARROW));
            case TOTEMS -> String.valueOf(count(mc, Items.TOTEM_OF_UNDYING));
            case SPEED -> String.format("%.1f b/s", speed);
            case BIOME -> mc.level.getBiome(mc.player.blockPosition()).unwrapKey()
                    .map(k -> k.identifier().getPath().replace('_', ' ')).orElse("?");
            case SERVER -> mc.getCurrentServer() == null ? "Singleplayer" : mc.getCurrentServer().ip;
            case SESSION -> {
                long s = (System.currentTimeMillis() - START) / 1000;
                yield String.format("%d:%02d:%02d", s / 3600, s / 60 % 60, s % 60);
            }
            case NETHER -> netherXZ(mc);
            case CHUNK -> (mc.player.getBlockX() >> 4) + " " + (mc.player.getBlockZ() >> 4);
            case ANGLE -> String.format("%.0f / %.0f", net.minecraft.util.Mth.wrapDegrees(mc.player.getYRot()), mc.player.getXRot());
            case LIGHT -> String.valueOf(mc.level.getMaxLocalRawBrightness(mc.player.blockPosition()));
            case BLOCK -> mc.hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK
                    ? mc.level.getBlockState(hit.getBlockPos()).getBlock().getName().getString() : "-";
            case TARGET -> mc.crosshairPickEntity == null ? "-" : mc.crosshairPickEntity.getName().getString();
            case DISTANCE -> mc.crosshairPickEntity == null ? "-"
                    : String.format("%.1f", mc.player.distanceTo(mc.crosshairPickEntity));
            case TARGET_HP -> mc.crosshairPickEntity instanceof LivingEntity living
                    ? String.format("%.1f", living.getHealth()) : "-";
            case XP -> String.valueOf(mc.player.experienceLevel);
            case DEFENSE -> String.valueOf(mc.player.getArmorValue());
            case AIR -> String.valueOf(Math.max(0, mc.player.getAirSupply() / 20)) + " s";
            case SATURATION -> String.format("%.1f", mc.player.getFoodData().getSaturationLevel());
            case GAPPLES -> String.valueOf(count(mc, Items.GOLDEN_APPLE));
            case PEARLS -> String.valueOf(count(mc, Items.ENDER_PEARL));
            case ROCKETS -> String.valueOf(count(mc, Items.FIREWORK_ROCKET));
            case HELD -> mc.player.getMainHandItem().isEmpty() ? "-"
                    : String.valueOf(count(mc, mc.player.getMainHandItem().getItem()));
            case SLOTS -> freeSlots(mc);
            case ONLINE -> mc.getConnection() == null ? "-" : String.valueOf(mc.getConnection().getOnlinePlayers().size());
            case DATE -> java.time.LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy"));
            case FALL -> String.format("%.1f", (double) mc.player.fallDistance);
            case YT_LIKES -> YouTube.likes;
            case YT_VIEWERS -> YouTube.viewers;
            case YT_SUBS -> YouTube.subscribers;
            case YT_GOAL -> YouTube.likes + " / " + Settings.likeGoal;
            case YT_UPTIME -> YouTube.startedAt == 0 ? "-" : Tools.clock(System.currentTimeMillis() - YouTube.startedAt);
            case CRYSTALS -> String.valueOf(count(mc, Items.END_CRYSTAL));
            case OBSIDIAN -> String.valueOf(count(mc, Items.OBSIDIAN));
            case COBWEBS -> String.valueOf(count(mc, Items.COBWEB));
            case XP_BOTTLES -> String.valueOf(count(mc, Items.EXPERIENCE_BOTTLE));
            case STEAK -> String.valueOf(count(mc, Items.COOKED_BEEF));
            case SNOWBALLS -> String.valueOf(count(mc, Items.SNOWBALL));
            case TORCHES -> String.valueOf(count(mc, Items.TORCH));
            case WATER -> String.valueOf(count(mc, Items.WATER_BUCKET));
            case HELD_NAME -> mc.player.getMainHandItem().isEmpty() ? "-" : mc.player.getMainHandItem().getHoverName().getString();
            case HELD_DUR -> durability(mc.player.getMainHandItem());
            case OFFHAND -> mc.player.getOffhandItem().isEmpty() ? "-" : mc.player.getOffhandItem().getHoverName().getString();
            case ELYTRA -> durability(mc.player.getItemBySlot(EquipmentSlot.CHEST));
            case ENTITIES -> entities(mc);
            case DIMENSION -> mc.level.dimension().identifier().getPath().replace('_', ' ');
            case SEA -> String.valueOf(mc.player.getBlockY() - 63);
            case MAX_CPS -> String.valueOf(bestCps);
            case TOP_SPEED -> String.format("%.1f b/s", topSpeed);
            case SLOT -> String.valueOf(mc.player.getInventory().getSelectedSlot() + 1);
            case JAVA -> String.valueOf(Runtime.version().feature());
            case RESOLUTION -> mc.getWindow().getScreenWidth() + "x" + mc.getWindow().getScreenHeight();
            case COMBO -> String.valueOf(Combat.combo);
            case STOPWATCH -> Tools.stopwatch();
            case TIMER -> Tools.timer();
            case DEATHS -> String.valueOf(Tools.deaths);
            case BLOCKS_MINED -> String.valueOf(Settings.blocksMined);
            case STONE_MINED -> String.valueOf(Settings.stoneMined);
            case WOOD_MINED -> String.valueOf(Settings.woodMined);
            default -> "";
        };
    }
}
