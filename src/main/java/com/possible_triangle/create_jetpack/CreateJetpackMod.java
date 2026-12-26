package com.possible_triangle.create_jetpack;

import com.possible_triangle.create_jetpack.compat.TrinketsCompat;
import com.possible_triangle.create_jetpack.config.Configs;
import com.possible_triangle.create_jetpack.flight.JetpackFlightHandler;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CreateJetpackMod implements ModInitializer {

    public static final String MOD_ID = "create_jetpack";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        Configs.registerServer();
        Content.register();
        JetpackFlightHandler.register();

        if (FabricLoader.getInstance().isModLoaded("trinkets_updated")) {
            TrinketsCompat.register();
        }

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> Configs.syncConfig(handler.getPlayer()));
    }
}
