package com.possible_triangle.create_jetpack.client;

import com.possible_triangle.create_jetpack.Content;
import com.possible_triangle.create_jetpack.client.compat.TrinketsClientCompat;
import com.possible_triangle.create_jetpack.client.config.ClientConfig;
import com.zurrtum.create.client.AllItemTooltips;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;

public class CreateJetpackClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ClientConfig.register();
        AllItemTooltips.register(Content.JETPACK_ITEM);
        AllItemTooltips.register(Content.NETHERITE_JETPACK_ITEM);
        FlightClientHandler.register();
        ControlsDisplay.register();

        if (FabricLoader.getInstance().isModLoaded("trinkets_updated")) {
            TrinketsClientCompat.register();
        }
    }
}
