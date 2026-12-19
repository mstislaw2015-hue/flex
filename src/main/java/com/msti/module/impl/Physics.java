package com.msti.module.impl;

import com.mojang.math.Axis;
import com.msti.module.Category;
import com.msti.module.Module;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraftforge.client.event.RenderLivingEvent;

import java.util.Collections;

/** Dropped items lie flat on the ground instead of spinning in the air. Client only. */
public class Physics extends Module {
    public Physics() { super("Physics", Category.VISUAL); }

    @Override
    public void onTick() {
        if (mc().level == null) return;
        for (net.minecraft.world.entity.Entity en : mc().level.entitiesForRendering()) {
            if (en instanceof ItemEntity it && it.onGround()) {
                it.setXRot(90f);
                it.xRotO = 90f;
            }
        }
    }
}
