package me.matrixbd.client;

/** Copy a setup as text and paste it on another PC. API keys are never included. */
final class Share {
    static String export() {
        StringBuilder out = new StringBuilder("MBD1;" + Settings.color + ":" + Settings.hudOpacity + ":" + Settings.textShadow);
        for (Mod m : Mod.values()) {
            out.append(';').append(m.name()).append(':').append(m.on).append(':').append(m.x).append(':').append(m.y)
                    .append(':').append(m.scale).append(':').append(m.color).append(':').append(m.background)
                    .append(':').append(m.opacity);
        }
        return out.toString();
    }

    private static int clamp(String text, int min, int max) {
        return Math.max(min, Math.min(max, Integer.parseInt(text)));
    }

    static boolean apply(String text) {
        String[] parts = text.trim().split(";");
        if (parts.length < 2 || !parts[0].equals("MBD1")) return false;
        try {
            String[] s = parts[1].split(":");
            Settings.color = clamp(s[0], 0, Settings.COLOR_NAMES.length - 1);
            Settings.hudOpacity = clamp(s[1], 0, 100);
            Settings.textShadow = Boolean.parseBoolean(s[2]);
            for (int i = 2; i < parts.length; i++) {
                String[] v = parts[i].split(":");
                for (Mod m : Mod.values()) {
                    // unknown mods from other versions are simply skipped
                    if (v.length != 8 || !m.name().equals(v[0]) || m.category.equals("YouTube")) continue;
                    m.on = Boolean.parseBoolean(v[1]);
                    if (m.hud) {
                        m.x = clamp(v[2], 0, 10000);
                        m.y = clamp(v[3], 0, 10000);
                    }
                    m.scale = Math.max(0.5f, Math.min(2f, Float.parseFloat(v[4])));
                    m.color = clamp(v[5], -1, Settings.COLOR_NAMES.length - 1);
                    m.background = Boolean.parseBoolean(v[6]);
                    m.opacity = clamp(v[7], -1, 100);
                }
            }
        } catch (RuntimeException e) {
            return false;
        }
        Mod.save();
        return true;
    }
}
