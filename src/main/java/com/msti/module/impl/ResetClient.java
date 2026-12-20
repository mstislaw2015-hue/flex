package com.msti.module.impl;

import com.msti.Msti;
import com.msti.module.Category;
import com.msti.module.Module;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;

/**
 * Hides the client. Every function is switched off, the menu and the HUD disappear and the Right Shift
 * key does nothing. A message in the chat tells you which key brings everything back (a random letter).
 * Press that key and the functions that were on come back, and the client is visible again.
 */
public class ResetClient extends Module {
    // GLFW key codes are the ASCII codes of the capital letters.
    private static final String LETTERS = "UIOJKLNMYHGBVCXZ";
    private static boolean hidden = false;
    private static int restoreKey = -1;
    private static final List<Module> WAS_ON = new ArrayList<>();

    public ResetClient() { super("ResetClient", Category.MISC); }

    public static boolean isHidden() { return hidden; }

    public static int restoreKey() { return restoreKey; }

    @Override
    public void click() { hide(); }

    /** Hide everything. */
    public void hide() {
        if (hidden) return;
        WAS_ON.clear();
        for (Module m : Msti.MODULES.all) {
            if (m != this && m.isEnabled()) {
                WAS_ON.add(m);
                m.setEnabled(false);
            }
        }
        char letter = LETTERS.charAt((int) (Math.random() * LETTERS.length()));
        restoreKey = letter;
        hidden = true;
        if (mc().player != null) {
            mc().player.sendSystemMessage(Component.literal("[" + Msti.NAME + "] hidden. Press " + letter + " to bring it back."));
        }
    }

    /** Bring everything back. */
    public static void show() {
        if (!hidden) return;
        hidden = false;
        restoreKey = -1;
        for (Module m : WAS_ON) m.setEnabled(true);
        WAS_ON.clear();
        var pl = net.minecraft.client.Minecraft.getInstance().player;
        if (pl != null) pl.sendSystemMessage(Component.literal("[" + Msti.NAME + "] is back."));
    }
}
