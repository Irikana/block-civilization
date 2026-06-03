package com.blockcivilization.stamina;

import com.blockcivilization.config.StaminaConfig;
import com.blockcivilization.config.WeaponConfig;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.Identifier;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class StaminaManager {
    private static final Map<UUID, StaminaData> playerStaminaMap = new HashMap<>();
    private static final Identifier EXHAUSTION_SLOWNESS_ID = 
        Identifier.fromNamespaceAndPath("block_civilization", "exhaustion_slowness");
    
    private static final int SYNC_INTERVAL = 5;
    private static StaminaSyncHandler syncHandler;
    
    private static boolean shouldSkipStamina(ServerPlayer player) {
        return player.isCreative() || player.isSpectator();
    }
    
    public static void setSyncHandler(StaminaSyncHandler handler) {
        syncHandler = handler;
    }
    
    public static StaminaData getStaminaData(ServerPlayer player) {
        return playerStaminaMap.computeIfAbsent(player.getUUID(), uuid -> {
            StaminaData data = new StaminaData();
            data.syncFromConfig();
            return data;
        });
    }
    
    public static void removePlayer(ServerPlayer player) {
        playerStaminaMap.remove(player.getUUID());
        removeExhaustionEffect(player);
    }
    
    public static void onPlayerTick(ServerPlayer player) {
        if (shouldSkipStamina(player)) {
            return;
        }
        
        StaminaData data = getStaminaData(player);
        
        handleMovement(player, data);
        
        handleFoodChange(player, data);
        
        boolean isMoving = player.isSprinting() 
                        || player.isSwimming()
                        || player.getDeltaMovement().horizontalDistanceSqr() > 0.01;
        
        data.tickRegen();
        
        if (data.shouldRegen()) {
            float regenRate = StaminaConfig.getRegenRate();
            
            if (data.wasExhausted()) {
                regenRate *= StaminaConfig.EXHAUSTED_REGEN_MULTIPLIER;
            }
            
            if (player.getFoodData().getFoodLevel() >= 20) {
                regenRate *= StaminaConfig.FULL_HUNGER_REGEN_MULTIPLIER;
            }
            
            if (!isMoving) {
                regenRate *= StaminaConfig.IDLE_REGEN_MULTIPLIER;
            }
            
            data.regenStamina(regenRate);
        }
        
        updateExhaustionEffects(player, data);
        
        if (data.getStamina() > 0 && data.wasExhausted()) {
            if (data.getStamina() >= data.getMaxStamina() * 0.5F) {
                data.clearExhaustedState();
            }
        }
        
        data.incrementSyncCounter();
        if (data.shouldSync()) {
            data.resetSyncCounter();
            syncStaminaToClient(player, data);
        }
    }
    
    private static void handleFoodChange(ServerPlayer player, StaminaData data) {
        int currentFoodLevel = player.getFoodData().getFoodLevel();
        int lastFoodLevel = data.getLastFoodLevel();
        
        if (currentFoodLevel > lastFoodLevel) {
            int foodGained = currentFoodLevel - lastFoodLevel;
            float staminaToRestore = foodGained * StaminaConfig.STAMINA_PER_HUNGER;
            data.regenStamina(staminaToRestore);
            data.showBar();
        }
        
        data.setLastFoodLevel(currentFoodLevel);
    }
    
    private static void handleMovement(ServerPlayer player, StaminaData data) {
        boolean isSprinting = player.isSprinting();
        boolean isSwimming = player.isSwimming();
        
        if (isSprinting) {
            float cost = StaminaConfig.getSprintCost();
            data.forceConsumeStamina(cost);
            if (data.isExhausted()) {
                player.setSprinting(false);
                data.setWasExhausted(true);
            }
            syncStaminaToClient(player, data);
        }
        
        if (isSwimming) {
            float cost = StaminaConfig.getSwimCost();
            data.forceConsumeStamina(cost);
            if (data.isExhausted()) {
                data.setWasExhausted(true);
            }
            syncStaminaToClient(player, data);
        }
    }
    
    public static boolean onPlayerJump(ServerPlayer player) {
        if (shouldSkipStamina(player)) {
            return true;
        }
        
        StaminaData data = getStaminaData(player);
        float jumpCost = StaminaConfig.getJumpCost();
        
        if (data.getStamina() <= 0 || player.getFoodData().getFoodLevel() <= 0) {
            if (StaminaConfig.PREVENT_JUMP_WHEN_EXHAUSTED) {
                return false;
            }
        }
        
        data.forceConsumeStamina(jumpCost);
        syncStaminaToClient(player, data);
        return true;
    }
    
    public static boolean onPlayerAttack(ServerPlayer player, ItemStack weapon) {
        if (shouldSkipStamina(player)) {
            return true;
        }
        
        StaminaData data = getStaminaData(player);
        float staminaCost = getWeaponStaminaCost(weapon);
        
        if (data.canConsume(staminaCost)) {
            data.consumeStamina(staminaCost);
            data.showBar();
            syncStaminaToClient(player, data);
            return true;
        }
        return false;
    }
    
    public static void onPlayerEat(ServerPlayer player, int hungerRestored) {
        if (shouldSkipStamina(player)) {
            return;
        }
        
        StaminaData data = getStaminaData(player);
        float staminaToRestore = hungerRestored * StaminaConfig.STAMINA_PER_HUNGER;
        data.regenStamina(staminaToRestore);
        data.showBar();
        syncStaminaToClient(player, data);
    }
    
    public static float getWeaponStaminaCost(ItemStack weapon) {
        if (weapon.isEmpty()) {
            return 2.0F;
        }
        
        String itemId = weapon.getItem().getDescriptionId();
        String weaponName = itemId.replace("item.block_civilization.", "");
        
        WeaponConfig.WeaponStats stats = WeaponConfig.getStats(weaponName);
        if (stats != null) {
            return stats.staminaCost;
        }
        
        if (itemId.contains("dagger")) {
            return 1.0F;
        } else if (itemId.contains("scythe")) {
            return 4.0F;
        } else if (itemId.contains("sword")) {
            return 2.0F;
        }
        
        return 2.0F;
    }
    
    public static void updateExhaustionEffects(ServerPlayer player, StaminaData data) {
        if (!StaminaConfig.ENABLE_STAMINA_EFFECTS) {
            return;
        }
        
        AttributeInstance speedAttribute = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speedAttribute == null) return;
        
        if (data.isExhausted()) {
            if (!data.wasExhausted()) {
                data.setWasExhausted(true);
            }
            
            AttributeModifier exhaustionModifier = new AttributeModifier(
                EXHAUSTION_SLOWNESS_ID,
                -StaminaConfig.SLOWNESS_WHEN_EXHAUSTED,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
            );
            
            if (speedAttribute.getModifier(EXHAUSTION_SLOWNESS_ID) == null) {
                speedAttribute.addPermanentModifier(exhaustionModifier);
            }
        } else {
            removeExhaustionEffect(player);
        }
    }
    
    public static void removeExhaustionEffect(ServerPlayer player) {
        AttributeInstance speedAttribute = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speedAttribute != null) {
            speedAttribute.removeModifier(EXHAUSTION_SLOWNESS_ID);
        }
    }
    
    public static void onPlayerRespawn(ServerPlayer player) {
        StaminaData data = getStaminaData(player);
        data.setStamina(data.getMaxStamina());
        data.syncFromConfig();
        syncStaminaToClient(player, data);
    }
    
    public static void onPlayerLogout(ServerPlayer player) {
    }
    
    public static void loadPlayerData(ServerPlayer player, StaminaData data) {
        playerStaminaMap.put(player.getUUID(), data);
    }
    
    public static StaminaData savePlayerData(ServerPlayer player) {
        return getStaminaData(player);
    }
    
    public static void syncStaminaToClient(ServerPlayer player, StaminaData data) {
        if (syncHandler != null) {
            syncHandler.sync(player, data.getStamina(), data.getMaxStamina(), data.getDisplayTimer());
        }
    }
}
