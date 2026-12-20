package com.msti.account;

import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.User;

/** Changes the nick shown in the game on this computer. It does not log in to any account. */
public class AccountManager {
    private static final String[] A = {"Dark", "Swift", "Cool", "Lazy", "Mad", "Tiny", "Epic", "Wild", "Frost", "Silent"};
    private static final String[] B = {"Wolf", "Fox", "Creeper", "Knight", "Ghost", "Panda", "Tiger", "Miner", "Ninja", "Dragon"};
    private static final Random R = new Random();

    public static String randomName() {
        String n = A[R.nextInt(A.length)] + B[R.nextInt(B.length)] + R.nextInt(100);
        return n.length() > 16 ? n.substring(0, 16) : n;
    }

    public static boolean valid(String n) { return n.matches("[A-Za-z0-9_]{3,16}"); }

    public static String current() { return Minecraft.getInstance().getUser().getName(); }

    public static boolean setName(String name) {
        if (!valid(name)) return false;
        Minecraft mc = Minecraft.getInstance();
        String id = UUID.nameUUIDFromBytes(("OfflinePlayer:" + name).getBytes(StandardCharsets.UTF_8)).toString().replace("-", "");
        User user = new User(name, id, "0", Optional.empty(), Optional.empty(), User.Type.LEGACY);
        try {
            for (Field f : Minecraft.class.getDeclaredFields()) {
                if (f.getType() == User.class) {
                    f.setAccessible(true);
                    f.set(mc, user);
                    return true;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
}
