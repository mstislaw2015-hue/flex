package com.msti.module.impl;

import com.msti.module.Category;
import com.msti.module.Module;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.world.level.material.FogType;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class CustomWorld extends Module {
    private static final String[] COLOR_NAMES = {"Red", "Purple", "Blue", "Green", "Pink", "Black"};
    private static final float[][] COLORS = {
        {0.8f, 0.1f, 0.1f}, {0.5f, 0.1f, 0.8f}, {0.1f, 0.3f, 0.9f},
        {0.1f, 0.8f, 0.3f}, {1.0f, 0.4f, 0.7f}, {0.0f, 0.0f, 0.0f}
    };
    private static final String[] FOG_NAMES = {"Thick", "Medium", "Thin"};
    private static final float[] FOG_FAR = {24f, 64f, 128f};
    private int color = 2;
    private int fog = 1;

    public CustomWorld() { super("World", Category.VISUAL); }

    @Override
    public void rightClick() { color = (color + 1) % COLORS.length; }

    @Override
    public void middleClick() { fog = (fog + 1) % FOG_FAR.length; }

    @Override
    public String label() { return name + " " + COLOR_NAMES[color] + " " + FOG_NAMES[fog]; }

    @Override
    protected void onEnable() { MinecraftForge.EVENT_BUS.register(this); }

    @Override
    protected void onDisable() { MinecraftForge.EVENT_BUS.unregister(this); }

    @SubscribeEvent
    public void onFogColor(ViewportEvent.ComputeFogColor e) {
        if (e.getCamera().getFluidInCamera() != FogType.NONE) return;
        e.setRed(COLORS[color][0]);
        e.setGreen(COLORS[color][1]);
        e.setBlue(COLORS[color][2]);
    }

    @SubscribeEvent
    public void onFogDistance(ViewportEvent.RenderFog e) {
        if (e.getCamera().getFluidInCamera() != FogType.NONE) return;
        if (e.getMode() != FogRenderer.FogMode.FOG_TERRAIN) return;
        float far = FOG_FAR[fog];
        e.setNearPlaneDistance(far * 0.1f);
        e.setFarPlaneDistance(far);
        e.setCanceled(true);
    }
}
