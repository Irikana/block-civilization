package com.blockcivilization.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record StaminaSyncPacket(float stamina, float maxStamina, int displayTimer) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<StaminaSyncPacket> TYPE = 
        new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath("block_civilization", "stamina_sync"));
    
    public static final StreamCodec<RegistryFriendlyByteBuf, StaminaSyncPacket> STREAM_CODEC = 
        StreamCodec.of(
            StaminaSyncPacket::encode,
            StaminaSyncPacket::decode
        );

    public static void encode(RegistryFriendlyByteBuf buf, StaminaSyncPacket packet) {
        buf.writeFloat(packet.stamina);
        buf.writeFloat(packet.maxStamina);
        buf.writeInt(packet.displayTimer);
    }

    public static StaminaSyncPacket decode(RegistryFriendlyByteBuf buf) {
        return new StaminaSyncPacket(buf.readFloat(), buf.readFloat(), buf.readInt());
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
