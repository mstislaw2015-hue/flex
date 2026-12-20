package com.msti.module.impl;

import com.msti.module.Category;
import com.msti.module.Module;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;

/**
 * Binds keys to items. In the inventory: point at an item and press a key to remember it
 * (Delete forgets the key). In the game: pressing that key swaps the remembered item into the
 * hotbar slot you are holding. Keys 1 to 9 keep their normal job.
 */
public class BindSwap extends Module {
    private static final Map<Integer, Integer> KEY_TO_SLOT = new HashMap<>();

    public BindSwap() { super("BindSwap", Category.PLAYER); }

    @Override
    public String label() { return name + " (" + KEY_TO_SLOT.size() + ")"; }

    /** Returns true when the key was used. Called from the key event. */
    public boolean handleKey(int key, int glfwDelete) {
        Minecraft mc = mc();
        var p = mc.player;
        if (p == null || mc.gameMode == null) return false;
        if (mc.screen instanceof AbstractContainerScreen<?> scr) {
            Slot hover = scr.getSlotUnderMouse();
            if (hover == null) return false;
            if (key == glfwDelete) { KEY_TO_SLOT.clear(); return true; }
            if (key >= 49 && key <= 57) return false;
            KEY_TO_SLOT.put(key, hover.index);
            return true;
        }
        Integer menuSlot = KEY_TO_SLOT.get(key);
        if (menuSlot == null || mc.screen != null) return false;
        mc.gameMode.handleInventoryMouseClick(p.inventoryMenu.containerId, menuSlot, p.getInventory().selected, ClickType.SWAP, p);
        return true;
    }
}
