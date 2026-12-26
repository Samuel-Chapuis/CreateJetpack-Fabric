package com.possible_triangle.create_jetpack.flight;

import com.possible_triangle.create_jetpack.CreateJetpackMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record JetpackThrustStatePayload(int entityId, boolean thrusting) implements CustomPacketPayload {

    public static final Type<JetpackThrustStatePayload> TYPE = new Type<>(CreateJetpackMod.id("thrust_state"));

    public static final StreamCodec<RegistryFriendlyByteBuf, JetpackThrustStatePayload> STREAM_CODEC = StreamCodec.of(
        (buf, payload) -> {
            buf.writeVarInt(payload.entityId());
            buf.writeBoolean(payload.thrusting());
        },
        buf -> new JetpackThrustStatePayload(buf.readVarInt(), buf.readBoolean())
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
