package com.msti.module.impl;

import com.msti.module.Category;
import com.msti.module.Module;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Wider or narrower picture, like a stretched resolution. Changes the field of view. */
public class Stretch extends Module {
    private static final String[] NAMES = {"Wide", "Wider", "Ultra", "Narrow"};
    private static final double[] FACTOR = {1.20, 1.45, 1.75, 0.80};
    private int mode = 0;

    public Stretch() { super("Stretch", Category.VISUAL); }

    @Override
    public void rightClick() { mode = (mode + 1) % FACTOR.length; }

    @Override
    public String label() { return name + " " + NAMES[mode]; }

    @Override
    protected void onEnable() { MinecraftForge.EVENT_BUS.register(this); }

    @Override
    protected void onDisable() { MinecraftForge.EVENT_BUS.unregister(this); }

    @SubscribeEvent
    public void onFov(ViewportEvent.ComputeFov e) {
        double fov = e.getFOV() * FACTOR[mode];
        e.setFOV(Math.min(fov, 150.0));
    }
}
