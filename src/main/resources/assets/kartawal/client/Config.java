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
    }

    public static void save() {
        Properties p = new Properties();
        for (Module m : Module.values()) p.setProperty(m.name(), Boolean.toString(m.enabled));
        p.setProperty("blur", Boolean.toString(blur));
        try (Writer out = Files.newBufferedWriter(path(), StandardCharsets.UTF_8)) {
            p.store(out, "KartawaL Client");
        } catch (IOException e) {
            KartawalClient.LOG.warn("Config write failed", e);
        }
    }
}
