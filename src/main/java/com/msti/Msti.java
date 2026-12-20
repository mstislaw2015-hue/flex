package com.msti;

import com.msti.gui.ClickGui;
import com.msti.module.Module;
import com.msti.module.ModuleManager;
import com.msti.module.impl.FakeNpc;
import com.msti.module.impl.ResetClient;
import com.msti.module.impl.Welcome;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod("msti")
public class Msti {
    /** Client name shown in the menu, HUD and welcome text. Change it here. */
    public static final String NAME = "Flex";

    public static final ModuleManager MODULES = new ModuleManager();

    @Mod.EventBusSubscriber(modid = "msti", value = Dist.CLIENT)
    public static class Events {
        @SubscribeEvent
        public static void onKey(InputEvent.Key e) {
            Minecraft mc = Minecraft.getInstance();
            if (e.getAction() != GLFW.GLFW_PRESS || mc.screen != null) return;
            ResetClient reset = MODULES.get(ResetClient.class);
            if (reset != null && reset.isHidden()) {
                if (e.getKey() == reset.restoreKey()) reset.restore();
                return;
            }
            if (e.getKey() == GLFW.GLFW_KEY_RIGHT_SHIFT) {
                mc.setScreen(new ClickGui());
                return;
            }
            for (Module m : MODULES.all) {
                if (m.bind == e.getKey()) m.click();
            }
        }

        @SubscribeEvent
        public static void onTick(TickEvent.ClientTickEvent e) {
            if (e.phase == TickEvent.Phase.END && Minecraft.getInstance().player != null) MODULES.tick();
        }

        @SubscribeEvent
        public static void onRender(RenderGuiEvent.Post e) {
            if (!Minecraft.getInstance().options.hideGui) MODULES.render(e.getGuiGraphics());
        }

        @SubscribeEvent
        public static void onJoin(ClientPlayerNetworkEvent.LoggingIn e) {Settings.load();
            Welcome w = MODULES.get(Welcome.class);
            if (w != null && w.isEnabled()) w.start();
        }

        @SubscribeEvent
        public static void onLeave(ClientPlayerNetworkEvent.LoggingOut e) {Settings.save();
            FakeNpc n = MODULES.get(FakeNpc.class);
            if (n != null) n.setEnabled(false);
        }
    }
}
