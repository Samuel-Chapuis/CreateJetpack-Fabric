package com.possible_triangle.create_jetpack.flight;

import com.possible_triangle.create_jetpack.CreateJetpackMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record FlightInputPayload(FlightInputState state) implements CustomPacketPayload {

    public static final Type<FlightInputPayload> TYPE = new Type<>(CreateJetpackMod.id("flight_input"));

    public static final StreamCodec<RegistryFriendlyByteBuf, FlightInputPayload> STREAM_CODEC = StreamCodec.of(
        (buf, payload) -> buf.writeByte(payload.state().toByte()),
        buf -> new FlightInputPayload(FlightInputState.fromByte(buf.readByte()))
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
