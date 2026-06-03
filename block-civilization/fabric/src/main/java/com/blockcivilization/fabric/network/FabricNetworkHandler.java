package com.blockcivilization.fabric.network;

import com.blockcivilization.command.MinesiaCommandSyncHelper;
import com.blockcivilization.damage.DamageDisplayData;
import com.blockcivilization.minesia.ClientMinesiaData;
import com.blockcivilization.network.BiomeDisplayPacket;
import com.blockcivilization.network.DamageDisplayPacket;
import com.blockcivilization.network.HUDConfigSyncPacket;
import com.blockcivilization.network.MinesiaSyncPacket;
import com.blockcivilization.network.ShieldSyncPacket;
import com.blockcivilization.network.StaminaSyncPacket;
import com.blockcivilization.shield.ClientShieldData;
import com.blockcivilization.stamina.ClientStaminaData;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

public class FabricNetworkHandler {
    public static void register() {
        PayloadTypeRegistry.clientboundPlay().register(DamageDisplayPacket.TYPE, DamageDisplayPacket.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(StaminaSyncPacket.TYPE, StaminaSyncPacket.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(MinesiaSyncPacket.TYPE, MinesiaSyncPacket.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(BiomeDisplayPacket.TYPE, BiomeDisplayPacket.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(ShieldSyncPacket.TYPE, ShieldSyncPacket.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(HUDConfigSyncPacket.TYPE, HUDConfigSyncPacket.STREAM_CODEC);

        MinesiaCommandSyncHelper.setInstance(MinesiaCommandSyncHelper.create((player, pkt) -> sendHUDConfigSync(player, pkt)));
    }

    public static void registerClient() {
        ClientPlayNetworking.registerGlobalReceiver(DamageDisplayPacket.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                if (context.client().player != null) {
                    DamageDisplayData.recordDamage(context.client().player.getUUID(), payload.damage(), payload.isCritical());
                }
            });
        });
        
        ClientPlayNetworking.registerGlobalReceiver(StaminaSyncPacket.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                ClientStaminaData.set(payload.stamina(), payload.maxStamina(), payload.displayTimer());
            });
        });
        
        ClientPlayNetworking.registerGlobalReceiver(MinesiaSyncPacket.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                ClientMinesiaData.setLevel(payload.level());
                ClientMinesiaData.setExperience(payload.experience());
                ClientMinesiaData.setExperienceToNextLevel(payload.experienceToNextLevel());
            });
        });
        
        ClientPlayNetworking.registerGlobalReceiver(BiomeDisplayPacket.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                com.blockcivilization.fabric.client.hud.BiomeDisplayRenderer.showBiome(payload.biomeName());
            });
        });

        ClientPlayNetworking.registerGlobalReceiver(ShieldSyncPacket.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                ClientShieldData.set(payload.shield(), payload.maxShield(), payload.displayTimer());
            });
        });

        ClientPlayNetworking.registerGlobalReceiver(HUDConfigSyncPacket.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                payload.applyOnClient();
            });
        });
    }

    public static void sendToPlayer(ServerPlayer player, float damage, boolean isCritical) {
        DamageDisplayPacket packet = new DamageDisplayPacket(damage, isCritical);
        ServerPlayNetworking.send(player, packet);
    }
    
    public static void sendStaminaSync(ServerPlayer player, float stamina, float maxStamina, int displayTimer) {
        StaminaSyncPacket packet = new StaminaSyncPacket(stamina, maxStamina, displayTimer);
        ServerPlayNetworking.send(player, packet);
    }
    
    public static void sendMinesiaSync(ServerPlayer player, int level, float experience, float experienceToNextLevel) {
        MinesiaSyncPacket packet = new MinesiaSyncPacket(level, experience, experienceToNextLevel);
        ServerPlayNetworking.send(player, packet);
    }
    
    public static void sendBiomeDisplay(ServerPlayer player, net.minecraft.resources.Identifier biomeId, String biomeName) {
        BiomeDisplayPacket packet = new BiomeDisplayPacket(biomeId, biomeName);
        ServerPlayNetworking.send(player, packet);
    }

    public static void sendShieldSync(ServerPlayer player, float shield, float maxShield, int displayTimer) {
        ShieldSyncPacket packet = new ShieldSyncPacket(shield, maxShield, displayTimer);
        ServerPlayNetworking.send(player, packet);
    }

    public static void sendHUDConfigSync(ServerPlayer player, HUDConfigSyncPacket packet) {
        ServerPlayNetworking.send(player, packet);
    }
}
