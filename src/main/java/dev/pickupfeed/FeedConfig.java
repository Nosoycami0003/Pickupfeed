package dev.pickupfeed;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

final class FeedConfig {
    static float scale = 0.75f;
    static boolean right = true;
    static boolean bottom = true;
    static int maxLines = 5;
    static float seconds = 4.0f;
    static int margin = 4;

    private static Path file;
    private static long lastMod = -1;

    static void init() {
        file = FabricLoader.getInstance().getConfigDir().resolve("pickupfeed.properties");
        if (!Files.exists(file)) {
            try {
                Files.writeString(file, """
                        # Pickup Feed
                        # scale: tamano del texto (0.3 a 4). 1.0 = normal
                        scale=0.75
                        # corner: bottom_right, bottom_left, top_right, top_left
                        corner=bottom_right
                        # max_lines: lineas visibles a la vez (1 a 12)
                        max_lines=5
                        # seconds: segundos que dura cada aviso (1 a 30)
                        seconds=4
                        # margin: separacion del borde en pixeles (0 a 64)
                        margin=4
                        """);
            } catch (IOException ignored) {
            }
        }
        load();
    }

    static void reloadIfChanged() {
        if (file == null) return;
        try {
            long m = Files.getLastModifiedTime(file).toMillis();
            if (m != lastMod) load();
        } catch (IOException ignored) {
        }
    }

    private static void load() {
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(file)) {
            p.load(r);
            lastMod = Files.getLastModifiedTime(file).toMillis();
        } catch (IOException e) {
            return;
        }
        scale = clamp(parseFloat(p.getProperty("scale"), scale), 0.3f, 4f);
        maxLines = (int) clamp(parseFloat(p.getProperty("max_lines"), maxLines), 1, 12);
        seconds = clamp(parseFloat(p.getProperty("seconds"), seconds), 1f, 30f);
        margin = (int) clamp(parseFloat(p.getProperty("margin"), margin), 0, 64);
        String c = p.getProperty("corner", "bottom_right").trim().toLowerCase();
        right = c.endsWith("right");
        bottom = c.startsWith("bottom");
    }

    private static float parseFloat(String s, float def) {
        if (s == null) return def;
        try {
            return Float.parseFloat(s.trim());
        } catch (NumberFormatException e) {
            return def;
        }
    }

    private static float clamp(float v, float lo, float hi) {
        return Math.max(lo, Math.min(hi, v));
    }
}
