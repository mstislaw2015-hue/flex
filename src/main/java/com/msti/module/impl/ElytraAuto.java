package com.msti.module.impl;

import com.msti.Msti;
import com.msti.module.Category;
import com.msti.module.ElytraFlight;
import com.msti.module.Module;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;

/**
 * Сам находит элитры, надевает их, кладёт фейерверки в хотбар, взлетает и держит высоту.
 * ПКМ по кнопке в меню или колёсико: высота 120 / 160 / 200 / 250.
 */
public class ElytraAuto extends Module {
    private final ElytraFlight flight = new ElytraFlight();
    private int altIdx = 0;

    public ElytraAuto() { super("ElytraAuto", Category.MOVEMENT); }

    @Override
    public void rightClick() { altIdx = (altIdx + 1) % ElytraFlight.ALTS.length; }

    @Override
    public void middleClick() { altIdx = (altIdx + ElytraFlight.ALTS.length - 1) % ElytraFlight.ALTS.length; }

    @Override
    public int getMode() { return altIdx; }

    @Override
    public void setMode(int m) { altIdx = Math.floorMod(m, ElytraFlight.ALTS.length); }

    @Override
    public String label() { return name + " Y" + ElytraFlight.ALTS[altIdx]; }

    @Override
    protected void onEnable() { flight.reset(mc()); }

    @Override
    protected void onDisable() { flight.reset(mc()); }

    @Override
    public void onTick() {
        LocalPlayer p = mc().player;
        if (p == null) return;
        int alt = ElytraFlight.altitude(p.level(), altIdx);
        ElytraFlight.Status s = flight.tick(mc(), p, alt, null);
        String msg = switch (s) {
            case NO_ELYTRA -> "no elytra in the inventory";
            case NO_ROCKETS -> "no fireworks left";
            case FAILED -> "could not take off";
            default -> null;
        };
        if (msg != null) {
            p.sendSystemMessage(Component.literal("[" + Msti.NAME + "] ElytraAuto: " + msg));
            setEnabled(false);
        }
    }
}
