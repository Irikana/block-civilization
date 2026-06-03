package com.blockcivilization.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record BiomeDisplayPacket(Identifier biomeId, String biomeName) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<BiomeDisplayPacket> TYPE = 
        new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath("block_civilization", "biome_display"));
    
    public static final StreamCodec<RegistryFriendlyByteBuf, BiomeDisplayPacket> STREAM_CODEC = 
        StreamCodec.of(
            BiomeDisplayPacket::encode,
            BiomeDisplayPacket::decode
        );

    public static void encode(RegistryFriendlyByteBuf buf, BiomeDisplayPacket packet) {
        buf.writeIdentifier(packet.biomeId);
        buf.writeUtf(packet.biomeName);
    }

    public static BiomeDisplayPacket decode(RegistryFriendlyByteBuf buf) {
        return new BiomeDisplayPacket(buf.readIdentifier(), buf.readUtf());
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
