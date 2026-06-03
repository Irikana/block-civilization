package com.blockcivilization.shield;

import com.blockcivilization.config.MinesiaHUDConfig;
import net.minecraft.nbt.CompoundTag;

public class ShieldData {
    private float shield;
    private float maxShield;
    private int regenCooldown;
    private int displayTimer;
    private int syncCounter;
    private float lastSyncedShield;

    public ShieldData(float maxShield) {
        this.maxShield = maxShield;
        this.shield = maxShield;
        this.regenCooldown = 0;
        this.displayTimer = 0;
        this.syncCounter = 0;
        this.lastSyncedShield = this.shield;
    }

    public float getShield() {
        return shield;
    }

    public void setShield(float value) {
        this.shield = Math.max(0, Math.min(value, maxShield));
    }

    public float getMaxShield() {
        return maxShield;
    }

    public void setMaxShield(float value) {
        this.maxShield = value;
        if (this.shield > this.maxShield) {
            this.shield = this.maxShield;
        }
    }

    public float getShieldRatio() {
        return maxShield > 0 ? shield / maxShield : 0;
    }

    public float absorbDamage(float amount) {
        float absorbed = Math.min(shield, amount);
        shield -= absorbed;
        regenCooldown = MinesiaHUDConfig.getShieldRegenDelay();
        showBar();
        return absorbed;
    }

    public void regenShield(float amount) {
        shield = Math.min(shield + amount, maxShield);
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
        return regenCooldown <= 0 && shield < maxShield;
    }

    public void showBar() {
        displayTimer = MinesiaHUDConfig.SHIELD_BAR_DISPLAY_TIME;
    }

    public boolean shouldDisplayBar() {
        return displayTimer > 0 || shield < maxShield;
    }

    public int getDisplayTimer() {
        return displayTimer;
    }

    public int getRegenCooldown() {
        return regenCooldown;
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putFloat("Shield", shield);
        tag.putFloat("MaxShield", maxShield);
        tag.putInt("RegenCooldown", regenCooldown);
        return tag;
    }

    public void load(CompoundTag tag) {
        this.shield = tag.getFloat("Shield").orElse(0.0F);
        this.maxShield = tag.getFloat("MaxShield").orElse(0.0F);
        this.regenCooldown = tag.getInt("RegenCooldown").orElse(0);
        if (this.maxShield <= 0) {
            this.maxShield = 0;
        }
        if (this.shield > this.maxShield) {
            this.shield = this.maxShield;
        }
    }

    public void incrementSyncCounter() {
        syncCounter++;
    }

    public void resetSyncCounter() {
        syncCounter = 0;
        lastSyncedShield = shield;
    }

    public boolean shouldSync() {
        return syncCounter >= 5 || Math.abs(shield - lastSyncedShield) >= 1.0F;
    }
}
