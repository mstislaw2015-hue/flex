package com.msti.module.impl;

import com.msti.module.Category;
import com.msti.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.event.ClientChatEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.Locale;
import java.util.Random;

/** Pet robot. Type a message in chat and it answers on your screen only. Replies are built in. */
public class Pet extends Module {
    private static final String[] NAMES = {"Robo", "Bit", "Nova", "Kuzya"};
    private int name = 0;
    private final Random rnd = new Random();
    private String bubble = "";
    private int bubbleLeft;
    private float bob;

    public Pet() { super("Pet", Category.VISUAL); }

    @Override
    public void rightClick() { name = (name + 1) % NAMES.length; }

    @Override
    public void middleClick() { name = (name + NAMES.length - 1) % NAMES.length; }

    @Override
    public String label() { return name() + " " + NAMES[this.name]; }

    private String name() { return "Pet"; }

    @Override
    protected void onEnable() {
        MinecraftForge.EVENT_BUS.register(this);
        say("Hi! I'm " + NAMES[name] + ". Write hi, help, joke or bye in chat.");
    }

    @Override
    protected void onDisable() { MinecraftForge.EVENT_BUS.unregister(this); }

    private void say(String text) {
        bubble = text;
        bubbleLeft = 200;
    }

    @SubscribeEvent
    public void onChat(ClientChatEvent e) {
        String m = e.getMessage().toLowerCase(Locale.ROOT);
        if (m.contains("hi") || m.contains("hello") || m.contains("\u043f\u0440\u0438\u0432\u0435\u0442")) {
            say("Hello! Nice to see you.");
        } else if (m.contains("help") || m.contains("\u043f\u043e\u043c\u043e\u0449\u044c")) {
            say("Right Shift opens the menu. Ctrl + key over a module sets a bind.");
        } else if (m.contains("joke") || m.contains("\u0448\u0443\u0442\u043a\u0430")) {
            String[] jokes = {"Why did the creeper cross the road? To blow up the other side.",
                "I tried to mine diamonds. Found dirt. Same thing, really."};
            say(jokes[rnd.nextInt(jokes.length)]);
        } else if (m.contains("bye") || m.contains("\u043f\u043e\u043a\u0430")) {
            say("See you soon!");
        } else {
            return;
        }
    }

    @Override
    public void onTick() {
        bob += 0.15f;
        if (bubbleLeft > 0) bubbleLeft--;
    }

    @Override
    public void onRender(GuiGraphics g) {
        Minecraft mc = mc();
        if (mc.player == null) return;
        int w = g.guiWidth();
        int h = g.guiHeight();
        int x = w - 60;
        int y = h - 70 + (int) (Math.sin(bob) * 3);

        // body, head, eyes, antenna
        g.fill(x, y + 14, x + 28, y + 36, 0xFFB0B8D0);
        g.fill(x + 3, y, x + 25, y + 14, 0xFFD0D6E8);
        g.fill(x + 7, y + 4, x + 11, y + 8, 0xFF2030A0);
        g.fill(x + 17, y + 4, x + 21, y + 8, 0xFF2030A0);
        g.fill(x + 13, y - 5, x + 15, y, 0xFFB0B8D0);
        g.fill(x + 12, y - 8, x + 16, y - 5, 0xFFFF6080);
        g.fill(x + 3, y + 36, x + 11, y + 42, 0xFF8890A8);
        g.fill(x + 17, y + 36, x + 25, y + 42, 0xFF8890A8);

        if (bubbleLeft > 0) {
            int tw = mc.font.width(bubble);
            int bx = Math.max(4, x + 14 - tw - 10);
            int by = y - 6;
            g.fill(bx, by, bx + tw + 8, by + 14, 0xE0141830);
            g.drawString(mc.font, bubble, bx + 4, by + 3, 0xFFFFFFFF);
        }
    }
}
