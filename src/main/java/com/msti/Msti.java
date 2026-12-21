package com.msti;

import com.msti.gui.ClickGui;
import com.msti.gui.HudLayout;
import com.msti.module.Module;
import com.msti.module.ModuleManager;
import com.msti.module.impl.BindSwap;
import com.msti.module.impl.FakeNpc;
import com.msti.module.impl.Point;
import com.msti.module.impl.ResetClient;
import com.msti.module.impl.Welcome;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.ScreenEvent;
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
            if (e.getAction() != GLFW.GLFW_PRESS) return;
            Minecraft mc = Minecraft.getInstance();
            if (ResetClient.isHidden()) {
                // While hidden the menu, binds and functions are dead. Only the restore key works.
                if (e.getKey() == ResetClient.restoreKey() && mc.screen == null) ResetClient.show();
                return;
            }
            BindSwap swap = MODULES.get(BindSwap.class);
            if (swap != null && swap.isEnabled() && swap.handleKey(e.getKey(), GLFW.GLFW_KEY_DELETE)) return;
            if (mc.screen != null) return;
            if (e.getKey() == GLFW.GLFW_KEY_RIGHT_SHIFT) {
                mc.setScreen(new ClickGui());
                return;
            }
            for (Module m : MODULES.all) {
                if (m.bind == e.getKey()) m.click();
            }
        }

        /** Средняя кнопка мыши при включённом Point ставит метку туда, куда смотришь. */
        @SubscribeEvent
        public static void onMouse(InputEvent.MouseButton.Pre e) {
            if (e.getAction() != GLFW.GLFW_PRESS || e.getButton() != GLFW.GLFW_MOUSE_BUTTON_MIDDLE) return;
            if (ResetClient.isHidden() || Minecraft.getInstance().screen != null) return;
            Point point = MODULES.get(Point.class);
            if (point != null && point.isEnabled()) {
                point.markFromCrosshair();
                e.setCanceled(true);
            }
        }

        /** Пока открыт чат, панели HUD можно перетаскивать мышью. */
        @SubscribeEvent
        public static void onChatPress(ScreenEvent.MouseButtonPressed.Pre e) {
            if (e.getScreen() instanceof ChatScreen && !ResetClient.isHidden()
                    && HudLayout.press(e.getMouseX(), e.getMouseY(), e.getButton())) e.setCanceled(true);
        }

        @SubscribeEvent
        public static void onChatDrag(ScreenEvent.MouseDragged.Pre e) {
            if (e.getScreen() instanceof ChatScreen && HudLayout.drag(e.getMouseX(), e.getMouseY())) e.setCanceled(true);
        }

        @SubscribeEvent
        public static void onChatRelease(ScreenEvent.MouseButtonReleased.Pre e) {
            if (e.getScreen() instanceof ChatScreen && HudLayout.release()) e.setCanceled(true);
        }

        @SubscribeEvent
        public static void onTick(TickEvent.ClientTickEvent e) {
            if (e.phase == TickEvent.Phase.END && Minecraft.getInstance().player != null) MODULES.tick();
        }

        @SubscribeEvent
        public static void onRender(RenderGuiEvent.Post e) {
            if (ResetClient.isHidden()) return;
            if (!Minecraft.getInstance().options.hideGui) MODULES.render(e.getGuiGraphics());
        }

        @SubscribeEvent
        public static void onJoin(ClientPlayerNetworkEvent.LoggingIn e) {
            Welcome w = MODULES.get(Welcome.class);
            if (w != null && w.isEnabled()) w.start();
        }

        @SubscribeEvent
        public static void onLeave(ClientPlayerNetworkEvent.LoggingOut e) {
            FakeNpc n = MODULES.get(FakeNpc.class);
            if (n != null) n.setEnabled(false);
        }
    }
}
