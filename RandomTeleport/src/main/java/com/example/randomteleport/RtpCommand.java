package com.example.randomteleport;

import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

import java.util.Arrays;

/**
 * Registers {@code /rtp} (teleport to a safe random spot) and {@code /rtp reload}
 * (op-only, reloads the config).
 */
public final class RtpCommand {

    private RtpCommand() {
    }

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(Commands.literal("rtp")
                        .executes(RtpCommand::execute)
                        .then(Commands.literal("reload")
                                .requires(RtpCommand::isOp)
                                .executes(RtpCommand::reload))));
    }

    /** Ops on a dedicated server, or anyone in singleplayer/LAN. */
    private static boolean isOp(CommandSourceStack source) {
        Entity entity = source.getEntity();
        if (!(entity instanceof ServerPlayer player)) {
            return true;
        }
        if (!source.getServer().isDedicatedServer()) {
            return true;
        }
        String[] opNames = source.getServer().getPlayerList().getOpNames();
        return Arrays.asList(opNames).contains(player.getScoreboardName());
    }

    private static void tell(ServerPlayer player, String raw, String... replacements) {
        if (RtpMessages.isBlank(raw)) {
            return;
        }
        player.sendSystemMessage(RtpMessages.format(raw, replacements));
    }

    private static void failNoPlayer(CommandSourceStack source, String raw) {
        if (RtpMessages.isBlank(raw)) {
            return;
        }
        source.sendFailure(RtpMessages.format(raw));
    }

    private static int execute(CommandContext<CommandSourceStack> ctx) {
        CommandSourceStack source = ctx.getSource();
        ServerPlayer player;
        try {
            player = source.getPlayerOrException();
        } catch (Exception e) {
            failNoPlayer(source, RtpConfig.msgPlayerOnly());
            return 0;
        }

        ServerLevel level = player.level();
        if (RtpConfig.isOverworldOnly() && level.dimension() != Level.OVERWORLD) {
            tell(player, RtpConfig.msgWrongDimension());
            return 0;
        }
        if (!RtpCooldownManager.isReady(player)) {
            long secs = RtpCooldownManager.secondsRemaining(player);
            tell(player, RtpConfig.msgCooldown(), "seconds", String.valueOf(secs));
            return 0;
        }

        tell(player, RtpConfig.msgSearching());
        BlockPos target = SafeLocationFinder.findSafeLocation(level);
        if (target == null) {
            tell(player, RtpConfig.msgNoLocation());
            RandomTeleportMod.LOGGER.warn("No safe location found for '{}' after {} attempts",
                    player.getName().getString(), RtpConfig.getMaxAttempts());
            return 0;
        }

        // Poof at both ends.
        level.playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0f, 1.0f);
        double x = target.getX() + 0.5;
        double y = target.getY();
        double z = target.getZ() + 0.5;
        player.connection.teleport(x, y, z, player.getYRot(), player.getXRot());
        level.playSound(null, target, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0f, 1.0f);

        RtpCooldownManager.markUsed(player);
        tell(player, RtpConfig.msgSuccess(),
                "x", String.valueOf(target.getX()),
                "y", String.valueOf(target.getY()),
                "z", String.valueOf(target.getZ()));
        RandomTeleportMod.LOGGER.info("Player '{}' rtp'd to {}",
                player.getName().getString(), target.toShortString());
        return 1;
    }

    private static int reload(CommandContext<CommandSourceStack> ctx) {
        RtpConfig.load();
        CommandSourceStack source = ctx.getSource();
        if (!RtpMessages.isBlank(RtpConfig.msgReloaded())) {
            source.sendSuccess(() -> RtpMessages.format(RtpConfig.msgReloaded()), true);
        }
        return 1;
    }
}
