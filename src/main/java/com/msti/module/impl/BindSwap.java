package com.msti.module.impl;

import com.mojang.blaze3d.platform.InputConstants;
import com.msti.module.Category;
import com.msti.module.Module;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.lwjgl.glfw.GLFW;

public class BindSwap extends Module {
    private final Map<Integer, Integer> binds = new HashMap<>();

    public BindSwap() { super("BindSwap", Category.MISC); }

    @Override
    public void rightClick() {
        binds.clear();
        say("BindSwap: all binds cleared");
    }

    @Override
    public void scroll(int dir) {}

    @Override
    public String label() { return name + " (" + binds.size() + ")"; }

    @Override
    protected void onEnable() { MinecraftForge.EVENT_BUS.register(this); }

    @Override
    protected void onDisable() { MinecraftForge.EVENT_BUS.unregister(this); }

    @SubscribeEvent
    public void onScreenKey(ScreenEvent.KeyPressed.Pre e) {
        if (!(e.getScreen() instanceof InventoryScreen screen)) return;
        if ((e.getModifiers() & GLFW.GLFW_MOD_ALT) == 0) return;
        int key = e.getKeyCode();
        if (key == GLFW.GLFW_KEY_LEFT_ALT || key == GLFW.GLFW_KEY_RIGHT_ALT || key == GLFW.GLFW_KEY_ESCAPE) return;
        var p = mc().player;
        Slot slot = screen.getSlotUnderMouse();
        if (p == null || slot == null || slot.container != p.getInventory()) return;
        final int index = slot.getContainerSlot();
        if (index > 35) return;
        if (key == GLFW.GLFW_KEY_DELETE) {
            binds.values().removeIf(v -> v == index);
            say("BindSwap: slot cleared");
        } else {
            binds.put(key, index);
            String keyName = InputConstants.getKey(key, 0).getDisplayName().getString();
            say("BindSwap: " + keyName + " is now slot " + (index + 1));
        }
        e.setCanceled(true);
    }

    @SubscribeEvent
    public void onKey(InputEvent.Key e) {
        Minecraft mc = mc();
        if (e.getAction() != GLFW.GLFW_PRESS || mc.screen != null) return;
        if (mc.player == null || mc.gameMode == null) return;
        Integer index = binds.get(e.getKey());
        if (index == null) return;
        var p = mc.player;
        if (index < 9) {
            p.getInventory().selected = index;
            return;
        }
        mc.gameMode.handleInventoryMouseClick(p.inventoryMenu.containerId, index, p.getInventory().selected, ClickType.SWAP, p);
    }

    private void say(String text) {
        var p = mc().player;
        if (p != null) p.displayClientMessage(Component.literal(text), false);
    }
}
