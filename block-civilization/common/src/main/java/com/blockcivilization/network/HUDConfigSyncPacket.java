package com.blockcivilization.network;

import com.blockcivilization.config.MinesiaHUDConfig;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record HUDConfigSyncPacket(boolean enabled, boolean debugEnabled, float opacity, float scale,
                                   int hotbarMode) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<HUDConfigSyncPacket> TYPE =
        new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath("block_civilization", "hud_config_sync"));

    public static final StreamCodec<RegistryFriendlyByteBuf, HUDConfigSyncPacket> STREAM_CODEC =
        StreamCodec.of(
            HUDConfigSyncPacket::encode,
            HUDConfigSyncPacket::decode
        );

    public static void encode(RegistryFriendlyByteBuf buf, HUDConfigSyncPacket packet) {
        buf.writeBoolean(packet.enabled);
        buf.writeBoolean(packet.debugEnabled);
        buf.writeFloat(packet.opacity);
        buf.writeFloat(packet.scale);
        buf.writeInt(packet.hotbarMode);
    }

    public static HUDConfigSyncPacket decode(RegistryFriendlyByteBuf buf) {
        return new HUDConfigSyncPacket(
            buf.readBoolean(),
            buf.readBoolean(),
            buf.readFloat(),
            buf.readFloat(),
            buf.readInt()
        );
    }

    public void applyOnClient() {
        MinesiaHUDConfig.setEnabled(enabled);
        MinesiaHUDConfig.setDebugEnabled(debugEnabled);
        MinesiaHUDConfig.setOpacity(opacity);
        MinesiaHUDConfig.setScale(scale);
        MinesiaHUDConfig.setHotbarMode(hotbarMode);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
