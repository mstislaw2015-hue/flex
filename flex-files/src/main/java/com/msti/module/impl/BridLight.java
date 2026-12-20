package com.msti.module.impl;

import com.msti.module.Category;
import com.msti.module.Module;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

/** Lights up dark places like a night vision potion. Visible only to you. */
public class BridLight extends Module {
    public BridLight() { super("BridLight", Category.VISUAL); }

    @Override
    public void onTick() {
        var p = mc().player;
        if (p == null) return;
        p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 400, 0, false, false, false));
    }

    @Override
    protected void onDisable() {
        var p = mc().player;
        if (p != null) p.removeEffect(MobEffects.NIGHT_VISION);
    }
}
