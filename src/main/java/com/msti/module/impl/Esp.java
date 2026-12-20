package com.msti.module.impl;

import com.msti.module.Category;
import com.msti.module.Module;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public class Esp extends Module {
    public Esp() { super("ESP", Category.VISUAL); }

    @Override
    public void onRender(GuiGraphics g) {
        var mc = mc();
        if (mc.player == null || mc.level == null || mc.gameRenderer == null) return;
        Matrix4f viewProj = new Matrix4f(mc.gameRenderer.getMainCamera().getLookVector().length() > 0
                ? mc.gameRenderer.getProjectionMatrix(90) : mc.gameRenderer.getProjectionMatrix(90));
        double camX = mc.gameRenderer.getMainCamera().getPosition().x;
        double camY = mc.gameRenderer.getMainCamera().getPosition().y;
        double camZ = mc.gameRenderer.getMainCamera().getPosition().z;
        for (Player p : mc.level.players()) {
            if (p == mc.player || !p.isAlive()) continue;
            double dx = p.getX() - mc.player.getX();
            double dz = p.getZ() - mc.player.getZ();
            double dist = Math.sqrt(dx * dx + dz * dz);
            int color = dist < 15 ? 0xFFFF5050 : dist < 40 ? 0xFFFFC050 : 0xFF50FF80;
            drawBox(g, mc, p, camX, camY, camZ, color);
        }
    }

    private void drawBox(GuiGraphics g, net.minecraft.client.Minecraft mc, Player p, double camX, double camY, double camZ, int color) {
        Vec3 feet = new Vec3(p.getX(), p.getY(), p.getZ());
        Vec3 head = new Vec3(p.getX(), p.getY() + p.getBbHeight(), p.getZ());
        var feetScreen = toScreen(mc, feet, camX, camY, camZ);
        var headScreen = toScreen(mc, head, camX, camY, camZ);
        if (feetScreen == null || headScreen == null) return;
        int x = (int) feetScreen.x;
        int yBot = (int) feetScreen.y;
        int yTop = (int) headScreen.y;
        int half = Math.max(4, Math.abs(yBot - yTop) / 4);
        g.fill(x - half, yTop, x - half + 1, yBot, color);
        g.fill(x + half - 1, yTop, x + half, yBot, color);
        g.fill(x - half, yTop, x + half, yTop + 1, color);
        g.fill(x - half, yBot - 1, x + half, yBot, color);
        g.drawCenteredString(mc.font, p.getName().getString(), x, yTop - 10, color);
    }

    private org.joml.Vector2d toScreen(net.minecraft.client.Minecraft mc, Vec3 world, double camX, double camY, double camZ) {
        var window = mc.getWindow();
        var camera = mc.gameRenderer.getMainCamera();
        float yaw = (float) Math.toRadians(camera.getYRot());
        float pitch = (float) Math.toRadians(camera.getXRot());
        double dx = world.x - camX, dy = world.y - camY, dz = world.z - camZ;
        double x1 = dx * Math.cos(yaw) + dz * Math.sin(yaw);
        double z1 = -dx * Math.sin(yaw) + dz * Math.cos(yaw);
        double y1 = dy * Math.cos(pitch) - z1 * Math.sin(pitch);
        double z2 = dy * Math.sin(pitch) + z1 * Math.cos(pitch);
        if (z2 >= -0.1) return null;
        double fovScale = window.getGuiScaledHeight() / 2.0;
        double sx = window.getGuiScaledWidth() / 2.0 - (x1 / -z2) * fovScale;
        double sy = window.getGuiScaledHeight() / 2.0 - (y1 / -z2) * fovScale;
        return new org.joml.Vector2d(sx, sy);
    }
}
