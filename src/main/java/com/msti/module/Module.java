package com.msti.module;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public abstract class Module {
    public final String name;
    public final Category category;
    private boolean enabled;
    public int bind = -1;

    protected Module(String name, Category category) {
        this.name = name;
        this.category = category;
    }

    protected Minecraft mc() { return Minecraft.getInstance(); }

    public boolean isEnabled() { return enabled; }

    public void toggle() { setEnabled(!enabled); }

    public void setEnabled(boolean value) {
        if (value == enabled) return;
        enabled = value;
        if (enabled) onEnable(); else onDisable();
    }

    public void click() { toggle(); }
    public void rightClick() {}
    public void middleClick() {}

    /** Колёсико над модулем в меню: dir > 0 следующий режим, dir < 0 предыдущий. */
    public void scroll(int dir) {
        if (dir > 0) rightClick(); else middleClick();
    }

    /** Выбранный режим, для сохранения в файл. Модули с режимами переопределяют. */
    public int getMode() { return 0; }

    /** Восстановить режим из файла. Модули с режимами переопределяют. */
    public void setMode(int mode) {}

    public String label() { return name; }

    protected void onEnable() {}
    protected void onDisable() {}
    public void onTick() {}
    public void onRender(GuiGraphics g) {}
}
