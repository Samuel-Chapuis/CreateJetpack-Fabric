package com.possible_triangle.create_jetpack.config;

import com.possible_triangle.create_jetpack.CreateJetpackMod;
import com.zurrtum.create.catnip.config.Builder;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;
import org.jspecify.annotations.Nullable;

public final class Configs {

    private static ServerConfig localServer;
    private static volatile @Nullable IServerConfig syncedServer;

    private Configs() {
    }

    public static void registerServer() {
        localServer = Builder.create(ServerConfig::new, CreateJetpackMod.MOD_ID, "server");
        PayloadTypeRegistry.clientboundPlay().register(SyncConfigPayload.TYPE, SyncConfigPayload.STREAM_CODEC);
    }

    public static IServerConfig server() {
        IServerConfig synced = syncedServer;
        return synced != null ? synced : localServer;
    }

    public static void setSyncedServer(@Nullable IServerConfig config) {
        syncedServer = config;
    }

    public static void syncConfig(ServerPlayer player) {
        CreateJetpackMod.LOGGER.debug("Sending Create Jetpack server config to {}", player.getScoreboardName());
        ServerPlayNetworking.send(player, new SyncConfigPayload(SyncedConfig.from(localServer)));
    }
}
