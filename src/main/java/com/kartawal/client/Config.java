// Java 21, Config.java, Fabric 1.21.11 (yarn), client
package com.kartawal.client;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class Config {
    public static boolean blur = true;
    // Menu position in scaled GUI pixels (NaN = centered) and scale (0 = automatic).
    public static float menuX = Float.NaN;
    public static float menuY = Float.NaN;
    public static float menuScale = 0f;

    private static float number(Properties p, String key, float fallback) {
        try {
            float v = Float.parseFloat(p.getProperty(key, ""));
            return Float.isFinite(v) ? v : fallback;
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("kartawal.properties");
    }

    public static void load() {
        if (!Files.exists(path())) return;
        Properties p = new Properties();
        try (Reader in = Files.newBufferedReader(path(), StandardCharsets.UTF_8)) {
            p.load(in);
        } catch (IOException | IllegalArgumentException e) {
            KartawalClient.LOG.warn("Config read failed", e);
            return;
        }
        for (Module m : Module.values()) {
            String v = p.getProperty(m.name());
            if (v != null) m.enabled = Boolean.parseBoolean(v);
        }
        blur = Boolean.parseBoolean(p.getProperty("blur", "true"));
        menuX = number(p, "menu.x", Float.NaN);
        menuY = number(p, "menu.y", Float.NaN);
        menuScale = number(p, "menu.scale", 0f);
        for (HudPart part : HudPart.values()) {
            part.fx = number(p, "hud." + part.name() + ".x", Float.NaN);
            part.fy = number(p, "hud." + part.name() + ".y", Float.NaN);
            part.scale = Math.max(0.5f, Math.min(4f, number(p, "hud." + part.name() + ".scale", 1f)));
        }
    }

    public static void save() {
        Properties p = new Properties();
        for (Module m : Module.values()) p.setProperty(m.name(), Boolean.toString(m.enabled));
        p.setProperty("blur", Boolean.toString(blur));
        p.setProperty("menu.x", Float.toString(menuX));
        p.setProperty("menu.y", Float.toString(menuY));
        p.setProperty("menu.scale", Float.toString(menuScale));
        for (HudPart part : HudPart.values()) {
            p.setProperty("hud." + part.name() + ".x", Float.toString(part.fx));
            p.setProperty("hud." + part.name() + ".y", Float.toString(part.fy));
            p.setProperty("hud." + part.name() + ".scale", Float.toString(part.scale));
        }
        try (Writer out = Files.newBufferedWriter(path(), StandardCharsets.UTF_8)) {
            p.store(out, "KartawaL Client");
        } catch (IOException e) {
            KartawalClient.LOG.warn("Config write failed", e);
        }
    }
}
