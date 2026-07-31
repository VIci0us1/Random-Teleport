package com.example.randomteleport;

import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Per-player cooldown between {@code /rtp} uses.
 */
public final class RtpCooldownManager {

    private static final Map<UUID, Long> lastUse = new HashMap<>();

    private RtpCooldownManager() {
    }

    public static boolean isReady(ServerPlayer player) {
        long cooldown = RtpConfig.getCooldownMillis();
        if (cooldown <= 0L) {
            return true;
        }
        Long last = lastUse.get(player.getUUID());
        if (last == null) {
            return true;
        }
        return System.currentTimeMillis() - last >= cooldown;
    }

    public static void markUsed(ServerPlayer player) {
        lastUse.put(player.getUUID(), System.currentTimeMillis());
    }

    /** Whole seconds left on the cooldown (rounded up), or 0. */
    public static long secondsRemaining(ServerPlayer player) {
        long cooldown = RtpConfig.getCooldownMillis();
        if (cooldown <= 0L) {
            return 0L;
        }
        Long last = lastUse.get(player.getUUID());
        if (last == null) {
            return 0L;
        }
        long remaining = cooldown - (System.currentTimeMillis() - last);
        return remaining <= 0L ? 0L : (remaining + 999L) / 1000L;
    }

    public static void clear(ServerPlayer player) {
        lastUse.remove(player.getUUID());
    }
}
