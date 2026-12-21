package com.msti.module.impl;

import com.msti.Msti;
import com.msti.gui.Draw;
import com.msti.gui.HudLayout;
import com.msti.module.Category;
import com.msti.module.ElytraFlight;
import com.msti.module.Module;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Включи модуль и нажми СРЕДНЮЮ кнопку мыши там, куда смотришь: появится метка.
 * Дальше персонаж сам наденет элитры, взлетит и полетит к метке.
 * ПКМ по кнопке в меню убирает метку, колёсико меняет высоту (120 / 160 / 200 / 250).
 */
public class Point extends Module {
    private final ElytraFlight flight = new ElytraFlight();
    private Vec3 mark;
    private int altIdx = 0;

    public Point() { super("Point", Category.MOVEMENT); }

    @Override
    public void rightClick() { mark = null; flight.reset(mc()); }

    @Override
    public void middleClick() { altIdx = (altIdx + 1) % ElytraFlight.ALTS.length; }

    @Override
    public int getMode() { return altIdx; }

    @Override
    public void setMode(int m) { altIdx = Math.floorMod(m, ElytraFlight.ALTS.length); }

    @Override
    public String label() { return name + " Y" + ElytraFlight.ALTS[altIdx]; }

    @Override
    protected void onEnable() { mark = null; flight.reset(mc()); }

    @Override
    protected void onDisable() { mark = null; flight.reset(mc()); }

    /** Ставит метку туда, куда смотрит игрок (до 400 блоков; если там небо, то в сторону взгляда). */
    public void markFromCrosshair() {
        LocalPlayer p = mc().player;
        if (p == null) return;
        HitResult hit = p.pick(400.0D, 1.0F, false);
        Vec3 pos;
        if (hit.getType() == HitResult.Type.MISS) pos = p.getEyePosition().add(p.getLookAngle().scale(400.0D));
        else pos = hit.getLocation();
        mark = pos;
        flight.reset(mc());
        p.sendSystemMessage(Component.literal(String.format(Locale.ROOT, "[%s] Point: %d %d %d",
            Msti.NAME, (int) pos.x, (int) pos.y, (int) pos.z)));
    }

    @Override
    public void onTick() {
        LocalPlayer p = mc().player;
        if (p == null || mark == null) return;
        int alt = ElytraFlight.altitude(p.level(), altIdx);
        ElytraFlight.Status s = flight.tick(mc(), p, alt, mark);
        String msg = switch (s) {
            case ARRIVED -> "arrived";
            case NO_ELYTRA -> "no elytra in the inventory";
            case NO_ROCKETS -> "no fireworks left";
            case FAILED -> "could not take off";
            default -> null;
        };
        if (msg != null) {
            p.sendSystemMessage(Component.literal("[" + Msti.NAME + "] Point: " + msg));
            mark = null;
            flight.reset(mc());
        }
    }

    @Override
    public void onRender(GuiGraphics g) {
        Minecraft mc = mc();
        LocalPlayer p = mc.player;
        if (p == null) return;
        Font f = mc.font;

        String text;
        if (mark == null) {
            text = "Point: middle click to set";
        } else {
            double d = Math.hypot(mark.x - p.getX(), mark.z - p.getZ());
            text = String.format(Locale.ROOT, "Point %dm", (int) d);
        }
        int w = f.width(text) + 12;
        int x = HudLayout.x("point", (g.guiWidth() - w) / 2);
        int y = HudLayout.y("point", 8);
        Draw.rounded(g, x, y, w, 16, 6, 0xA0141830);
        g.drawString(f, text, x + 6, y + 4, 0xFFFFFFFF);
        HudLayout.box(g, "point", x, y, w, 16);

        if (mark == null || mc.screen != null) return;
        double fov = Math.toRadians(mc.options.fov().get());
        double yaw = Math.toRadians(p.getYRot());
        double pitch = Math.toRadians(p.getXRot());
        double sy = Math.sin(yaw), cy = Math.cos(yaw), sp = Math.sin(pitch), cp = Math.cos(pitch);
        Vec3 d = mark.subtract(p.getEyePosition());
        double z = d.x * -sy * cp + d.y * -sp + d.z * cy * cp;
        double rx = d.x * -cy + d.z * -sy;
        double up = d.x * -sy * sp + d.y * cp + d.z * cy * sp;

        int cx = g.guiWidth() / 2;
        int cyy = g.guiHeight() / 2;
        double scale = cyy / Math.tan(fov / 2);
        int px;
        int py;
        if (z > 0.1) {
            px = (int) (cx + rx / z * scale);
            py = (int) (cyy - up / z * scale);
        } else {
            double len = Math.max(1e-6, Math.hypot(rx, up));
            px = (int) (cx + rx / len * 10000);
            py = (int) (cyy - up / len * 10000);
        }
        int m = 24;
        if (z <= 0.1 || px < m || px > g.guiWidth() - m || py < m || py > g.guiHeight() - m) {
            double ang = Math.atan2(py - cyy, px - cx);
            double r = Math.min(cx, cyy) - m;
            px = (int) (cx + Math.cos(ang) * r);
            py = (int) (cyy + Math.sin(ang) * r);
        }
        Draw.rounded(g, px - 5, py - 5, 10, 10, 5, 0xFFB794FF);
        Draw.rounded(g, px - 3, py - 3, 6, 6, 3, 0xFF141830);
    }
}
