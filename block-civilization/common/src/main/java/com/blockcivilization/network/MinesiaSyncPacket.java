package com.blockcivilization.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record MinesiaSyncPacket(int level, float experience, float experienceToNextLevel) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<MinesiaSyncPacket> TYPE = 
        new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath("block_civilization", "minesia_sync"));
    
    public static final StreamCodec<RegistryFriendlyByteBuf, MinesiaSyncPacket> STREAM_CODEC = 
        StreamCodec.of(
            MinesiaSyncPacket::encode,
            MinesiaSyncPacket::decode
        );

    public static void encode(RegistryFriendlyByteBuf buf, MinesiaSyncPacket packet) {
        buf.writeInt(packet.level);
        buf.writeFloat(packet.experience);
        buf.writeFloat(packet.experienceToNextLevel);
    }

    public static MinesiaSyncPacket decode(RegistryFriendlyByteBuf buf) {
        return new MinesiaSyncPacket(buf.readInt(), buf.readFloat(), buf.readFloat());
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
