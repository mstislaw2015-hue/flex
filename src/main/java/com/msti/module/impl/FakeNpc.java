package com.msti.module.impl;

import com.mojang.authlib.GameProfile;
import com.msti.module.Category;
import com.msti.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;

import java.util.Random;
import java.util.UUID;

/**
 * A decorative NPC that appears 3 blocks in front of you.
 * It exists only on your own screen: other players and the server never see it.
 * When you come within 4 blocks, stars sparkle around it.
 */
public class FakeNpc extends Module {
    private RemotePlayer npc;
    private int npcId;
    private final Random rnd = new Random();

    public FakeNpc() {
        super("FakeNPC", Category.VISUAL);
    }

    @Override
    protected void onEnable() {
        spawn();
    }

    @Override
    protected void onDisable() {
        remove();
    }

    @Override
    public void onTick() {
        Minecraft mc = mc();
        if (mc.level == null || mc.player == null) {
            npc = null;
            setEnabled(false);
            return;
        }
        if (npc == null || npc.level() != mc.level) {
            spawn();
        }
        sparkle(mc.level, mc.player);
    }

    private void sparkle(ClientLevel level, LocalPlayer p) {
        if (npc == null || p.distanceTo(npc) > 4.0f) {
            return;
        }
        for (int i = 0; i < 2; i++) {
            double ox = (rnd.nextDouble() - 0.5) * 1.2;
            double oy = rnd.nextDouble() * 2.0;
            double oz = (rnd.nextDouble() - 0.5) * 1.2;
            level.addParticle(ParticleTypes.END_ROD,
                    npc.getX() + ox, npc.getY() + oy, npc.getZ() + oz,
                    0.0, 0.02, 0.0);
        }
    }

    private void spawn() {
        Minecraft mc = mc();
        ClientLevel level = mc.level;
        LocalPlayer p = mc.player;
        if (level == null || p == null) {
            return;
        }
        remove();

        npc = new RemotePlayer(level, new GameProfile(UUID.randomUUID(), "Flex_NPC"));
        npcId = 2_000_000_000 - new Random().nextInt(1_000_000);
        npc.setId(npcId);

        double yaw = Math.toRadians(p.getYRot());
        double x = p.getX() - Math.sin(yaw) * 3.0;
        double z = p.getZ() + Math.cos(yaw) * 3.0;
        float face = p.getYRot() + 180f;

        npc.moveTo(x, p.getY(), z, face, 0f);
        npc.setYHeadRot(face);
        npc.yBodyRot = face;
        level.addPlayer(npcId, npc);
    }

    private void remove() {
        ClientLevel level = mc().level;
        if (npc != null && level != null) {
            level.removeEntity(npcId, Entity.RemovalReason.DISCARDED);
        }
        npc = null;
    }
}
