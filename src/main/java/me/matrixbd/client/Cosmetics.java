package me.matrixbd.client;

import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;

/** Particle cosmetics. Only you can see them, in third person. */
final class Cosmetics {
    static final String[] NAMES = {"None", "Angel Halo", "Flame Trail", "Heart Aura", "Soul Wings",
            "Enchant Aura", "Snow Fall", "Music Notes", "Cherry Petals", "Portal Aura", "Electric", "Double Helix", "Galaxy Ring", "Cloud Walk", "Lava Sparks", "Emerald Luck",
            "Warrior Crit", "Witch Magic", "Totem Power", "Sculk Souls", "Firework Trail"};
    private static int age;

    static void tick(Minecraft mc) {
        if (Settings.cosmetic == 0 || mc.options.getCameraType().isFirstPerson() || ++age % 3 != 0) return;
        double x = mc.player.getX(), y = mc.player.getY(), z = mc.player.getZ();
        double turn = age * 0.2 * Settings.cosmeticSpeed;
        double back = Math.toRadians(mc.player.getYRot());
        switch (Settings.cosmetic) {
            case 1 -> {
                for (int i = 0; i < 4; i++) {
                    double a = turn + i * Math.PI / 2;
                    add(mc, ParticleTypes.END_ROD, x + Math.cos(a) * 0.35, y + 2.2, z + Math.sin(a) * 0.35);
                }
            }
            case 2 -> add(mc, ParticleTypes.FLAME, x, y + 0.1, z);
            case 3 -> {
                if (age % 15 == 0) add(mc, ParticleTypes.HEART, x + Math.cos(turn) * 0.7, y + 1.4, z + Math.sin(turn) * 0.7);
            }
            case 4 -> {
                for (int i = 1; i <= 4; i++) {
                    for (int side = -1; side <= 1; side += 2) {
                        add(mc, ParticleTypes.SOUL_FIRE_FLAME,
                                x + Math.sin(back) * 0.35 + Math.cos(back) * side * i * 0.22,
                                y + 1.1 + Math.sin(i * 0.8) * 0.4,
                                z - Math.cos(back) * 0.35 + Math.sin(back) * side * i * 0.22);
                    }
                }
            }
            case 5 -> add(mc, ParticleTypes.ENCHANT, x + Math.cos(turn), y + 1.8, z + Math.sin(turn));
            case 6 -> add(mc, ParticleTypes.SNOWFLAKE, x + Math.cos(turn) * 0.6, y + 2.4, z + Math.sin(turn) * 0.6);
            case 8 -> add(mc, ParticleTypes.CHERRY_LEAVES, x + Math.cos(turn) * 0.7, y + 2.3, z + Math.sin(turn) * 0.7);
            case 9 -> add(mc, ParticleTypes.PORTAL, x, y + 0.8, z);
            case 10 -> add(mc, ParticleTypes.ELECTRIC_SPARK, x + Math.cos(turn) * 0.5, y + 1.0, z + Math.sin(turn) * 0.5);
            case 11 -> {
                // two strands that climb around the player
                for (int i = 0; i < 2; i++) {
                    double a = turn * 2 + i * Math.PI;
                    add(mc, i == 0 ? ParticleTypes.FLAME : ParticleTypes.SOUL_FIRE_FLAME,
                            x + Math.cos(a) * 0.7, y + (age % 60) / 28.0, z + Math.sin(a) * 0.7);
                }
            }
            case 12 -> {
                // a tilted ring
                for (int i = 0; i < 3; i++) {
                    double a = turn + i * Math.PI * 2 / 3;
                    add(mc, ParticleTypes.END_ROD, x + Math.cos(a), y + 1 + Math.sin(a) * 0.45, z + Math.sin(a));
                }
            }
            case 13 -> add(mc, ParticleTypes.CLOUD, x, y + 0.05, z);
            case 14 -> add(mc, ParticleTypes.LAVA, x, y + 0.3, z);
            case 15 -> add(mc, ParticleTypes.HAPPY_VILLAGER, x + Math.cos(turn) * 0.7, y + 1.2, z + Math.sin(turn) * 0.7);
            case 16 -> add(mc, ParticleTypes.CRIT, x + Math.cos(turn * 3) * 0.6, y + 1.5, z + Math.sin(turn * 3) * 0.6);
            case 17 -> add(mc, ParticleTypes.WITCH, x + Math.cos(turn) * 0.5, y + 2.1, z + Math.sin(turn) * 0.5);
            case 18 -> add(mc, ParticleTypes.TOTEM_OF_UNDYING, x, y + 1, z);
            case 19 -> add(mc, ParticleTypes.SCULK_SOUL, x + Math.cos(turn) * 0.8, y + 0.4, z + Math.sin(turn) * 0.8);
            case 20 -> add(mc, ParticleTypes.FIREWORK, x - Math.sin(back) * -0.5, y + 0.8, z + Math.cos(back) * -0.5);
            default -> add(mc, ParticleTypes.NOTE, x + Math.cos(turn) * 0.6, y + 2.0, z + Math.sin(turn) * 0.6);
        }
    }

    private static void add(Minecraft mc, ParticleOptions type, double x, double y, double z) {
        // size moves the particles closer to or further from the player
        double size = Settings.cosmeticSize / 100.0;
        double px = mc.player.getX(), pz = mc.player.getZ();
        mc.particleEngine.createParticle(type, px + (x - px) * size, y, pz + (z - pz) * size, 0, 0, 0);
    }
}
