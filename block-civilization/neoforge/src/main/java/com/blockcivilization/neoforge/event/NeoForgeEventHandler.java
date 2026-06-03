package com.blockcivilization.neoforge.event;

import com.blockcivilization.armor.SetEffectManager;
import com.blockcivilization.command.MinesiaCommandSyncHelper;
import com.blockcivilization.config.MinesiaHUDConfig;
import com.blockcivilization.globaldata.GlobalDataManager;
import com.blockcivilization.itemevent.ItemEventSystem;
import com.blockcivilization.minesia.MinesiaManager;
import com.blockcivilization.network.HUDConfigSyncPacket;
import com.blockcivilization.neoforge.network.NeoForgeNetworkHandler;
import com.blockcivilization.shield.ShieldManager;
import com.blockcivilization.stamina.StaminaManager;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

@EventBusSubscriber
public class NeoForgeEventHandler {

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (event.getServer() != null) {
            if (event.getServer().getTickCount() == 1) {
                GlobalDataManager.init();
            }
            for (ServerPlayer player : event.getServer().getPlayerList().getPlayers()) {
                SetEffectManager.onPlayerTick(player);
                StaminaManager.onPlayerTick(player);
                MinesiaManager.onPlayerTick(player);
                ShieldManager.onPlayerTick(player);
                ItemEventSystem.onPlayerTick(player);
                GlobalDataManager.onPlayerTick(player);
                checkBiomeChange(player);
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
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
            NeoForgeNetworkHandler.sendHUDConfigSync(player, packet);
        }
    }

    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            SetEffectManager.onPlayerLogout(player);
            StaminaManager.onPlayerLogout(player);
            MinesiaManager.onPlayerLogout(player);
            ShieldManager.onPlayerLogout(player);
            ItemEventSystem.onPlayerLogout(player);
            GlobalDataManager.onPlayerLogout(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            SetEffectManager.onPlayerRespawn(player);
            StaminaManager.onPlayerRespawn(player);
            MinesiaManager.onPlayerRespawn(player);
            ShieldManager.onPlayerRespawn(player);
            ItemEventSystem.onPlayerRespawn(player);
        }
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
                NeoForgeNetworkHandler.sendBiomeDisplay(player, biomeId, biomeTranslationKey);
            }
        }
    }
}
