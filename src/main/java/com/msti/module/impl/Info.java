package com.msti.module.impl;

import com.msti.gui.Draw;
import com.msti.gui.HudLayout;
import com.msti.module.Category;
import com.msti.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Информационная панель.
 * Слева: твои хп, эффекты и инвентарь. У прицела: хп, броня и предмет игрока, на которого навёлся.
 * ПКМ по кнопке в меню: что показывать. Пока открыт чат, панели можно перетаскивать мышью, ПКМ по панели возвращает её на место.
 */
public class Info extends Module {
    private static final int PANEL = 0xA0141830;

    private static final String[] MODES = {"Full", "No effects", "Hotbar", "HP only"};
    private int mode = 0;

    public Info() { super("Info", Category.VISUAL); }

    @Override
    public void rightClick() { mode = (mode + 1) % MODES.length; }

    @Override
    public void middleClick() { mode = (mode + MODES.length - 1) % MODES.length; }

    @Override
    public int getMode() { return mode; }

    @Override
    public void setMode(int m) { mode = Math.floorMod(m, MODES.length); }

    @Override
    public String label() { return name + " " + MODES[mode]; }

    private static int hpColor(float frac) {
        if (frac > 0.6f) return 0xFF55D86A;
        if (frac > 0.3f) return 0xFFE8C040;
        return 0xFFE05050;
    }

    private static void bar(GuiGraphics g, int x, int y, int w, float frac, int color) {
        Draw.rounded(g, x, y, w, 6, 3, 0x80000000);
        int fw = (int) (w * Mth.clamp(frac, 0f, 1f));
        if (fw >= 6) Draw.rounded(g, x, y, fw, 6, 3, color);
        else if (fw > 0) g.fill(x, y + 1, x + fw, y + 5, color);
    }

    private static String hpText(float hp, float max, float abs) {
        String s = String.format(Locale.ROOT, "%.1f / %.0f", hp, max);
        if (abs > 0f) s += String.format(Locale.ROOT, " +%.0f", abs);
        return s;
    }

    private void slot(GuiGraphics g, Minecraft mc, ItemStack st, int x, int y, boolean selected) {
        g.fill(x, y, x + 16, y + 16, 0x30FFFFFF);
        if (selected) {
            g.fill(x - 1, y - 1, x + 17, y, 0xFFFFFFFF);
            g.fill(x - 1, y + 16, x + 17, y + 17, 0xFFFFFFFF);
            g.fill(x - 1, y, x, y + 16, 0xFFFFFFFF);
            g.fill(x + 16, y, x + 17, y + 16, 0xFFFFFFFF);
        }
        if (!st.isEmpty()) {
            g.renderItem(st, x, y);
            g.renderItemDecorations(mc.font, st, x, y);
        }
    }

    @Override
    public void onRender(GuiGraphics g) {
        Minecraft mc = mc();
        LocalPlayer p = mc.player;
        if (p == null) return;
        drawSelf(g, mc, p);
        drawTarget(g, mc, p);
    }

    private void drawSelf(GuiGraphics g, Minecraft mc, LocalPlayer p) {
        Font f = mc.font;
        boolean showFx = mode == 0;
        boolean showMain = mode <= 1;
        boolean showHotbar = mode <= 2;
        int w = 9 * 18 + 8;

        List<String> fx = new ArrayList<>();
        if (showFx) {
            for (MobEffectInstance e : p.getActiveEffects()) {
                int d = e.getDuration();
                String time = d < 0 ? "inf" : String.format(Locale.ROOT, "%d:%02d", d / 1200, (d / 20) % 60);
                fx.add(e.getEffect().getDisplayName().getString() + " " + (e.getAmplifier() + 1) + "  " + time);
                if (fx.size() >= 6) break;
            }
        }

        int h = 4 + 11 + 9 + fx.size() * 10 + 2;
        if (showMain || showHotbar) h += 4;
        if (showMain) h += 3 * 18;
        if (showHotbar) h += 18;

        int x = HudLayout.x("info", 6);
        int y = HudLayout.y("info", 52);

        Draw.rounded(g, x, y, w, h, 6, PANEL);

        float hp = p.getHealth();
        float max = p.getMaxHealth();
        int cy = y + 4;
        g.drawString(f, "HP " + hpText(hp, max, p.getAbsorptionAmount()), x + 6, cy, 0xFFFFFFFF);
        cy += 11;
        bar(g, x + 6, cy, w - 12, hp / max, hpColor(hp / max));
        cy += 9;

        for (String line : fx) {
            g.drawString(f, line, x + 6, cy, 0xFFB8C0E0);
            cy += 10;
        }
        if (showMain || showHotbar) cy += 4;

        int sel = p.getInventory().selected;
        if (showMain) {
            for (int r = 0; r < 3; r++) {
                for (int c = 0; c < 9; c++) {
                    slot(g, mc, p.getInventory().getItem(9 + r * 9 + c), x + 4 + c * 18, cy + r * 18, false);
                }
            }
            cy += 3 * 18;
        }
        if (showHotbar) {
            for (int c = 0; c < 9; c++) {
                slot(g, mc, p.getInventory().getItem(c), x + 4 + c * 18, cy, c == sel);
            }
        }
        HudLayout.box(g, "info", x, y, w, h);
    }

    private void drawTarget(GuiGraphics g, Minecraft mc, LocalPlayer p) {
        HitResult hr = mc.hitResult;
        Player t = null;
        if (hr instanceof EntityHitResult ehr && ehr.getEntity() instanceof Player other && other != p) t = other;
        if (t == null && HudLayout.editing()) t = p; // пока открыт чат, показываем образец, чтобы панель можно было двигать
        if (t == null) return;

        Font f = mc.font;
        int w = 5 * 18 + 14;
        int x = HudLayout.x("target", g.guiWidth() / 2 + 16);
        int y = HudLayout.y("target", g.guiHeight() / 2 - 30);
        Draw.rounded(g, x, y, w, 62, 6, PANEL);

        g.drawString(f, t.getName().getString(), x + 6, y + 5, 0xFFFFFFFF);
        float hp = t.getHealth();
        float max = t.getMaxHealth();
        bar(g, x + 6, y + 17, w - 12, hp / max, hpColor(hp / max));
        g.drawString(f, "HP " + hpText(hp, max, t.getAbsorptionAmount()), x + 6, y + 27, 0xFFB8C0E0);

        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND};
        for (int i = 0; i < slots.length; i++) {
            slot(g, mc, t.getItemBySlot(slots[i]), x + 6 + i * 18, y + 40, false);
        }
        HudLayout.box(g, "target", x, y, w, 62);
    }
}
