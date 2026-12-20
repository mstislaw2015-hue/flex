package com.msti.module.impl;

import com.msti.gui.AccountScreen;
import com.msti.module.Category;
import com.msti.module.Module;

public class AccountModule extends Module {
    public AccountModule() { super("Accounts", Category.MISC); }

    @Override
    public void click() { mc().setScreen(new AccountScreen()); }

    @Override
    public void scroll(int dir) {}
}
