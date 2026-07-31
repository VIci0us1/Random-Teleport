package com.example.randomteleport;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Random Teleport — adds {@code /rtp} to send a player to a safe random spot
 * within a configurable radius. Entirely server-side; vanilla clients need
 * nothing installed.
 */
public class RandomTeleportMod implements ModInitializer {

    public static final String MOD_ID = "randomteleport";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        RtpConfig.load();
        RtpCommand.register();
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
                RtpCooldownManager.clear(handler.player));
        LOGGER.info("Random Teleport loaded!");
    }
}
