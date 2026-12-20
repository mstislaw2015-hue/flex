package com.msti.module.impl;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.msti.module.Category;
import com.msti.module.Module;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class Wave extends Module {
    public Wave() { super("Wave", Category.VISUAL); }

    @Override
    protected void onEnable() { MinecraftForge.EVENT_BUS.register(this); }

    @Override
    protected void onDisable() { MinecraftForge.EVENT_BUS.unregister(this); }

    @SubscribeEvent
    public void onHand(RenderHandEvent e) {
        if (e.getHand() != InteractionHand.MAIN_HAND) return;
        PoseStack ps = e.getPoseStack();
        float p = e.getSwingProgress();
        float s = Mth.sin(p * (float) Math.PI);

        ps.translate(0.05, 0.02, 0.0);
        ps.mulPose(Axis.ZP.rotationDegrees(-28f));
        ps.mulPose(Axis.YP.rotationDegrees(-12f));

        if (p > 0) {
            ps.translate(-s * 0.18, s * 0.08, -s * 0.12);
            ps.mulPose(Axis.ZP.rotationDegrees(s * 55f));
            ps.mulPose(Axis.XP.rotationDegrees(-s * 20f));
        }
    }
}
