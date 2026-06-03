package com.blockcivilization.minesia;

import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class MinesiaManager {
    private static final Map<UUID, MinesiaData> playerMinesiaMap = new HashMap<>();
    private static final Identifier HEALTH_BONUS_ID = 
        Identifier.fromNamespaceAndPath("block_civilization", "minesia_health_bonus");
    
    private static final int SYNC_INTERVAL = 20;
    private static MinesiaSyncHandler syncHandler;
    
    private static final float BIOME_EXPERIENCE_BASE = 10.0f;
    
    public static void setSyncHandler(MinesiaSyncHandler handler) {
        syncHandler = handler;
    }
    
    public static MinesiaData getMinesiaData(ServerPlayer player) {
        return playerMinesiaMap.computeIfAbsent(player.getUUID(), uuid -> new MinesiaData());
    }
    
    public static void removePlayer(ServerPlayer player) {
        playerMinesiaMap.remove(player.getUUID());
    }
    
    public static void onPlayerTick(ServerPlayer player) {
        if (player.isCreative() || player.isSpectator()) {
            return;
        }
        
        MinesiaData data = getMinesiaData(player);
        
        data.incrementSyncCounter();
        if (data.shouldSync()) {
            data.resetSyncCounter();
            syncMinesiaToClient(player, data);
        }
    }
    
    public static void onBiomeVisit(ServerPlayer player, Identifier biomeId) {
        MinesiaData data = getMinesiaData(player);
        
        if (data.visitBiome(biomeId)) {
            float experience = BIOME_EXPERIENCE_BASE;
            data.addExperience(experience);
            
            checkHealthBonus(player, data);
            syncMinesiaToClient(player, data);
        }
    }
    
    public static void addExperience(ServerPlayer player, float amount) {
        MinesiaData data = getMinesiaData(player);
        data.addExperience(amount);
        
        checkHealthBonus(player, data);
        syncMinesiaToClient(player, data);
    }
    
    public static void setExperience(ServerPlayer player, float amount) {
        MinesiaData data = getMinesiaData(player);
        data.setExperience(amount);
        
        checkHealthBonus(player, data);
        syncMinesiaToClient(player, data);
    }
    
    public static void onVanillaExperienceGain(ServerPlayer player, int amount) {
        if (player.isCreative() || player.isSpectator()) {
            return;
        }
        addExperience(player, (float) amount);
    }
    
    private static void checkHealthBonus(ServerPlayer player, MinesiaData data) {
        AttributeInstance healthAttribute = player.getAttribute(Attributes.MAX_HEALTH);
        if (healthAttribute == null) return;
        
        int healthBonusCount = data.getHealthBonusCount();
        double healthBonus = healthBonusCount * 4.0;
        
        AttributeModifier existingModifier = healthAttribute.getModifier(HEALTH_BONUS_ID);
        if (existingModifier != null) {
            if (existingModifier.amount() != healthBonus) {
                healthAttribute.removeModifier(HEALTH_BONUS_ID);
            } else {
                return;
            }
        }
        
        if (healthBonus > 0) {
            AttributeModifier healthModifier = new AttributeModifier(
                HEALTH_BONUS_ID,
                healthBonus,
                AttributeModifier.Operation.ADD_VALUE
            );
            healthAttribute.addPermanentModifier(healthModifier);
        }
    }
    
    public static void onPlayerRespawn(ServerPlayer player) {
        MinesiaData data = getMinesiaData(player);
        checkHealthBonus(player, data);
        syncMinesiaToClient(player, data);
    }
    
    public static void onPlayerLogout(ServerPlayer player) {
    }
    
    public static void loadPlayerData(ServerPlayer player, MinesiaData data) {
        playerMinesiaMap.put(player.getUUID(), data);
        checkHealthBonus(player, data);
    }
    
    public static MinesiaData savePlayerData(ServerPlayer player) {
        return getMinesiaData(player);
    }
    
    public static void syncMinesiaToClient(ServerPlayer player, MinesiaData data) {
        if (syncHandler != null) {
            syncHandler.sync(player, data.getLevel(), data.getExperience(), data.getExperienceToNextLevel());
        }
    }
}
