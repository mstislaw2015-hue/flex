package com.msti.module.impl;

import com.msti.module.Category;
import com.msti.module.Module;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;

/**
 * Plays your own music. Put .wav files into the "msti-music" folder inside the game folder.
 * Left click: on/off. Right click or wheel: next track. Middle click: previous track.
 */
public class Music extends Module {
    private final List<File> tracks = new ArrayList<>();
    private int idx = 0;
    private Clip clip;

    public Music() { super("Music", Category.MISC); }

    private File folder() {
        File f = new File(mc().gameDirectory, "msti-music");
        f.mkdirs();
        return f;
    }

    private void scan() {
        tracks.clear();
        File[] all = folder().listFiles((d, n) -> n.toLowerCase().endsWith(".wav"));
        if (all != null) for (File f : all) tracks.add(f);
        tracks.sort(File::compareTo);
        if (idx >= tracks.size()) idx = 0;
    }

    @Override
    public String label() {
        if (!isEnabled()) return name;
        if (tracks.isEmpty()) return name + " (no .wav)";
        String n = tracks.get(idx).getName();
        return name + " " + (n.length() > 12 ? n.substring(0, 12) : n);
    }

    @Override
    public void rightClick() { if (!tracks.isEmpty()) { idx = (idx + 1) % tracks.size(); if (isEnabled()) play(); } }

    @Override
    public void middleClick() { if (!tracks.isEmpty()) { idx = (idx + tracks.size() - 1) % tracks.size(); if (isEnabled()) play(); } }

    @Override
    protected void onEnable() { scan(); play(); }

    @Override
    protected void onDisable() { stop(); }

    private void play() {
        stop();
        if (tracks.isEmpty()) return;
        try (AudioInputStream in = AudioSystem.getAudioInputStream(tracks.get(idx))) {
            clip = AudioSystem.getClip();
            clip.open(in);
            clip.loop(Clip.LOOP_CONTINUOUSLY);
            clip.start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void stop() {
        if (clip != null) { clip.stop(); clip.close(); clip = null; }
    }
}
