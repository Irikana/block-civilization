package com.blockcivilization.shield;

import com.blockcivilization.config.MinesiaHUDConfig;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ShieldManager {
    private static final Map<UUID, ShieldData> playerShieldMap = new HashMap<>();
    private static final Map<UUID, Float> preDamageHealthMap = new HashMap<>();
    private static ShieldSyncHandler syncHandler;

    public static void setSyncHandler(ShieldSyncHandler handler) {
        syncHandler = handler;
    }

    public static ShieldData getShieldData(ServerPlayer player) {
        return playerShieldMap.computeIfAbsent(player.getUUID(), uuid -> {
            float maxShield = (float) player.getAttributeValue(Attributes.ARMOR);
            return new ShieldData(maxShield);
        });
    }

    public static void removePlayer(ServerPlayer player) {
        playerShieldMap.remove(player.getUUID());
        preDamageHealthMap.remove(player.getUUID());
    }

    public static void onPlayerTick(ServerPlayer player) {
        if (player.isCreative() || player.isSpectator()) {
            return;
        }

        ShieldData data = getShieldData(player);

        float currentMaxShield = (float) player.getAttributeValue(Attributes.ARMOR);
        data.setMaxShield(currentMaxShield);

        data.tickRegen();

        if (data.shouldRegen()) {
            data.regenShield(MinesiaHUDConfig.SHIELD_REGEN_RATE);
        }

        data.incrementSyncCounter();
        if (data.shouldSync()) {
            data.resetSyncCounter();
            syncShieldToClient(player, data);
        }
    }

    public static void onPlayerDamage(ServerPlayer player, float originalDamage) {
        if (player.isCreative() || player.isSpectator()) {
            return;
        }

        ShieldData data = getShieldData(player);
        float absorbed = data.absorbDamage(originalDamage);
        if (absorbed > 0) {
            player.heal(absorbed);
            syncShieldToClient(player, data);
        }
    }

    public static void storePreDamageHealth(ServerPlayer player) {
        preDamageHealthMap.put(player.getUUID(), player.getHealth());
    }

    public static float getPreDamageHealth(ServerPlayer player) {
        return preDamageHealthMap.getOrDefault(player.getUUID(), player.getHealth());
    }

    public static void onPlayerRespawn(ServerPlayer player) {
        ShieldData data = getShieldData(player);
        float maxShield = (float) player.getAttributeValue(Attributes.ARMOR);
        data.setMaxShield(maxShield);
        data.setShield(maxShield);
        syncShieldToClient(player, data);
    }

    public static void onPlayerLogout(ServerPlayer player) {
    }

    public static void loadPlayerData(ServerPlayer player, ShieldData data) {
        playerShieldMap.put(player.getUUID(), data);
    }

    public static ShieldData savePlayerData(ServerPlayer player) {
        return getShieldData(player);
    }

    public static void syncShieldToClient(ServerPlayer player, ShieldData data) {
        if (syncHandler != null) {
            syncHandler.sync(player, data.getShield(), data.getMaxShield(), data.getDisplayTimer());
        }
    }
}
