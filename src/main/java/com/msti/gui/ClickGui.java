package com.msti.gui;

import com.mojang.blaze3d.platform.InputConstants;
import com.msti.Msti;
import com.msti.module.Category;
import com.msti.module.Module;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.Locale;

public class ClickGui extends Screen {
    private static final int PW = 124;
    private static final int ROW = 22;
    private static final int HEAD = 26;
    private static final int GAP = 12;
    private static final int PAD = 6;

    private static boolean dark = true;
    private String search = "";
    private Module hovered;
    private float open;
    private final Map<Module, Float> glow = new HashMap<>();
    private final Map<Module, Float> hoverAnim = new HashMap<>();

    public ClickGui() { super(Component.literal(Msti.NAME)); }

    private List<Category> cats() {
        List<Category> out = new ArrayList<>();
        for (Category c : Category.values()) if (!Msti.MODULES.in(c).isEmpty()) out.add(c);
        return out;
    }

    private List<Module> visible(Category c) {
        String q = search.toLowerCase(Locale.ROOT);
        List<Module> out = new ArrayList<>();
        for (Module m : Msti.MODULES.in(c)) {
            if (q.isEmpty() || m.name.toLowerCase(Locale.ROOT).contains(q)) out.add(m);
        }
        return out;
    }

    private int colX(int i, int n) {
        int total = n * PW + (n - 1) * GAP;
        return (width - total) / 2 + i * (PW + GAP);
    }

    private int top() { return Math.max(20, height / 2 - 90); }

    private String text(Module m) {
        if (m.bind < 0) return m.label();
        return m.label() + " [" + InputConstants.getKey(m.bind, 0).getDisplayName().getString() + "]";
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        hovered = null;
        open = Anim.approach(open, 1f, 0.10f);
        g.fill(0, 0, width, height, Anim.alpha(0x80000000, Anim.ease(open)));

        int panelBg = dark ? 0xC8141830 : 0xD8EEF0F8;
        int textCol = dark ? 0xFFFFFFFF : 0xFF1A1D2E;
        int idle = dark ? 0x20FFFFFF : 0x18000000;
        int hoverCol = dark ? 0x40FFFFFF : 0x30000000;
        int onCol = dark ? 0xB06670D8 : 0xB07F8CF0;

        List<Category> cats = cats();
        int n = cats.size();
        int top = top();
        int tallest = 0;

        for (int i = 0; i < n; i++) {
            float local = Anim.ease(Math.min(1f, Math.max(0f, open * 1.6f - i * 0.18f)));
            int slideY = (int) ((1f - local) * 26f);
            Category c = cats.get(i);
            List<Module> mods = visible(c);
            int x = colX(i, n);
            int y0 = top + slideY;
            int h = HEAD + mods.size() * ROW + PAD * 2;
            tallest = Math.max(tallest, h);

            Draw.rounded(g, x, y0, PW, h, 8, Anim.alpha(panelBg, local));
            g.drawCenteredString(font, c.title, x + PW / 2, y0 + 9, Anim.alpha(textCol, local));

            int y = y0 + HEAD + PAD;
            for (Module m : mods) {
                int rx = x + PAD;
                int rw = PW - PAD * 2;
                boolean hover = mx >= rx && mx < rx + rw && my >= y && my < y + ROW - 2;
                if (hover) hovered = m;
                float gl = Anim.approach(glow.getOrDefault(m, m.isEnabled() ? 1f : 0f), m.isEnabled() ? 1f : 0f, 0.18f);
                float hv = Anim.approach(hoverAnim.getOrDefault(m, 0f), hover ? 1f : 0f, 0.25f);
                glow.put(m, gl);
                hoverAnim.put(m, hv);
                int bg = gl > 0.02f ? Anim.alpha(onCol, gl) : idle;
                if (hv > 0.02f && gl < 0.5f) bg = Anim.alpha(hoverCol, 0.4f + 0.6f * hv);
                Draw.rounded(g, rx, y, rw, ROW - 2, 5, Anim.alpha(bg, local));
                int shift = (int) (hv * 3f);
                g.drawString(font, text(m), rx + 7 + shift, y + 6, Anim.alpha(gl > 0.5f ? 0xFFFFFFFF : textCol, local));
                y += ROW;
            }
        }

        int sw = 160;
        int sx = (width - sw) / 2;
        int sy = top + tallest + 12;
        Draw.rounded(g, sx, sy, sw, 18, 6, panelBg);
        if (search.isEmpty()) {
            g.drawString(font, "\u041f\u043e\u0438\u0441\u043a", sx + 8, sy + 5, 0xFF8890A8);
        } else {
            String cursor = (System.currentTimeMillis() / 500 % 2 == 0) ? "_" : "";
            g.drawString(font, search + cursor, sx + 8, sy + 5, textCol);
        }

        String hint = "LMB on/off  |  RMB / wheel: next mode  |  MMB: previous  |  Ctrl+key: bind";
        g.drawCenteredString(font, hint, width / 2, sy + 26, dark ? 0xFFB8C0E0 : 0xFF2A2F4A);

        Draw.rounded(g, width - 70, 10, 60, 18, 6, panelBg);
        g.drawCenteredString(font, dark ? "Dark" : "Light", width - 40, 15, textCol);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (mx >= width - 70 && mx < width - 10 && my >= 10 && my < 28) {
            dark = !dark;
            return true;
        }
        List<Category> cats = cats();
        int n = cats.size();
        int top = top();
        for (int i = 0; i < n; i++) {
            int x = colX(i, n);
            int y = top + HEAD + PAD;
            for (Module m : visible(cats.get(i))) {
                if (mx >= x + PAD && mx < x + PW - PAD && my >= y && my < y + ROW - 2) {
                    if (button == 0) m.click();
                    else if (button == 1) m.rightClick();
                    else if (button == 2) m.middleClick();
                    return true;
                }
                y += ROW;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double delta) {
        if (hovered != null && delta != 0) {
            hovered.scroll(delta < 0 ? 1 : -1);
            return true;
        }
        return super.mouseScrolled(mx, my, delta);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == GLFW.GLFW_KEY_RIGHT_SHIFT || key == GLFW.GLFW_KEY_ESCAPE) { onClose(); return true; }
        if (key == GLFW.GLFW_KEY_BACKSPACE && !search.isEmpty()) {
            search = search.substring(0, search.length() - 1);
            return true;
        }
        if (hovered != null && (mods & GLFW.GLFW_MOD_CONTROL) != 0) {
            hovered.bind = key == GLFW.GLFW_KEY_DELETE ? -1 : key;
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public boolean charTyped(char chr, int mods) {
        if (chr >= 32 && search.length() < 20) search += chr;
        return true;
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
