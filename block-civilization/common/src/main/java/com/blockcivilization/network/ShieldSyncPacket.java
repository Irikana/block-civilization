package com.blockcivilization.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record ShieldSyncPacket(float shield, float maxShield, int displayTimer) implements CustomPacketPayload {
    public static final Type<ShieldSyncPacket> TYPE = new Type<>(
        Identifier.fromNamespaceAndPath("block_civilization", "shield_sync")
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, ShieldSyncPacket> STREAM_CODEC = StreamCodec.of(
        ShieldSyncPacket::encode,
        ShieldSyncPacket::decode
    );

    private static void encode(RegistryFriendlyByteBuf buf, ShieldSyncPacket packet) {
        buf.writeFloat(packet.shield);
        buf.writeFloat(packet.maxShield);
        buf.writeInt(packet.displayTimer);
    }

    private static ShieldSyncPacket decode(RegistryFriendlyByteBuf buf) {
        return new ShieldSyncPacket(buf.readFloat(), buf.readFloat(), buf.readInt());
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
