package com.msti;

import com.msti.module.Module;
import net.minecraft.client.Minecraft;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Запоминает включённые модули, режимы и бинды между запусками. */
public final class Settings {
    private Settings() {}

    private static Path file() {
        return Minecraft.getInstance().gameDirectory.toPath().resolve("flex.properties");
    }

    public static void load() {
        Path f = file();
        if (!Files.exists(f)) return;
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(f)) {
            p.load(in);
        } catch (IOException e) {
            return;
        }
        for (Module m : Msti.MODULES.all) {
            String on = p.getProperty(m.name + ".on");
            if (on != null) m.setEnabled(Boolean.parseBoolean(on));
            String bind = p.getProperty(m.name + ".bind");
            if (bind != null) {
                try { m.bind = Integer.parseInt(bind); } catch (NumberFormatException ignored) {}
            }
            String mode = p.getProperty(m.name + ".mode");
            if (mode != null) {
                try { m.setMode(Integer.parseInt(mode)); } catch (NumberFormatException ignored) {}
            }
        }
    }

    public static void save() {
        Properties p = new Properties();
        for (Module m : Msti.MODULES.all) {
            p.setProperty(m.name + ".on", Boolean.toString(m.isEnabled()));
            p.setProperty(m.name + ".bind", Integer.toString(m.bind));
            p.setProperty(m.name + ".mode", Integer.toString(m.getMode()));
        }
        try (OutputStream out = Files.newOutputStream(file())) {
            p.store(out, "Flex settings");
        } catch (IOException ignored) {
        }
    }
}
