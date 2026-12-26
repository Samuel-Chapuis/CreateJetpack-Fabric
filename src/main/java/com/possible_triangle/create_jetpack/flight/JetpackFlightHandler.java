package com.possible_triangle.create_jetpack.flight;

import com.possible_triangle.create_jetpack.config.Configs;
import com.possible_triangle.create_jetpack.config.IServerConfig;
import com.possible_triangle.create_jetpack.item.JetpackItem;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

public final class JetpackFlightHandler {

    private static final List<Function<LivingEntity, @Nullable ItemStack>> JETPACK_FINDERS = new ArrayList<>();
    private static final Map<UUID, FlightInputState> PLAYER_INPUTS = new ConcurrentHashMap<>();
    private static final Map<UUID, Boolean> THRUSTING_PLAYERS = new ConcurrentHashMap<>();

    static {
        addJetpackFinder(entity -> {
            ItemStack chest = entity.getItemBySlot(EquipmentSlot.CHEST);
            return chest.getItem() instanceof JetpackItem ? chest : null;
        });
    }

    private JetpackFlightHandler() {
    }

    public static void addJetpackFinder(Function<LivingEntity, @Nullable ItemStack> finder) {
        JETPACK_FINDERS.add(finder);
    }

    public static void register() {
        PayloadTypeRegistry.serverboundPlay().register(FlightInputPayload.TYPE, FlightInputPayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(
            JetpackThrustStatePayload.TYPE,
            JetpackThrustStatePayload.STREAM_CODEC
        );

        ServerPlayNetworking.registerGlobalReceiver(FlightInputPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            context.server().execute(() -> PLAYER_INPUTS.put(player.getUUID(), payload.state()));
        });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            UUID id = handler.getPlayer().getUUID();
            PLAYER_INPUTS.remove(id);
            THRUSTING_PLAYERS.remove(id);
        });
    }

    public static @Nullable ItemStack findJetpackStack(LivingEntity entity) {
        for (Function<LivingEntity, @Nullable ItemStack> finder : JETPACK_FINDERS) {
            ItemStack stack = finder.apply(entity);
            if (stack != null && !stack.isEmpty() && stack.getItem() instanceof JetpackItem) {
                return stack;
            }
        }
        return null;
    }

    public static @Nullable JetpackItem findJetpack(LivingEntity entity) {
        ItemStack stack = findJetpackStack(entity);
        return stack != null && stack.getItem() instanceof JetpackItem jetpack ? jetpack : null;
    }

    public static FlightInputState getInput(Player player) {
        return PLAYER_INPUTS.getOrDefault(player.getUUID(), FlightInputState.EMPTY);
    }

    public static void setInput(Player player, FlightInputState state) {
        PLAYER_INPUTS.put(player.getUUID(), state);
    }

    public static void clearClientState() {
        PLAYER_INPUTS.clear();
        THRUSTING_PLAYERS.clear();
    }

    public static boolean isThrusting(Player player) {
        return THRUSTING_PLAYERS.getOrDefault(player.getUUID(), false);
    }

    public static void setRemoteThrusting(Player player, boolean thrusting) {
        if (thrusting) {
            THRUSTING_PLAYERS.put(player.getUUID(), true);
        } else {
            THRUSTING_PLAYERS.remove(player.getUUID());
        }
    }

    public static void tickPlayer(Player player) {
        if (player.isSpectator() || player.getAbilities().flying || player.isPassenger() || !player.isAlive()) {
            updateThrusting(player, false);
            return;
        }

        JetpackItem jetpack = findJetpack(player);
        if (jetpack == null) {
            updateThrusting(player, false);
            return;
        }

        FlightInputState input = getInput(player);
        if (!input.engineActive()) {
            updateThrusting(player, false);
            return;
        }

        boolean ascending = input.up();
        boolean descending = input.down();
        boolean hovering = input.hoverActive() && !player.onGround() && !ascending;
        boolean elytraBoost = player.isFallFlying() && ascending;
        boolean swimBoost = player.isSwimming() && ascending;
        boolean active = ascending || hovering;

        if (!active) {
            updateThrusting(player, false);
            return;
        }

        boolean hoverOnly = hovering && !ascending;
        if (!player.isCreative() && !jetpack.hasEnoughAir(player, hoverOnly)) {
            updateThrusting(player, false);
            return;
        }

        IServerConfig cfg = Configs.server();
        Vec3 motion = player.getDeltaMovement();

        if (elytraBoost) {
            Vec3 look = player.getLookAngle();
            Vec3 target = look.scale(cfg.elytraBoost());
            motion = motion.add(target.subtract(motion).scale(0.15));
            player.setDeltaMovement(motion);
        } else if (swimBoost) {
            Vec3 look = player.getLookAngle();
            double boost = cfg.horizontalSpeed() * cfg.swimModifier() * 2.0;
            motion = motion.add(look.scale(boost));
            player.setDeltaMovement(motion);
        } else {
            double accelStep = 0.08 + cfg.acceleration() * 0.15;
            double newY;
            if (ascending) {
                newY = Math.min(motion.y + accelStep, cfg.verticalSpeed());
            } else {
                double targetY = descending ? Math.min(cfg.hoverSpeed(), -cfg.verticalSpeed() * 0.5) : cfg.hoverSpeed();
                if (motion.y < targetY) {
                    newY = Math.min(motion.y + accelStep, targetY);
                } else {
                    newY = Math.max(motion.y - 0.08, targetY);
                }
            }

            double newX = motion.x;
            double newZ = motion.z;
            double strafe = (input.left() ? 1.0 : 0.0) - (input.right() ? 1.0 : 0.0);
            double forward = (input.forward() ? 1.0 : 0.0) - (input.backward() ? 1.0 : 0.0);
            if (strafe != 0.0 || forward != 0.0) {
                double len = Math.sqrt(strafe * strafe + forward * forward);
                strafe /= len;
                forward /= len;
                double speed = cfg.horizontalSpeed() * (player.isSprinting() ? 1.5 : 1.0);
                if (player.isInWater()) {
                    speed *= cfg.swimModifier();
                }
                float yawRad = player.getYRot() * Mth.DEG_TO_RAD;
                float sin = Mth.sin(yawRad);
                float cos = Mth.cos(yawRad);
                newX += (strafe * cos - forward * sin) * speed;
                newZ += (forward * cos + strafe * sin) * speed;
            }

            player.setDeltaMovement(newX, newY, newZ);
            if (newY >= cfg.hoverSpeed() - 0.05) {
                player.resetFallDistance();
            }
        }

        updateThrusting(player, true);

        if (!player.level().isClientSide()) {
            jetpack.consumeAir(player, hoverOnly);
        }
    }

    private static void updateThrusting(Player player, boolean thrusting) {
        Boolean previous = thrusting
            ? THRUSTING_PLAYERS.put(player.getUUID(), true)
            : THRUSTING_PLAYERS.remove(player.getUUID());
        boolean wasThrusting = Boolean.TRUE.equals(previous);

        if (wasThrusting != thrusting && player instanceof ServerPlayer serverPlayer) {
            JetpackThrustStatePayload payload = new JetpackThrustStatePayload(serverPlayer.getId(), thrusting);
            for (ServerPlayer tracker : PlayerLookup.tracking(serverPlayer)) {
                ServerPlayNetworking.send(tracker, payload);
            }
        }
    }
}
