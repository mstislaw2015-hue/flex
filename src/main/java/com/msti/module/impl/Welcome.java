package com.msti.module.impl;

import com.msti.Msti;
import com.msti.module.Category;
import com.msti.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public class Welcome extends Module {
    private static final int TOTAL = 110;
    private int left;

    public Welcome() {
        super("Welcome", Category.VISUAL);
    }

    public void start() {
        left = TOTAL;
    }

    @Override
    public void onTick() {
        if (left > 0) {
            left--;
        }
    }

    @Override
    public void onRender(GuiGraphics g) {
        if (left <= 0) {
            return;
        }
        float in = Math.min(1f, (TOTAL - left) / 10f);
        float out = Math.min(1f, left / 20f);
        int a = (int) (in * out * 255f);
        if (a < 8) {
            return;
        }

        Minecraft mc = mc();
        int w = g.guiWidth();
        int h = g.guiHeight();

        g.pose().pushPose();
        g.pose().translate(w / 2f, h / 4f, 0f);
        g.pose().scale(3f, 3f, 1f);
        g.drawCenteredString(mc.font, "Welcome to " + Msti.NAME, 0, 0, (a << 24) | 0xFFFFFF);
        g.pose().popPose();

        int lineW = (int) (80f * in);
        g.fill(w / 2 - lineW, h / 4 + 28, w / 2 + lineW, h / 4 + 29, (a << 24) | 0x8C9BFF);
        g.drawCenteredString(mc.font, "Press Right Shift to open the menu",
                w / 2, h / 4 + 34, (a << 24) | 0xA0AAFF);
    }
}
