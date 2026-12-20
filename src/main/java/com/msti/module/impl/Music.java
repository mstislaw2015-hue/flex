package com.msti.module.impl;

import com.msti.module.Category;
import com.msti.module.Module;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;
import net.minecraft.network.chat.Component;

public class Music extends Module {
    private final List<File> tracks = new ArrayList<>();
    private int idx = 0;
    private Clip clip;

    public Music() { super("Music", Category.MISC); }

    private void scan() {
        File dir = new File(mc().gameDirectory, "msti_music");
        dir.mkdirs();
        File[] files = dir.listFiles((d, n) -> n.toLowerCase().endsWith(".wav"));
        tracks.clear();
        if (files != null) {
            Arrays.sort(files);
            tracks.addAll(Arrays.asList(files));
        }
        if (idx >= tracks.size()) idx = 0;
    }

    @Override
    public String label() {
        if (tracks.isEmpty()) return name;
        String n = tracks.get(idx).getName();
        if (n.length() > 16) n = n.substring(0, 16);
        return name + " " + n;
    }

    @Override
    public void rightClick() { step(1); }

    @Override
    public void middleClick() { step(-1); }

    private void step(int d) {
        scan();
        if (tracks.isEmpty()) return;
        idx = (idx + d + tracks.size()) % tracks.size();
        if (isEnabled()) play();
    }

    @Override
    protected void onEnable() { play(); }

    @Override
    protected void onDisable() { stop(); }

    private void play() {
        stop();
        scan();
        if (tracks.isEmpty()) {
            say("Music: put .wav files into the msti_music folder in the game folder");
            return;
        }
        try {
            AudioInputStream in = AudioSystem.getAudioInputStream(tracks.get(idx));
            final Clip c = AudioSystem.getClip();
            c.open(in);
            c.addLineListener(ev -> {
                if (ev.getType() == LineEvent.Type.STOP && c == clip) {
                    mc().execute(() -> {
                        if (isEnabled() && !tracks.isEmpty()) {
                            idx = (idx + 1) % tracks.size();
                            play();
                        }
                    });
                }
            });
            clip = c;
            c.start();
        } catch (Exception ex) {
            say("Music: cannot play this file, only WAV works");
        }
    }

    private void stop() {
        Clip c = clip;
        clip = null;
        if (c != null) {
            c.stop();
            c.close();
        }
    }

    private void say(String text) {
        var p = mc().player;
        if (p != null) p.displayClientMessage(Component.literal(text), false);
    }
}
