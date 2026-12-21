package com.msti.module;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ElytraItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Общая логика полёта на элитрах для ElytraAuto и Point:
 * надеть элитры, положить фейерверки в хотбар, взлететь, набрать высоту и лететь к цели.
 */
public class ElytraFlight {
    public enum Status { BUSY, FLYING, ARRIVED, NO_ELYTRA, NO_ROCKETS, FAILED }

    public static final int[] ALTS = {120, 160, 200, 250};

    private int stage;
    private int cooldown;
    private int stuck;
    private boolean pressing;
    private boolean flew;

    /** Высота полёта с учётом потолка (в Незере потолок на 127). */
    public static int altitude(Level level, int setting) {
        int alt = ALTS[Math.floorMod(setting, ALTS.length)];
        if (level.dimensionType().hasCeiling()) return Math.min(alt, 90);
        return Math.min(alt, level.getMaxBuildHeight() - 10);
    }

    public void reset(Minecraft mc) {
        stage = 0;
        cooldown = 0;
        stuck = 0;
        flew = false;
        press(mc, false);
    }

    private void press(Minecraft mc, boolean down) {
        if (down) {
            mc.options.keyJump.setDown(true);
            pressing = true;
        } else if (pressing) {
            mc.options.keyJump.setDown(false);
            pressing = false;
        }
    }

    private static boolean usable(ItemStack s) {
        return s.is(Items.ELYTRA) && ElytraItem.isFlyEnabled(s);
    }

    private static float approach(float cur, float target, float step) {
        return cur + Mth.clamp(target - cur, -step, step);
    }

    public Status tick(Minecraft mc, LocalPlayer p, int alt, Vec3 target) {
        if (mc.gameMode == null) return Status.BUSY;
        if (cooldown > 0) cooldown--;

        double dist = 0;
        if (target != null) {
            dist = Math.hypot(target.x - p.getX(), target.z - p.getZ());
            if (dist < 12 || (flew && p.onGround() && dist < 60)) {
                press(mc, false);
                return Status.ARRIVED;
            }
        }

        if (!usable(p.getItemBySlot(EquipmentSlot.CHEST))) {
            press(mc, false);
            return wear(mc, p) ? Status.BUSY : Status.NO_ELYTRA;
        }

        if (!p.isFallFlying()) {
            if (!hasRocket(p)) return Status.NO_ROCKETS;
            rocketHotbar(mc, p); // подготовить фейерверки заранее
            return takeoff(mc, p);
        }

        press(mc, false);
        stage = 0;
        stuck = 0;
        flew = true;

        double speed = Math.hypot(p.getDeltaMovement().x, p.getDeltaMovement().z);
        boolean far = target == null || dist > 90;
        float wantPitch;
        if (far) wantPitch = p.getY() < alt - 3 ? -45f : 6f;
        else wantPitch = (p.getY() - target.y > 12) ? 28f : -12f;
        p.setXRot(approach(p.getXRot(), wantPitch, 4f));

        if (target != null) {
            float wantYaw = (float) Math.toDegrees(Math.atan2(-(target.x - p.getX()), target.z - p.getZ()));
            p.setYRot(p.getYRot() + Mth.clamp(Mth.wrapDegrees(wantYaw - p.getYRot()), -6f, 6f));
        }

        boolean boost = far && (p.getY() < alt - 3 || (target != null && speed < 0.8));
        if (boost && cooldown == 0) {
            if (!useRocket(mc, p)) return Status.NO_ROCKETS;
            cooldown = 25;
        }
        return Status.FLYING;
    }

    /** Прыжок, второй прыжок в воздухе: ванильный запуск полёта на элитрах. */
    private Status takeoff(Minecraft mc, LocalPlayer p) {
        if (++stuck > 240) {
            press(mc, false);
            return Status.FAILED;
        }
        if (p.onGround() && stage >= 2) stage = 0;
        switch (stage) {
            case 0 -> {
                if (p.onGround()) {
                    press(mc, true);
                    stage = 1;
                } else {
                    stage = 2;
                }
            }
            case 1 -> {
                press(mc, false);
                stage = 2;
            }
            case 2 -> {
                if (!p.onGround() && p.getDeltaMovement().y < -0.02) {
                    press(mc, true);
                    stage = 3;
                }
            }
            default -> {
                press(mc, false);
                stage = 2;
            }
        }
        return Status.BUSY;
    }

    private boolean wear(Minecraft mc, LocalPlayer p) {
        var inv = p.getInventory();
        int idx = -1;
        for (int i = 0; i < 36; i++) {
            if (usable(inv.getItem(i))) { idx = i; break; }
        }
        if (idx < 0) return false;
        int menu = idx < 9 ? idx + 36 : idx; // хотбар в меню идёт последним
        int id = p.inventoryMenu.containerId;
        mc.gameMode.handleInventoryMouseClick(id, menu, 0, ClickType.PICKUP, p);
        mc.gameMode.handleInventoryMouseClick(id, 6, 0, ClickType.PICKUP, p); // слот нагрудника
        mc.gameMode.handleInventoryMouseClick(id, menu, 0, ClickType.PICKUP, p);
        return true;
    }

    private static boolean hasRocket(LocalPlayer p) {
        for (int i = 0; i < 36; i++) {
            if (p.getInventory().getItem(i).is(Items.FIREWORK_ROCKET)) return true;
        }
        return false;
    }

    /** Номер слота хотбара с фейерверками; при необходимости переносит их из инвентаря. */
    private int rocketHotbar(Minecraft mc, LocalPlayer p) {
        var inv = p.getInventory();
        for (int i = 0; i < 9; i++) {
            if (inv.getItem(i).is(Items.FIREWORK_ROCKET)) return i;
        }
        int from = -1;
        for (int i = 9; i < 36; i++) {
            if (inv.getItem(i).is(Items.FIREWORK_ROCKET)) { from = i; break; }
        }
        if (from < 0) return -1;
        int to = -1;
        for (int i = 0; i < 9; i++) {
            if (inv.getItem(i).isEmpty()) { to = i; break; }
        }
        if (to < 0) to = inv.selected == 8 ? 7 : 8;
        mc.gameMode.handleInventoryMouseClick(p.inventoryMenu.containerId, from, to, ClickType.SWAP, p);
        return to;
    }

    private boolean useRocket(Minecraft mc, LocalPlayer p) {
        int slot = rocketHotbar(mc, p);
        if (slot < 0) return false;
        int old = p.getInventory().selected;
        p.getInventory().selected = slot;
        mc.gameMode.useItem(p, InteractionHand.MAIN_HAND);
        p.getInventory().selected = old;
        return true;
    }
}
