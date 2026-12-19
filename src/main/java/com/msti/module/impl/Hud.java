package com.msti.module.impl;

import com.msti.Msti;
import com.msti.gui.Draw;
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

    public Hud() {
        super("HUD", Category.VISUAL);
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
        Font f = mc.font;
        String l1 = Msti.NAME;
        String l2 = fps + " FPS";
        String l3 = p.getBlockX() + " " + p.getBlockY() + " " + p.getBlockZ();
        int w = Math.max(f.width(l1), Math.max(f.width(l2), f.width(l3))) + 14;
        int h = 3 * 11 + 8;

        Draw.rounded(g, 6, 6, w, h, 6, 0xA0141830);
        g.drawString(f, l1, 13, 11, 0xFF8C9BFF);
        g.drawString(f, l2, 13, 22, 0xFFFFFFFF);
        g.drawString(f, l3, 13, 33, 0xFFFFFFFF);
    }
}
