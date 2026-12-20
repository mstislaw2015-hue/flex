package com.msti.gui;

import net.minecraft.util.Mth;

public final class Anim {
    private Anim() {}

    public static float ease(float t) {
        t = Mth.clamp(t, 0f, 1f);
        return t * t * (3f - 2f * t);
    }

    public static float approach(float value, float target, float speed) {
        float d = target - value;
        if (Math.abs(d) < 0.001f) return target;
        return value + d * speed;
    }

    public static int alpha(int argb, float a) {
        int base = (argb >>> 24) & 0xFF;
        int out = Mth.clamp((int) (base * a), 0, 255);
        return (out << 24) | (argb & 0xFFFFFF);
    }
}
