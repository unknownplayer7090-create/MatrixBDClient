package me.matrixbd.client;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;

/** Hold the key to look around without turning your character. */
public final class Freelook {
    public static boolean active;
    public static float yaw, pitch;
    private static CameraType previous;

    static void update(Minecraft mc, boolean wanted) {
        if (wanted && !active) {
            previous = mc.options.getCameraType();
            yaw = mc.player.getYRot();
            pitch = mc.player.getXRot();
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            active = true;
        } else if (!wanted && active) {
            mc.options.setCameraType(previous);
            active = false;
        }
    }

    public static void turn(double x, double y) {
        yaw += (float) x * 0.15f;
        pitch = Math.max(-90f, Math.min(90f, pitch + (float) y * 0.15f));
    }
}
