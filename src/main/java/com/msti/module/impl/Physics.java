package com.msti.module.impl;

import com.msti.module.Category;
import com.msti.module.Module;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;

/** Выброшенные предметы лежат на земле плоско. Только на клиенте. */
public class Physics extends Module {
    public Physics() { super("Physics", Category.VISUAL); }

    @Override
    public void onTick() {
        if (mc().level == null) return;
        for (Entity en : mc().level.entitiesForRendering()) {
            if (en instanceof ItemEntity it && it.onGround()) {
                it.setXRot(90f);
                it.xRotO = 90f;
            }
        }
    }
}
