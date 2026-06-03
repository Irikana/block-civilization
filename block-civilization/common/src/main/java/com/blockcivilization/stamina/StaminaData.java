package com.blockcivilization.stamina;

import com.blockcivilization.config.StaminaConfig;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

public class StaminaData {
    private float stamina;
    private float maxStamina;
    private float maxStaminaBonus;
    private int regenCooldown;
    private int displayTimer;
    private boolean wasExhausted;
    private int syncCounter;
    private float lastSyncedStamina;
    private int lastFoodLevel;
    
    public StaminaData() {
        this.stamina = StaminaConfig.DEFAULT_STAMINA;
        this.maxStamina = StaminaConfig.DEFAULT_MAX_STAMINA;
        this.maxStaminaBonus = 0;
        this.regenCooldown = 0;
        this.displayTimer = 0;
        this.wasExhausted = false;
        this.syncCounter = 0;
        this.lastSyncedStamina = this.stamina;
        this.lastFoodLevel = 20;
    }
    
    public float getStamina() {
        return stamina;
    }
    
    public void setStamina(float value) {
        this.stamina = Math.max(0, Math.min(value, getMaxStamina()));
    }
    
    public float getMaxStamina() {
        return maxStamina + maxStaminaBonus;
    }
    
    public float getBaseMaxStamina() {
        return maxStamina;
    }
    
    public float getMaxStaminaBonus() {
        return maxStaminaBonus;
    }
    
    public void setMaxStaminaBonus(float bonus) {
        this.maxStaminaBonus = Math.max(0, bonus);
        if (this.stamina > getMaxStamina()) {
            this.stamina = getMaxStamina();
        }
    }
    
    public void setMaxStamina(float value) {
        this.maxStamina = value;
        if (this.stamina > getMaxStamina()) {
            this.stamina = getMaxStamina();
        }
    }
    
    public float getStaminaRatio() {
        return maxStamina > 0 ? stamina / maxStamina : 0;
    }
    
    public boolean consumeStamina(float amount) {
        if (stamina >= amount) {
            stamina -= amount;
            regenCooldown = StaminaConfig.getRegenDelay();
            showBar();
            return true;
        }
        return false;
    }
    
    public void forceConsumeStamina(float amount) {
        stamina = Math.max(0, stamina - amount);
        regenCooldown = StaminaConfig.getRegenDelay();
        showBar();
    }
    
    public boolean canConsume(float amount) {
        return stamina >= amount;
    }
    
    public void regenStamina(float amount) {
        stamina = Math.min(stamina + amount, getMaxStamina());
    }
    
    public void tickRegen() {
        if (regenCooldown > 0) {
            regenCooldown--;
        }
        
        if (displayTimer > 0) {
            displayTimer--;
        }
    }
    
    public boolean shouldRegen() {
        return regenCooldown <= 0 && stamina < getMaxStamina();
    }
    
    public int getRegenCooldown() {
        return regenCooldown;
    }
    
    public void decreaseRegenCooldown(int amount) {
        regenCooldown = Math.max(0, regenCooldown - amount);
    }
    
    public void showBar() {
        displayTimer = (int) (StaminaConfig.STAMINA_BAR_DISPLAY_TIME);
    }
    
    public boolean shouldDisplayBar() {
        return displayTimer > 0 || stamina < getMaxStamina();
    }
    
    public int getDisplayTimer() {
        return displayTimer;
    }
    
    public boolean isExhausted() {
        return stamina <= 0;
    }
    
    public boolean isInExhaustedRecovery() {
        return wasExhausted && stamina < getMaxStamina() * 0.5F;
    }
    
    public void clearExhaustedState() {
        wasExhausted = false;
    }
    
    public void setWasExhausted(boolean value) {
        this.wasExhausted = value;
    }
    
    public boolean wasExhausted() {
        return wasExhausted;
    }
    
    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putFloat("Stamina", stamina);
        tag.putFloat("MaxStamina", maxStamina);
        tag.putInt("RegenCooldown", regenCooldown);
        return tag;
    }
    
    public void load(CompoundTag tag) {
        this.stamina = tag.getFloat("Stamina").orElse((float) StaminaConfig.DEFAULT_STAMINA);
        this.maxStamina = tag.getFloat("MaxStamina").orElse((float) StaminaConfig.DEFAULT_MAX_STAMINA);
        this.regenCooldown = tag.getInt("RegenCooldown").orElse(0);
        if (this.maxStamina <= 0) {
            this.maxStamina = StaminaConfig.DEFAULT_MAX_STAMINA;
        }
    }
    
    public void syncFromConfig() {
        this.maxStamina = StaminaConfig.getMaxStamina();
    }
    
    public void incrementSyncCounter() {
        syncCounter++;
    }
    
    public void resetSyncCounter() {
        syncCounter = 0;
        lastSyncedStamina = stamina;
    }
    
    public boolean shouldSync() {
        return syncCounter >= 5 || Math.abs(stamina - lastSyncedStamina) >= 1.0F;
    }
    
    public int getLastFoodLevel() {
        return lastFoodLevel;
    }
    
    public void setLastFoodLevel(int foodLevel) {
        this.lastFoodLevel = foodLevel;
    }
}
