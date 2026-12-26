package com.possible_triangle.create_jetpack.config;

import com.possible_triangle.create_jetpack.CreateJetpackMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record SyncConfigPayload(SyncedConfig config) implements CustomPacketPayload {

    public static final Type<SyncConfigPayload> TYPE = new Type<>(CreateJetpackMod.id("config_sync"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncConfigPayload> STREAM_CODEC = StreamCodec.of(
        (buf, payload) -> {
            SyncedConfig c = payload.config();
            buf.writeVarInt(c.usesPerTank());
            buf.writeVarInt(c.usesPerTankHover());
            buf.writeDouble(c.horizontalSpeed());
            buf.writeDouble(c.verticalSpeed());
            buf.writeDouble(c.acceleration());
            buf.writeDouble(c.hoverSpeed());
            buf.writeDouble(c.swimModifier());
            buf.writeDouble(c.elytraBoost());
        },
        buf -> new SyncConfigPayload(new SyncedConfig(
            buf.readVarInt(),
            buf.readVarInt(),
            buf.readDouble(),
            buf.readDouble(),
            buf.readDouble(),
            buf.readDouble(),
            buf.readDouble(),
            buf.readDouble()
        ))
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
