package com.msti.gui;

import com.msti.account.AccountManager;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class AccountScreen extends Screen {
    private EditBox field;
    private String status = "";

    public AccountScreen() { super(Component.literal("Accounts")); }

    @Override
    protected void init() {
        int cx = width / 2;
        int cy = height / 2;
        field = new EditBox(font, cx - 100, cy - 30, 200, 20, Component.literal("Nick"));
        field.setMaxLength(16);
        field.setValue(AccountManager.current());
        addRenderableWidget(field);
        addRenderableWidget(Button.builder(Component.literal("Random"),
                b -> field.setValue(AccountManager.randomName())).bounds(cx - 100, cy - 4, 98, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Apply"),
                b -> apply()).bounds(cx + 2, cy - 4, 98, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Back"),
                b -> minecraft.setScreen(new ClickGui())).bounds(cx - 100, cy + 22, 200, 20).build());
    }

    private void apply() {
        String n = field.getValue().trim();
        if (AccountManager.setName(n)) status = "Nick set: " + n;
        else status = "Bad nick: 3 to 16 letters, digits or _";
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        renderBackground(g);
        g.drawCenteredString(font, "Account manager", width / 2, height / 2 - 52, 0xFFFFFF);
        g.drawCenteredString(font, status, width / 2, height / 2 + 50, 0xDDDDDD);
        super.render(g, mx, my, pt);
    }
}
