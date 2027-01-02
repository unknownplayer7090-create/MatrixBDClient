package me.matrixbd.client;

import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;

/** Particle cosmetics. Only you can see them, in third person. */
final class Cosmetics {
    static final String[] NAMES = {"None", "Angel Halo", "Flame Trail", "Heart Aura", "Soul Wings",
            "Enchant Aura", "Snow Fall", "Music Notes", "Cherry Petals", "Portal Aura", "Electric"};
    private static int age;

    static void tick(Minecraft mc) {
        if (Settings.cosmetic == 0 || mc.options.getCameraType().isFirstPerson() || ++age % 3 != 0) return;
        double x = mc.player.getX(), y = mc.player.getY(), z = mc.player.getZ();
        double turn = age * 0.2;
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
            default -> add(mc, ParticleTypes.NOTE, x + Math.cos(turn) * 0.6, y + 2.0, z + Math.sin(turn) * 0.6);
        }
    }

    private static void add(Minecraft mc, ParticleOptions type, double x, double y, double z) {
        mc.particleEngine.createParticle(type, x, y, z, 0, 0, 0);
    }
}
