package com.msti.module.impl;

import com.msti.module.Category;
import com.msti.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.client.event.ClientChatEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.Locale;
import java.util.Random;

/** Робот-питомец. Пишешь в чат, он отвечает в облачке на твоём экране. Ответы вшиты в код. */
public class Pet extends Module {
    private static final String[] NAMES = {"Робо", "Бит", "Нова", "Кузя"};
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
    public String label() { return "Pet " + NAMES[name]; }

    @Override
    protected void onEnable() {
        MinecraftForge.EVENT_BUS.register(this);
        say("Привет! Я " + NAMES[name] + ". Напиши в чат: привет, помощь, шутка, как дела или пока.");
    }

    @Override
    protected void onDisable() { MinecraftForge.EVENT_BUS.unregister(this); }

    private void say(String text) {
        bubble = text;
        bubbleLeft = 220;
    }

    private String pick(String... variants) {
        return variants[rnd.nextInt(variants.length)];
    }

    @SubscribeEvent
    public void onChat(ClientChatEvent e) {
        String m = e.getMessage().toLowerCase(Locale.ROOT);
        if (m.contains("привет") || m.contains("здаров") || m.contains("hello")) {
            say(pick("Привет! Рад тебя видеть.", "Здорово! Чем займёмся?"));
        } else if (m.contains("помощь") || m.contains("помоги") || m.contains("help")) {
            say("Right Shift открывает меню. Ctrl + клавиша над модулем ставит бинд.");
        } else if (m.contains("шутк") || m.contains("joke")) {
            say(pick("Почему крипер перешёл дорогу? Чтобы взорвать другую сторону.",
                     "Копал алмазы, нашёл землю. В целом то же самое.",
                     "Зомби не ходит к врачу. Он и так в хорошей форме."));
        } else if (m.contains("как дела") || m.contains("как ты")) {
            say(pick("Отлично! Батарея заряжена.", "Всё хорошо, летаю рядом с тобой."));
        } else if (m.contains("спасибо") || m.contains("thanks")) {
            say("Всегда пожалуйста!");
        } else if (m.contains("пока") || m.contains("bye")) {
            say("Пока! Возвращайся скорее.");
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

        // тело, голова, глаза, антенна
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
