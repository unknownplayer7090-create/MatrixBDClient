package me.matrixbd.client;

import net.minecraft.util.Util;

import java.net.URI;

final class Discord {
    static void open() {
        Util.getPlatform().openUri(URI.create("https://discord.gg/GhjTC4e6mn"));
    }
}
