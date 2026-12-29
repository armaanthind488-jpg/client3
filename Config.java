package de.craftclient;

import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.nio.file.*;
import java.util.Properties;

public final class Config {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("craftclient.properties");

    public static void load() {
        if (!Files.exists(FILE)) return;
        Properties p = new Properties();
        try (var in = Files.newInputStream(FILE)) {
            p.load(in);
            for (Module m : Module.values())
                m.enabled = Boolean.parseBoolean(p.getProperty(m.name(), "true"));
        } catch (IOException e) { e.printStackTrace(); }
    }

    public static void save() {
        Properties p = new Properties();
        for (Module m : Module.values()) p.setProperty(m.name(), String.valueOf(m.enabled));
        try (var out = Files.newOutputStream(FILE)) { p.store(out, "Craft Client"); }
        catch (IOException e) { e.printStackTrace(); }
    }
}
