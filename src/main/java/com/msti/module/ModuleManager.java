package com.msti.module;

import com.msti.module.impl.Animations;
import com.msti.module.impl.AutoSprint;
import com.msti.module.impl.CustomWorld;
import com.msti.module.impl.FakeNpc;
import com.msti.module.impl.Hud;
import com.msti.module.impl.Info;
import com.msti.module.impl.Pet;
import com.msti.module.impl.Physics;
import com.msti.module.impl.Stretch;
import com.msti.module.impl.Welcome;
import net.minecraft.client.gui.GuiGraphics;
import java.util.ArrayList;
import java.util.List;

public class ModuleManager {
    public final List<Module> all = new ArrayList<>();

    public ModuleManager() {
        all.add(new AutoSprint());
        all.add(new Hud());
        all.add(new Welcome());
        all.add(new FakeNpc());
        all.add(new Animations());
        all.add(new CustomWorld());
        all.add(new Stretch());
        all.add(new Pet());
        all.add(new Physics());
        all.add(new Info());

        get(Hud.class).setEnabled(true);
        get(Welcome.class).setEnabled(true);
        get(Info.class).setEnabled(true);
    }

    public List<Module> in(Category c) {
        List<Module> out = new ArrayList<>();
        for (Module m : all) if (m.category == c) out.add(m);
        return out;
    }

    public <T extends Module> T get(Class<T> type) {
        for (Module m : all) if (type.isInstance(m)) return type.cast(m);
        return null;
    }

    public void tick() {
        for (Module m : all) if (m.isEnabled()) m.onTick();
    }

    public void render(GuiGraphics g) {
        for (Module m : all) if (m.isEnabled()) m.onRender(g);
    }
}
