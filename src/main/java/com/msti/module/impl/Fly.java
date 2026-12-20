package com.msti.module.impl;

import com.msti.module.Category;
import com.msti.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

public class Fly extends Module {
    private static final double[] SPEEDS = {0.3, 0.6, 1.0, 2.0};
    private int idx = 1;

    public Fly() { super("Fly", Category.MOVEMENT); }

    @Override
    public void rightClick() { idx = (idx + 1) % SPEEDS.length; }

    @Override
    public void middleClick() { idx = (idx + SPEEDS.length - 1) % SPEEDS.length; }

    @Override
    public String label() { return name + " " + SPEEDS[idx]; }

    @Override
    public void onTick() {
        Minecraft mc = mc();
        LocalPlayer p = mc.player;
        if (p == null || p.getAbilities().flying) return;
        double speed = SPEEDS[idx];
        double fwd = p.input.forwardImpulse;
        double side = p.input.leftImpulse;
        double yaw = Math.toRadians(p.getYRot());
        double sin = Math.sin(yaw);
        double cos = Math.cos(yaw);
        double x = (side * cos - fwd * sin) * speed;
        double z = (fwd * cos + side * sin) * speed;
        double y = 0;
        if (mc.options.keyJump.isDown()) y = speed;
        if (mc.options.keyShift.isDown()) y = -speed;
        p.setDeltaMovement(x, y, z);
        p.fallDistance = 0;
    }
}
