package com.possible_triangle.create_jetpack.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.possible_triangle.create_jetpack.CreateJetpackMod;
import com.possible_triangle.create_jetpack.client.config.ClientConfig;
import com.possible_triangle.create_jetpack.config.Configs;
import com.possible_triangle.create_jetpack.config.SyncConfigPayload;
import com.possible_triangle.create_jetpack.flight.FlightInputPayload;
import com.possible_triangle.create_jetpack.flight.FlightInputState;
import com.possible_triangle.create_jetpack.flight.JetpackFlightHandler;
import com.possible_triangle.create_jetpack.flight.JetpackThrustStatePayload;
import com.possible_triangle.create_jetpack.item.JetpackItem;
import com.zurrtum.create.infrastructure.particle.AirParticleData;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public final class FlightClientHandler {

    public static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(CreateJetpackMod.id("controls"));

    public static final KeyMapping TOGGLE_ENGINE = KeyMappingHelper.registerKeyMapping(new KeyMapping(
        "key.create_jetpack.toggle_engine",
        InputConstants.Type.KEYBOARD,
        InputConstants.KEY_G,
        CATEGORY
    ));

    public static final KeyMapping TOGGLE_HOVER = KeyMappingHelper.registerKeyMapping(new KeyMapping(
        "key.create_jetpack.toggle_hover",
        InputConstants.Type.KEYBOARD,
        InputConstants.KEY_H,
        CATEGORY
    ));

    private static boolean engineActive = false;
    private static boolean hoverActive = false;
    private static FlightInputState lastSentState = FlightInputState.EMPTY;

    private FlightClientHandler() {
    }

    public static boolean isEngineActive() {
        return engineActive;
    }

    public static boolean isHoverActive() {
        return hoverActive;
    }

    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(SyncConfigPayload.TYPE, (payload, context) ->
            context.client().execute(() -> {
                CreateJetpackMod.LOGGER.debug("Received server config; hover speed: {}", payload.config().hoverSpeed());
                Configs.setSyncedServer(payload.config());
            })
        );

        ClientPlayNetworking.registerGlobalReceiver(JetpackThrustStatePayload.TYPE, (payload, context) ->
            context.client().execute(() -> {
                ClientLevel level = context.client().level;
                if (level == null) {
                    return;
                }
                Entity entity = level.getEntity(payload.entityId());
                if (entity instanceof Player player) {
                    JetpackFlightHandler.setRemoteThrusting(player, payload.thrusting());
                }
            })
        );

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            Configs.setSyncedServer(null);
            JetpackFlightHandler.clearClientState();
            engineActive = false;
            hoverActive = false;
            lastSentState = FlightInputState.EMPTY;
        });

        ClientTickEvents.END_CLIENT_TICK.register(FlightClientHandler::onClientTick);
    }

    private static void onClientTick(Minecraft mc) {
        LocalPlayer player = mc.player;
        ClientLevel level = mc.level;
        if (player == null || level == null) {
            return;
        }

        while (TOGGLE_ENGINE.consumeClick()) {
            engineActive = !engineActive;
        }
        while (TOGGLE_HOVER.consumeClick()) {
            hoverActive = !hoverActive;
        }

        Input presses = player.input.keyPresses;
        FlightInputState current = new FlightInputState(
            engineActive,
            hoverActive,
            presses.jump(),
            presses.shift(),
            presses.forward(),
            presses.backward(),
            presses.left(),
            presses.right()
        );

        JetpackFlightHandler.setInput(player, current);

        if (!current.equals(lastSentState)) {
            lastSentState = current;
            if (mc.getConnection() != null) {
                ClientPlayNetworking.send(new FlightInputPayload(current));
            }
        }

        if (!mc.isPaused()) {
            spawnParticles(level);
        }
    }

    private static void spawnParticles(ClientLevel level) {
        ParticleOptions particle = ClientConfig.get().spawnSnowParticles()
            ? ParticleTypes.SNOWFLAKE
            : new AirParticleData(0.0F, 0.01F);

        for (Player player : level.players()) {
            if (!JetpackFlightHandler.isThrusting(player)) {
                continue;
            }
            JetpackItem jetpack = JetpackFlightHandler.findJetpack(player);
            if (jetpack == null) {
                continue;
            }

            float bodyYawRad = -player.yBodyRot * Mth.DEG_TO_RAD;
            Vec3 playerMotion = player.getDeltaMovement();
            for (Vec3 offset : jetpack.getThrusters()) {
                Vec3 rotated = offset.yRot(bodyYawRad);
                double x = player.getX() + rotated.x;
                double y = player.getY() + rotated.y;
                double z = player.getZ() + rotated.z;
                double vx = playerMotion.x * 0.25 + (level.getRandom().nextDouble() - 0.5) * 0.04;
                double vy = -0.25 + (level.getRandom().nextDouble() - 0.5) * 0.04;
                double vz = playerMotion.z * 0.25 + (level.getRandom().nextDouble() - 0.5) * 0.04;
                level.addParticle(particle, x, y, z, vx, vy, vz);
            }
        }
    }
}
