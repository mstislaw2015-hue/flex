package com.msti.module.impl;

import com.msti.gui.Draw;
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
 * Правая кнопка в меню: Hotbar или Full (весь инвентарь).
 */
public class Info extends Module {
    private static final int PANEL = 0xA0141830;
    private boolean full = false;

    public Info() { super("Info", Category.VISUAL); }

    @Override
    public void rightClick() { full = !full; }

    @Override
    public void middleClick() { full = !full; }

    @Override
    public String label() { return name + (full ? " Full" : " Hotbar"); }

    @Override
    public void onRender(GuiGraphics g) {
        Minecraft mc = mc();
        LocalPlayer p = mc.player;
        if (p == null) return;
        drawSelf(g, mc, p);
        drawTarget(g, mc, p);
    }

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

    private void drawSelf(GuiGraphics g, Minecraft mc, LocalPlayer p) {
        Font f = mc.font;
        int x = 6;
        int y = 52;
        int w = 9 * 18 + 8;

        List<String> fx = new ArrayList<>();
        for (MobEffectInstance e : p.getActiveEffects()) {
            int d = e.getDuration();
            String time = d < 0 ? "inf" : String.format(Locale.ROOT, "%d:%02d", d / 1200, (d / 20) % 60);
            fx.add(e.getEffect().getDisplayName().getString() + " " + (e.getAmplifier() + 1) + "  " + time);
            if (fx.size() >= 6) break;
        }

        int rows = full ? 4 : 1;
        int h = 4 + 11 + 9 + fx.size() * 10 + 4 + rows * 18 + 2;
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
        cy += 4;

        int sel = p.getInventory().selected;
        if (full) {
            for (int r = 0; r < 3; r++) {
                for (int c = 0; c < 9; c++) {
                    slot(g, mc, p.getInventory().getItem(9 + r * 9 + c), x + 4 + c * 18, cy + r * 18, false);
                }
            }
            cy += 3 * 18;
        }
        for (int c = 0; c < 9; c++) {
            slot(g, mc, p.getInventory().getItem(c), x + 4 + c * 18, cy, c == sel);
        }
    }

    private void drawTarget(GuiGraphics g, Minecraft mc, LocalPlayer p) {
        HitResult hr = mc.hitResult;
        if (!(hr instanceof EntityHitResult ehr)) return;
        if (!(ehr.getEntity() instanceof Player t) || t == p) return;

        Font f = mc.font;
        int w = 5 * 18 + 14;
        int x = g.guiWidth() / 2 + 16;
        int y = g.guiHeight() / 2 - 30;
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
    }
}
