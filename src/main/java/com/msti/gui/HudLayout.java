package com.msti.gui;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ChatScreen;

/**
 * Позиции панелей HUD. Пока открыт чат, любую панель можно перетащить мышью.
 * ПКМ по панели возвращает её на место. Позиции хранятся в flex-hud.properties.
 */
public final class HudLayout {
    private HudLayout() {}

    private static final class Box {
        int x, y, w, h;
        long seen;
    }

    private static final Map<String, int[]> POS = new HashMap<>();
    private static final Map<String, Box> BOX = new LinkedHashMap<>();
    private static String dragging;
    private static int offX, offY;
    private static boolean loaded;

    public static boolean editing() {
        return Minecraft.getInstance().screen instanceof ChatScreen;
    }

    public static int x(String id, int def) {
        load();
        int[] p = POS.get(id);
        return p == null ? def : p[0];
    }

    public static int y(String id, int def) {
        load();
        int[] p = POS.get(id);
        return p == null ? def : p[1];
    }

    /** Вызывать после отрисовки панели: запоминает рамку и в режиме чата рисует контур. */
    public static void box(GuiGraphics g, String id, int x, int y, int w, int h) {
        Box b = BOX.computeIfAbsent(id, k -> new Box());
        b.x = x;
        b.y = y;
        b.w = w;
        b.h = h;
        b.seen = System.currentTimeMillis();
        if (editing()) {
            int c = id.equals(dragging) ? 0xFFFFFFFF : 0xAAB794FF;
            g.fill(x - 1, y - 1, x + w + 1, y, c);
            g.fill(x - 1, y + h, x + w + 1, y + h + 1, c);
            g.fill(x - 1, y, x, y + h, c);
            g.fill(x + w, y, x + w + 1, y + h, c);
        }
    }

    public static boolean press(double mx, double my, int button) {
        if (!editing()) return false;
        long now = System.currentTimeMillis();
        String hit = null;
        for (Map.Entry<String, Box> e : BOX.entrySet()) {
            Box b = e.getValue();
            if (now - b.seen > 300) continue;
            if (mx >= b.x && mx < b.x + b.w && my >= b.y && my < b.y + b.h) hit = e.getKey();
        }
        if (hit == null) return false;
        if (button == 1) {
            POS.remove(hit);
            save();
            return true;
        }
        if (button != 0) return false;
        Box b = BOX.get(hit);
        dragging = hit;
        offX = (int) mx - b.x;
        offY = (int) my - b.y;
        return true;
    }

    public static boolean drag(double mx, double my) {
        if (dragging == null) return false;
        Box b = BOX.get(dragging);
        var win = Minecraft.getInstance().getWindow();
        int nx = Math.max(0, Math.min((int) mx - offX, win.getGuiScaledWidth() - b.w));
        int ny = Math.max(0, Math.min((int) my - offY, win.getGuiScaledHeight() - b.h));
        POS.put(dragging, new int[]{nx, ny});
        b.x = nx;
        b.y = ny;
        return true;
    }

    public static boolean release() {
        if (dragging == null) return false;
        dragging = null;
        save();
        return true;
    }

    private static Path file() {
        return Minecraft.getInstance().gameDirectory.toPath().resolve("flex-hud.properties");
    }

    private static void load() {
        if (loaded) return;
        loaded = true;
        Path f = file();
        if (!Files.exists(f)) return;
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(f)) {
            p.load(in);
        } catch (IOException e) {
            return;
        }
        for (String k : p.stringPropertyNames()) {
            if (!k.endsWith(".x")) continue;
            String id = k.substring(0, k.length() - 2);
            try {
                POS.put(id, new int[]{Integer.parseInt(p.getProperty(k)), Integer.parseInt(p.getProperty(id + ".y", "0"))});
            } catch (NumberFormatException ignored) {
            }
        }
    }

    private static void save() {
        Properties p = new Properties();
        for (Map.Entry<String, int[]> e : POS.entrySet()) {
            p.setProperty(e.getKey() + ".x", Integer.toString(e.getValue()[0]));
            p.setProperty(e.getKey() + ".y", Integer.toString(e.getValue()[1]));
        }
        try (OutputStream out = Files.newOutputStream(file())) {
            p.store(out, "Flex HUD positions");
        } catch (IOException ignored) {
        }
    }
}
