package com.blockcivilization.fabric.event;

import com.blockcivilization.armor.SetEffectManager;
import com.blockcivilization.config.MinesiaHUDConfig;
import com.blockcivilization.fabric.network.FabricNetworkHandler;
import com.blockcivilization.globaldata.GlobalDataManager;
import com.blockcivilization.itemevent.ItemEventSystem;
import com.blockcivilization.minesia.MinesiaManager;
import com.blockcivilization.network.HUDConfigSyncPacket;
import com.blockcivilization.shield.ShieldManager;
import com.blockcivilization.shield.ShieldSyncHandler;
import com.blockcivilization.stamina.StaminaManager;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;

public class FabricEventHandler {
    public static void register() {
        ShieldManager.setSyncHandler((player, shield, maxShield, displayTimer) -> 
            FabricNetworkHandler.sendShieldSync(player, shield, maxShield, displayTimer)
        );

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTickCount() == 1) {
                GlobalDataManager.init();
            }
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                SetEffectManager.onPlayerTick(player);
                StaminaManager.onPlayerTick(player);
                MinesiaManager.onPlayerTick(player);
                ShieldManager.onPlayerTick(player);
                ItemEventSystem.onPlayerTick(player);
                GlobalDataManager.onPlayerTick(player);
                checkBiomeChange(player);
            }
        });

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayer player = handler.getPlayer();
            GlobalDataManager.onPlayerLogin(player);
            MinesiaManager.syncMinesiaToClient(player, MinesiaManager.getMinesiaData(player));
            StaminaManager.syncStaminaToClient(player, StaminaManager.getStaminaData(player));
            ShieldManager.syncShieldToClient(player, ShieldManager.getShieldData(player));

            HUDConfigSyncPacket packet = new HUDConfigSyncPacket(
                MinesiaHUDConfig.isEnabled(),
                MinesiaHUDConfig.isDebugEnabled(),
                MinesiaHUDConfig.getOpacity(),
                MinesiaHUDConfig.getScale(),
                MinesiaHUDConfig.getHotbarMode()
            );
            FabricNetworkHandler.sendHUDConfigSync(player, packet);
        });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            ServerPlayer player = handler.getPlayer();
            SetEffectManager.onPlayerLogout(player);
            StaminaManager.onPlayerLogout(player);
            MinesiaManager.onPlayerLogout(player);
            ShieldManager.onPlayerLogout(player);
            ItemEventSystem.onPlayerLogout(player);
            GlobalDataManager.onPlayerLogout(player);
        });

        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
            SetEffectManager.onPlayerRespawn(newPlayer);
            StaminaManager.onPlayerRespawn(newPlayer);
            MinesiaManager.onPlayerRespawn(newPlayer);
            ShieldManager.onPlayerRespawn(newPlayer);
            ItemEventSystem.onPlayerRespawn(newPlayer);
        });
    }
    
    private static void checkBiomeChange(ServerPlayer player) {
        BlockPos pos = player.blockPosition();
        var biomeHolder = player.level().getBiome(pos);
        if (biomeHolder.isBound()) {
            net.minecraft.resources.Identifier biomeId = player.level().registryAccess()
                .lookupOrThrow(net.minecraft.core.registries.Registries.BIOME)
                .getKey(biomeHolder.value());
            
            if (biomeId != null && !MinesiaManager.getMinesiaData(player).hasVisitedBiome(biomeId)) {
                MinesiaManager.onBiomeVisit(player, biomeId);
                
                String biomeTranslationKey = "biome." + biomeId.getNamespace() + "." + biomeId.getPath();
                FabricNetworkHandler.sendBiomeDisplay(player, biomeId, biomeTranslationKey);
            }
        }
    }
}
