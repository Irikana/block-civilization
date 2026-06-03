package com.blockcivilization.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record DamageDisplayPacket(float damage, boolean isCritical) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<DamageDisplayPacket> TYPE = 
        new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath("block_civilization", "damage_display"));
    
    public static final StreamCodec<RegistryFriendlyByteBuf, DamageDisplayPacket> STREAM_CODEC = 
        StreamCodec.of(
            DamageDisplayPacket::encode,
            DamageDisplayPacket::decode
        );

    public static void encode(RegistryFriendlyByteBuf buf, DamageDisplayPacket packet) {
        buf.writeFloat(packet.damage);
        buf.writeBoolean(packet.isCritical);
    }

    public static DamageDisplayPacket decode(RegistryFriendlyByteBuf buf) {
        return new DamageDisplayPacket(buf.readFloat(), buf.readBoolean());
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
