package com.example.randomteleport;

import net.fabricmc.loader.api.FabricLoader;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Properties-file config for Random Teleport: the search center/radius, cooldown,
 * attempt budget, water/dimension rules, and all user-facing messages. Stored at
 * {@code config/randomteleport.properties}. New keys are added on load without
 * touching existing values.
 */
public final class RtpConfig {

    private static final String FILE_NAME = "randomteleport.properties";

    private static int centerX = 0;
    private static int centerZ = 0;
    private static int minRadius = 500;
    private static int maxRadius = 5000;
    private static double cooldownSeconds = 60.0;
    private static int maxAttempts = 40;
    private static boolean allowWaterLanding = false;
    private static boolean overworldOnly = true;

    private static String msgSearching = "&7Searching for a safe location...";
    private static String msgSuccess = "&aTeleported to &f{x}, {y}, {z}";
    private static String msgCooldown = "&ePlease wait {seconds}s before using /rtp again.";
    private static String msgNoLocation = "&cCouldn't find a safe spot. Please try again.";
    private static String msgWrongDimension = "&c/rtp can only be used in the Overworld.";
    private static String msgPlayerOnly = "&cOnly a player can use /rtp.";
    private static String msgReloaded = "&aRandom Teleport config reloaded.";

    private static final String[] ALL_KEYS = {
            "center-x", "center-z", "min-radius", "max-radius", "cooldown-seconds",
            "max-attempts", "allow-water-landing", "overworld-only", "msg-searching",
            "msg-success", "msg-cooldown", "msg-no-location", "msg-wrong-dimension",
            "msg-player-only", "msg-reloaded"};

    private RtpConfig() {
    }

    public static int getCenterX() {
        return centerX;
    }

    public static int getCenterZ() {
        return centerZ;
    }

    public static int getMinRadius() {
        return minRadius;
    }

    public static int getMaxRadius() {
        return maxRadius;
    }

    public static double getCooldownSeconds() {
        return cooldownSeconds;
    }

    public static long getCooldownMillis() {
        return (long) (cooldownSeconds * 1000.0);
    }

    public static int getMaxAttempts() {
        return maxAttempts;
    }

    public static boolean allowWaterLanding() {
        return allowWaterLanding;
    }

    public static boolean isOverworldOnly() {
        return overworldOnly;
    }

    public static String msgSearching() {
        return msgSearching;
    }

    public static String msgSuccess() {
        return msgSuccess;
    }

    public static String msgCooldown() {
        return msgCooldown;
    }

    public static String msgNoLocation() {
        return msgNoLocation;
    }

    public static String msgWrongDimension() {
        return msgWrongDimension;
    }

    public static String msgPlayerOnly() {
        return msgPlayerOnly;
    }

    public static String msgReloaded() {
        return msgReloaded;
    }

    private static Path configPath() {
        return FabricLoader.getInstance().getConfigDir().resolve(FILE_NAME);
    }

    public static void load() {
        Path path = configPath();
        if (!Files.exists(path)) {
            save();
            RandomTeleportMod.LOGGER.info("Created default config at {}", path);
            return;
        }
        Properties props = new Properties();
        try (BufferedReader in = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            props.load(in);
            centerX = readInt(props, "center-x", centerX);
            centerZ = readInt(props, "center-z", centerZ);
            minRadius = readInt(props, "min-radius", minRadius);
            maxRadius = readInt(props, "max-radius", maxRadius);
            maxAttempts = readInt(props, "max-attempts", maxAttempts);
            cooldownSeconds = readDouble(props, "cooldown-seconds", cooldownSeconds);
            allowWaterLanding = readBool(props, "allow-water-landing", allowWaterLanding);
            overworldOnly = readBool(props, "overworld-only", overworldOnly);
            msgSearching = props.getProperty("msg-searching", msgSearching);
            msgSuccess = props.getProperty("msg-success", msgSuccess);
            msgCooldown = props.getProperty("msg-cooldown", msgCooldown);
            msgNoLocation = props.getProperty("msg-no-location", msgNoLocation);
            msgWrongDimension = props.getProperty("msg-wrong-dimension", msgWrongDimension);
            msgPlayerOnly = props.getProperty("msg-player-only", msgPlayerOnly);
            msgReloaded = props.getProperty("msg-reloaded", msgReloaded);

            if (minRadius < 0) {
                minRadius = 0;
            }
            if (maxRadius <= minRadius) {
                maxRadius = minRadius + 1000;
                RandomTeleportMod.LOGGER.warn("max-radius must be greater than min-radius; using {}", maxRadius);
            }
            if (maxAttempts < 1) {
                maxAttempts = 1;
            }
            if (cooldownSeconds < 0.0) {
                cooldownSeconds = 0.0;
            }

            RandomTeleportMod.LOGGER.info("Config loaded: centre ({},{}), radius {}-{}, cooldown {}s, overworldOnly={}",
                    centerX, centerZ, minRadius, maxRadius, cooldownSeconds, overworldOnly);

            if (isMissingAnyKey(props)) {
                save();
                RandomTeleportMod.LOGGER.info("Added new settings to {} (existing values kept)", FILE_NAME);
            }
        } catch (IOException e) {
            RandomTeleportMod.LOGGER.error("Failed to read {}, using defaults", FILE_NAME, e);
        }
    }

    public static void save() {
        Path path = configPath();
        Properties props = new Properties();
        props.setProperty("center-x", String.valueOf(centerX));
        props.setProperty("center-z", String.valueOf(centerZ));
        props.setProperty("min-radius", String.valueOf(minRadius));
        props.setProperty("max-radius", String.valueOf(maxRadius));
        props.setProperty("cooldown-seconds", String.valueOf(cooldownSeconds));
        props.setProperty("max-attempts", String.valueOf(maxAttempts));
        props.setProperty("allow-water-landing", String.valueOf(allowWaterLanding));
        props.setProperty("overworld-only", String.valueOf(overworldOnly));
        props.setProperty("msg-searching", msgSearching);
        props.setProperty("msg-success", msgSuccess);
        props.setProperty("msg-cooldown", msgCooldown);
        props.setProperty("msg-no-location", msgNoLocation);
        props.setProperty("msg-wrong-dimension", msgWrongDimension);
        props.setProperty("msg-player-only", msgPlayerOnly);
        props.setProperty("msg-reloaded", msgReloaded);
        try {
            Files.createDirectories(path.getParent());
            try (BufferedWriter out = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                props.store(out, "Random Teleport config\n"
                        + "center-x / center-z: the point /rtp measures its radius from\n"
                        + "min-radius / max-radius: distance range from that centre\n"
                        + "cooldown-seconds: per-player wait between uses (0 = none)\n"
                        + "max-attempts: how many spots to test before giving up\n"
                        + "allow-water-landing: if true, landing in water is acceptable\n"
                        + "overworld-only: if true, /rtp only works in the Overworld\n"
                        + "\n"
                        + "Messages ---------------------------------------------------------\n"
                        + "Use & for colour codes (&a green, &c red, &e yellow, &7 grey...).\n"
                        + "Use && if you want a literal & character.\n"
                        + "Leave a message blank to turn it off completely.\n"
                        + "Placeholders: {x} {y} {z} in msg-success, {seconds} in msg-cooldown");
            }
        } catch (IOException e) {
            RandomTeleportMod.LOGGER.error("Failed to write {}", FILE_NAME, e);
        }
    }

    private static boolean isMissingAnyKey(Properties props) {
        for (String key : ALL_KEYS) {
            if (props.getProperty(key) == null) {
                return true;
            }
        }
        return false;
    }

    private static int readInt(Properties p, String key, int fallback) {
        String v = p.getProperty(key);
        if (v == null) {
            return fallback;
        }
        try {
            return Integer.parseInt(v.trim());
        } catch (NumberFormatException e) {
            RandomTeleportMod.LOGGER.warn("Invalid {} '{}', using {}", key, v, fallback);
            return fallback;
        }
    }

    private static double readDouble(Properties p, String key, double fallback) {
        String v = p.getProperty(key);
        if (v == null) {
            return fallback;
        }
        try {
            return Double.parseDouble(v.trim());
        } catch (NumberFormatException e) {
            RandomTeleportMod.LOGGER.warn("Invalid {} '{}', using {}", key, v, fallback);
            return fallback;
        }
    }

    private static boolean readBool(Properties p, String key, boolean fallback) {
        String v = p.getProperty(key);
        if (v == null) {
            return fallback;
        }
        return Boolean.parseBoolean(v.trim());
    }
}
