package com.msti.module.impl;

import com.mojang.math.Axis;
import com.msti.module.Category;
import com.msti.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;

/** Arrows around the crosshair that point at other players, with name and distance. */
public class Arrows extends Module {
    private static final int R = 60;

    public Arrows() { super("Arrows", Category.VISUAL); }

    @Override
    public void onRender(GuiGraphics g) {
        Minecraft mc = mc();
        if (mc.player == null || mc.level == null || mc.screen != null) return;
        int cx = g.guiWidth() / 2;
        int cy = g.guiHeight() / 2;
        float viewYaw = mc.player.getViewYRot(1.0f);
        for (Player p : mc.level.players()) {
            if (p == mc.player) continue;
            double dx = p.getX() - mc.player.getX();
            double dz = p.getZ() - mc.player.getZ();
            double dist = Math.sqrt(dx * dx + dz * dz);
            if (dist > 150) continue;
            float target = (float) Math.toDegrees(Math.atan2(-dx, dz));
            float rel = Mth.wrapDegrees(target - viewYaw);
            drawArrow(g, mc, cx, cy, rel, p.getName().getString() + " " + (int) dist + "m");
        }
    }

    private void drawArrow(GuiGraphics g, Minecraft mc, int cx, int cy, float rel, String text) {
        g.pose().pushPose();
        g.pose().translate(cx, cy, 0);
        g.pose().mulPose(Axis.ZP.rotationDegrees(rel));
        g.pose().translate(0, -R, 0);
        for (int i = 0; i < 6; i++) {
            g.fill(-i, -6 + i, i + 1, -5 + i, 0xCCFFFFFF);
        }
        g.fill(-1, 0, 2, 5, 0xCCFFFFFF);
        g.pose().popPose();
        double rad = Math.toRadians(rel);
        int tx = cx + (int) (Math.sin(rad) * (R + 18));
        int ty = cy - (int) (Math.cos(rad) * (R + 18));
        g.drawCenteredString(mc.font, text, tx, ty - 4, 0xFFFFFF);
    }
}
