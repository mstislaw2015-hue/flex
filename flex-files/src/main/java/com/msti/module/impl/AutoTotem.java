package com.msti.module.impl;

import com.msti.module.Category;
import com.msti.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.Items;

/** When the totem in your off hand is gone, finds another one and moves it there after a delay. */
public class AutoTotem extends Module {
    private static final int[] DELAY_TICKS = {20, 10, 4, 0};
    private static final String[] NAMES = {"1.0s", "0.5s", "0.2s", "Instant"};
    private int idx = 0;
    private int wait = 0;

    public AutoTotem() { super("AutoTotem", Category.COMBAT); }

    @Override
    public void rightClick() { idx = (idx + 1) % DELAY_TICKS.length; }

    @Override
    public void middleClick() { idx = (idx + DELAY_TICKS.length - 1) % DELAY_TICKS.length; }

    @Override
    public String label() { return name + " " + NAMES[idx]; }

    @Override
    public void onTick() {
        Minecraft mc = mc();
        var p = mc.player;
        if (p == null || mc.gameMode == null || mc.screen != null) return;
        if (p.getOffhandItem().is(Items.TOTEM_OF_UNDYING)) { wait = 0; return; }
        int slot = -1;
        for (int i = 0; i < 36; i++) {
            if (p.getInventory().getItem(i).is(Items.TOTEM_OF_UNDYING)) { slot = i; break; }
        }
        if (slot < 0) { wait = 0; return; }
        if (++wait <= DELAY_TICKS[idx]) return;
        wait = 0;
        int menuSlot = slot < 9 ? slot + 36 : slot; // hotbar slots come last in the player menu
        mc.gameMode.handleInventoryMouseClick(p.inventoryMenu.containerId, menuSlot, 40, ClickType.SWAP, p);
    }
}
