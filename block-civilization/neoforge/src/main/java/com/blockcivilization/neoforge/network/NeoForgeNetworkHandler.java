package com.blockcivilization.neoforge.network;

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
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = "block_civilization")
public class NeoForgeNetworkHandler {
    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("block_civilization");

        registrar.playToClient(
            DamageDisplayPacket.TYPE,
            DamageDisplayPacket.STREAM_CODEC,
            (packet, context) -> {
                context.enqueueWork(() -> {
                    if (context.player() != null) {
                        DamageDisplayData.recordDamage(
                            context.player().getUUID(), 
                            packet.damage(), 
                            packet.isCritical()
                        );
                    }
                });
            }
        );
        
        registrar.playToClient(
            StaminaSyncPacket.TYPE,
            StaminaSyncPacket.STREAM_CODEC,
            (packet, context) -> {
                context.enqueueWork(() -> {
                    ClientStaminaData.set(packet.stamina(), packet.maxStamina(), packet.displayTimer());
                });
            }
        );
        
        registrar.playToClient(
            MinesiaSyncPacket.TYPE,
            MinesiaSyncPacket.STREAM_CODEC,
            (packet, context) -> {
                context.enqueueWork(() -> {
                    ClientMinesiaData.setLevel(packet.level());
                    ClientMinesiaData.setExperience(packet.experience());
                    ClientMinesiaData.setExperienceToNextLevel(packet.experienceToNextLevel());
                });
            }
        );
        
        registrar.playToClient(
            BiomeDisplayPacket.TYPE,
            BiomeDisplayPacket.STREAM_CODEC,
            (packet, context) -> {
                context.enqueueWork(() -> {
                    com.blockcivilization.neoforge.client.hud.BiomeDisplayRenderer.showBiome(packet.biomeName());
                });
            }
        );

        registrar.playToClient(
            ShieldSyncPacket.TYPE,
            ShieldSyncPacket.STREAM_CODEC,
            (packet, context) -> {
                context.enqueueWork(() -> {
                    ClientShieldData.set(packet.shield(), packet.maxShield(), packet.displayTimer());
                });
            }
        );

        registrar.playToClient(
            HUDConfigSyncPacket.TYPE,
            HUDConfigSyncPacket.STREAM_CODEC,
            (packet, context) -> {
                context.enqueueWork(() -> {
                    packet.applyOnClient();
                });
            }
        );

        MinesiaCommandSyncHelper.setInstance(MinesiaCommandSyncHelper.create((player, pkt) -> sendHUDConfigSync(player, pkt)));
    }

    public static void sendToPlayer(ServerPlayer player, float damage, boolean isCritical) {
        DamageDisplayPacket packet = new DamageDisplayPacket(damage, isCritical);
        PacketDistributor.sendToPlayer(player, packet);
    }
    
    public static void sendStaminaSync(ServerPlayer player, float stamina, float maxStamina, int displayTimer) {
        StaminaSyncPacket packet = new StaminaSyncPacket(stamina, maxStamina, displayTimer);
        PacketDistributor.sendToPlayer(player, packet);
    }
    
    public static void sendMinesiaSync(ServerPlayer player, int level, float experience, float experienceToNextLevel) {
        MinesiaSyncPacket packet = new MinesiaSyncPacket(level, experience, experienceToNextLevel);
        PacketDistributor.sendToPlayer(player, packet);
    }
    
    public static void sendBiomeDisplay(ServerPlayer player, Identifier biomeId, String biomeName) {
        BiomeDisplayPacket packet = new BiomeDisplayPacket(biomeId, biomeName);
        PacketDistributor.sendToPlayer(player, packet);
    }

    public static void sendShieldSync(ServerPlayer player, float shield, float maxShield, int displayTimer) {
        ShieldSyncPacket packet = new ShieldSyncPacket(shield, maxShield, displayTimer);
        PacketDistributor.sendToPlayer(player, packet);
    }

    public static void sendHUDConfigSync(ServerPlayer player, HUDConfigSyncPacket packet) {
        PacketDistributor.sendToPlayer(player, packet);
    }
}
