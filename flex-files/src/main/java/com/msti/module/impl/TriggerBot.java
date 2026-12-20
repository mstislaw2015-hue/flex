package com.msti.module.impl;

import com.msti.module.Category;
import com.msti.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;

/** Hits whatever is under the crosshair once the weapon has recharged. Right click: delay, middle click: targets. */
public class TriggerBot extends Module {
    private static final int[] DELAYS = {0, 2, 4, 6, 8};
    private static final String[] MODES = {"All", "Players", "Mobs"};
    private int delayIndex = 0;
    private int modeIndex = 0;
    private int sinceHit = 0;

    public TriggerBot() { super("TriggerBot", Category.COMBAT); }

    @Override
    public void rightClick() { delayIndex = (delayIndex + 1) % DELAYS.length; }

    @Override
    public void middleClick() { modeIndex = (modeIndex + 1) % MODES.length; }

    @Override
    public void scroll(int dir) { if (dir > 0) rightClick(); else middleClick(); }

    @Override
    public String label() { return name + " " + DELAYS[delayIndex] + "t " + MODES[modeIndex]; }

    @Override
    public void onTick() {
        sinceHit++;
        Minecraft mc = mc();
        if (mc.player == null || mc.gameMode == null || mc.screen != null) return;
        if (!(mc.hitResult instanceof EntityHitResult hit)) return;
        Entity target = hit.getEntity();
        if (!(target instanceof LivingEntity living) || target instanceof ArmorStand) return;
        if (!living.isAlive() || living == mc.player) return;
        boolean isPlayer = target instanceof Player;
        if (modeIndex == 1 && !isPlayer) return;
        if (modeIndex == 2 && isPlayer) return;
        if (mc.player.getAttackStrengthScale(0.0F) < 0.95F) return;
        if (sinceHit < DELAYS[delayIndex]) return;
        mc.gameMode.attack(mc.player, target);
        mc.player.swing(InteractionHand.MAIN_HAND);
        sinceHit = 0;
    }
}
