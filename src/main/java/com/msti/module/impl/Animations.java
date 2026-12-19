package com.msti.module.impl;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.msti.module.Category;
import com.msti.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * Weapon swing animations. Switch the mode in the menu:
 * right click or mouse wheel = next, middle click = previous.
 * To add your own: add a name to MODES and a new "case" in onHand (cases go in the same order as MODES).
 */
public class Animations extends Module {
    private static final String[] MODES = {
        "Chop", "Spin", "Slash", "Stab", "Smash", "Whip", "Orbit", "Backhand", "Arc",
        "Block", "Punch", "Float", "Slow", "Spiral", "Low"
    };
    private int mode = 0;

    public Animations() { super("Animations", Category.VISUAL); }

    @Override
    public void rightClick() { mode = (mode + 1) % MODES.length; }

    @Override
    public void middleClick() { mode = (mode + MODES.length - 1) % MODES.length; }

    @Override
    public String label() { return name + " " + MODES[mode]; }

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
        float pi = (float) Math.PI;

        // idle sway for "Float" works even when you are not swinging
        if (mode == 11) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null) {
                float t = (mc.player.tickCount + e.getPartialTick()) * 0.12f;
                ps.translate(0.0, Mth.sin(t) * 0.025, 0.0);
                ps.mulPose(Axis.ZP.rotationDegrees(Mth.sin(t * 0.8f) * 3f));
            }
        }

        // "Low": the item always hangs low and turned to the left, even without a swing
        if (mode == 14) {
            ps.translate(-0.35, -0.3, 0.0);
            ps.mulPose(Axis.ZP.rotationDegrees(40f));
            ps.mulPose(Axis.YP.rotationDegrees(-20f));
        }

        if (p <= 0) return;

        switch (mode) {
            case 0 -> { // Chop
                ps.mulPose(Axis.XP.rotationDegrees(-s * 60f));
                ps.translate(0.0, -s * 0.2, 0.0);
            }
            case 1 -> ps.mulPose(Axis.ZP.rotationDegrees(p * 360f)); // Spin
            case 2 -> { // Slash: diagonal across the screen
                ps.translate(-s * 0.35, s * 0.1, -s * 0.1);
                ps.mulPose(Axis.YP.rotationDegrees(s * 55f));
                ps.mulPose(Axis.ZP.rotationDegrees(-s * 70f));
            }
            case 3 -> { // Stab: thrust forward
                ps.translate(0.0, 0.0, -s * 0.7);
                ps.mulPose(Axis.XP.rotationDegrees(-s * 15f));
            }
            case 4 -> { // Smash: overhead
                float up = Mth.sin(Math.min(p, 0.4f) / 0.4f * pi / 2f);
                float down = p > 0.4f ? Mth.sin((p - 0.4f) / 0.6f * pi / 2f) : 0f;
                ps.translate(0.0, up * 0.25 - down * 0.35, -down * 0.2);
                ps.mulPose(Axis.XP.rotationDegrees(up * 40f - down * 110f));
            }
            case 5 -> { // Whip: quick wobble
                ps.mulPose(Axis.ZP.rotationDegrees(Mth.sin(p * pi * 3f) * 35f));
                ps.translate(0.0, -s * 0.15, 0.0);
            }
            case 6 -> { // Orbit: circle around the screen centre
                float a = p * pi * 2f;
                ps.translate(Mth.sin(a) * 0.25, (1f - Mth.cos(a)) * 0.15, 0.0);
                ps.mulPose(Axis.ZP.rotationDegrees(Mth.sin(a) * 30f));
            }
            case 7 -> { // Backhand: right to left
                ps.translate(s * 0.3, s * 0.05, -s * 0.1);
                ps.mulPose(Axis.YP.rotationDegrees(-s * 55f));
                ps.mulPose(Axis.ZP.rotationDegrees(s * 60f));
            }
            case 8 -> { // Arc: wide arc up and over
                ps.translate(0.0, s * 0.2, -s * 0.25);
                ps.mulPose(Axis.XP.rotationDegrees(-s * 85f));
                ps.mulPose(Axis.ZP.rotationDegrees(s * 20f));
            }
            case 9 -> { // Block: sword raised across the body, like blocking in 1.8
                ps.translate(-0.12 * s, 0.05 * s, 0.0);
                ps.mulPose(Axis.YP.rotationDegrees(s * 25f));
                ps.mulPose(Axis.XP.rotationDegrees(-s * 40f - Mth.sin(p * pi * 2f) * 15f));
                ps.mulPose(Axis.ZP.rotationDegrees(-s * 20f));
            }
            case 10 -> { // Punch: short fast jab
                float j = Mth.sin(Math.min(p, 0.5f) / 0.5f * pi);
                ps.translate(0.0, -j * 0.08, -j * 0.55);
                ps.mulPose(Axis.XP.rotationDegrees(-j * 25f));
            }
            case 11 -> { // Float: calm lift and drop
                ps.translate(0.0, s * 0.12, -s * 0.15);
                ps.mulPose(Axis.XP.rotationDegrees(-s * 35f));
            }
            case 12 -> { // Slow: big smooth swing
                float k = s * s * (3f - 2f * s);
                ps.translate(-k * 0.2, k * 0.1, -k * 0.2);
                ps.mulPose(Axis.XP.rotationDegrees(-k * 75f));
                ps.mulPose(Axis.YP.rotationDegrees(k * 25f));
            }
            case 13 -> { // Spiral: spin while thrusting
                ps.translate(0.0, 0.0, -s * 0.4);
                ps.mulPose(Axis.ZP.rotationDegrees(p * 540f));
                ps.mulPose(Axis.XP.rotationDegrees(-s * 20f));
            }
            default -> { // Low: swing out of the low pose
                ps.translate(s * 0.1, s * 0.15, -s * 0.3);
                ps.mulPose(Axis.XP.rotationDegrees(-s * 55f));
            }
        }
    }
}
