package com.msti.module.impl;

import com.mojang.blaze3d.platform.InputConstants;
import com.msti.Msti;
import com.msti.module.Category;
import com.msti.module.Module;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public class ResetClient extends Module {
    private static final int[] KEYS = {
        GLFW.GLFW_KEY_U, GLFW.GLFW_KEY_J, GLFW.GLFW_KEY_K, GLFW.GLFW_KEY_Z, GLFW.GLFW_KEY_X,
        GLFW.GLFW_KEY_V, GLFW.GLFW_KEY_B, GLFW.GLFW_KEY_N, GLFW.GLFW_KEY_M, GLFW.GLFW_KEY_H
    };
    private final List<Module> saved = new ArrayList<>();
    private final Random random = new Random();
    private int restoreKey = -1;

    public ResetClient() { super("ResetClient", Category.MISC); }

    public boolean isHidden() { return restoreKey >= 0; }

    public int restoreKey() { return restoreKey; }

    @Override
    public void click() { hide(); }

    @Override
    public void scroll(int dir) {}

    public void hide() {
        if (isHidden()) return;
        saved.clear();
        for (Module m : Msti.MODULES.all) {
            if (m != this && m.isEnabled()) {
                saved.add(m);
                m.setEnabled(false);
            }
        }
        restoreKey = KEYS[random.nextInt(KEYS.length)];
        Minecraft mc = mc();
        mc.setScreen(null);
        say("[Client hidden] Press " + keyName() + " to bring it back");
    }

    public void restore() {
        if (!isHidden()) return;
        restoreKey = -1;
        for (Module m : saved) m.setEnabled(true);
        saved.clear();
        say("[Client restored]");
    }

    private String keyName() {
        return InputConstants.getKey(restoreKey, 0).getDisplayName().getString();
    }

    private void say(String text) {
        var p = mc().player;
        if (p != null) p.displayClientMessage(Component.literal(text), false);
    }
}
