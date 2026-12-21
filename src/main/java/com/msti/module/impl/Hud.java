package com.msti.module.impl;

import com.msti.Msti;
import com.msti.gui.Anim;
import com.msti.gui.Draw;
import com.msti.gui.HudLayout;
import com.msti.module.Category;
import com.msti.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;

public class Hud extends Module {
    private int frames;
    private int fps;
    private long last = System.nanoTime();
    private float appear;

    public Hud() {
        super("HUD", Category.VISUAL);
    }

    @Override
    protected void onEnable() {
        appear = 0f;
    }

    @Override
    public void onRender(GuiGraphics g) {
        long now = System.nanoTime();
        frames++;
        if (now - last >= 1_000_000_000L) {
            fps = frames;
            frames = 0;
            last = now;
        }

        Minecraft mc = mc();
        LocalPlayer p = mc.player;
        if (p == null) {
            return;
        }
        appear = Anim.approach(appear, 1f, 0.1f);
        float k = Anim.ease(appear);
        Font f = mc.font;
        String l1 = Msti.NAME;
        String l2 = fps + " FPS";
        String l3 = p.getBlockX() + " " + p.getBlockY() + " " + p.getBlockZ();
        int w = Math.max(f.width(l1), Math.max(f.width(l2), f.width(l3))) + 14;
        int h = 3 * 11 + 8;
        int bx = HudLayout.x("hud", 6);
        int by = HudLayout.y("hud", 6);
        int x = bx - (int) ((1f - k) * (w + bx + 10));

        Draw.rounded(g, x, by, w, h, 6, Anim.alpha(0xA0141830, k));
        float t = (now / 1_000_000_000f) * 0.8f;
        float m = 0.5f + 0.5f * (float) Math.sin(t);
        int nr = (int) (0x8C + (0xC8 - 0x8C) * m);
        int ng = (int) (0x9B + (0x90 - 0x9B) * m);
        int name = 0xFF000000 | (nr << 16) | (ng << 8) | 0xFF;
        g.drawString(f, l1, x + 7, by + 5, Anim.alpha(name, k));
        g.drawString(f, l2, x + 7, by + 16, Anim.alpha(0xFFFFFFFF, k));
        g.drawString(f, l3, x + 7, by + 27, Anim.alpha(0xFFFFFFFF, k));
        HudLayout.box(g, "hud", bx, by, w, h);
    }
}
