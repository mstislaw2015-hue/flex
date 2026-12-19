package com.msti.module.impl;

import com.msti.module.Category;
import com.msti.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

/** Sprints automatically while you hold W, same as holding the sprint key. */
public class AutoSprint extends Module {
    public AutoSprint() {
        super("AutoSprint", Category.MOVEMENT);
    }

    @Override
    public void onTick() {
        Minecraft mc = mc();
        LocalPlayer p = mc.player;
        if (p == null || mc.screen != null) {
            return;
        }
        boolean canSprint = p.getFoodData().getFoodLevel() > 6 || p.getAbilities().mayfly;
        if (mc.options.keyUp.isDown()
                && canSprint
                && !p.isSprinting()
                && !p.isShiftKeyDown()
                && !p.isUsingItem()
                && !p.horizontalCollision) {
            p.setSprinting(true);
        }
    }
}
