package com.blockcivilization.minesia;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.resources.Identifier;

import java.util.HashSet;
import java.util.Set;

public class MinesiaData {
    private int level;
    private float experience;
    private float experienceToNextLevel;
    private Set<Identifier> visitedBiomes;
    private int syncCounter;
    private float lastSyncedExperience;
    
    public MinesiaData() {
        this.level = 1;
        this.experience = 0;
        this.experienceToNextLevel = calculateExperienceToNextLevel(this.level);
        this.visitedBiomes = new HashSet<>();
        this.syncCounter = 0;
        this.lastSyncedExperience = 0;
    }
    
    public int getLevel() {
        return level;
    }
    
    public void setLevel(int level) {
        this.level = Math.max(1, level);
        this.experienceToNextLevel = calculateExperienceToNextLevel(this.level);
    }
    
    public float getExperience() {
        return experience;
    }
    
    public void setExperience(float experience) {
        this.experience = Math.max(0, experience);
        checkLevelUp();
    }
    
    public float getExperienceToNextLevel() {
        return experienceToNextLevel;
    }
    
    public float getExperienceProgress() {
        return experienceToNextLevel > 0 ? experience / experienceToNextLevel : 0;
    }
    
    public void addExperience(float amount) {
        this.experience += amount;
        checkLevelUp();
    }
    
    private void checkLevelUp() {
        while (this.experience >= this.experienceToNextLevel && this.level < Integer.MAX_VALUE) {
            this.experience -= this.experienceToNextLevel;
            this.level++;
            this.experienceToNextLevel = calculateExperienceToNextLevel(this.level);
            onLevelUp();
        }
    }
    
    private void onLevelUp() {
    }
    
    private float calculateExperienceToNextLevel(int level) {
        return 100 + (level - 1) * 50;
    }
    
    public boolean shouldGainHealthBonus() {
        return level == 1 || (level > 1 && (level - 1) % 5 == 0);
    }
    
    public int getHealthBonusCount() {
        if (level < 1) return 0;
        return 1 + (level - 1) / 5;
    }
    
    public boolean hasVisitedBiome(Identifier biomeId) {
        return visitedBiomes.contains(biomeId);
    }
    
    public boolean visitBiome(Identifier biomeId) {
        if (!visitedBiomes.contains(biomeId)) {
            visitedBiomes.add(biomeId);
            return true;
        }
        return false;
    }
    
    public Set<Identifier> getVisitedBiomes() {
        return visitedBiomes;
    }
    
    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("Level", level);
        tag.putFloat("Experience", experience);
        tag.putFloat("ExperienceToNextLevel", experienceToNextLevel);
        
        ListTag biomesList = new ListTag();
        for (Identifier biome : visitedBiomes) {
            biomesList.add(StringTag.valueOf(biome.toString()));
        }
        tag.put("VisitedBiomes", biomesList);
        
        return tag;
    }
    
    public void load(CompoundTag tag) {
        this.level = tag.getInt("Level").orElse(1);
        this.experience = tag.getFloat("Experience").orElse(0.0f);
        this.experienceToNextLevel = tag.getFloat("ExperienceToNextLevel").orElse(calculateExperienceToNextLevel(this.level));
        
        this.visitedBiomes.clear();
        ListTag biomesList = tag.getList("VisitedBiomes").orElse(new ListTag());
        for (int i = 0; i < biomesList.size(); i++) {
            String biomeString = biomesList.getString(i).orElse("");
            if (!biomeString.isEmpty()) {
                try {
                    Identifier biomeId = Identifier.parse(biomeString);
                    this.visitedBiomes.add(biomeId);
                } catch (Exception e) {
                }
            }
        }
        
        if (this.level < 1) {
            this.level = 1;
        }
        if (this.experienceToNextLevel <= 0) {
            this.experienceToNextLevel = calculateExperienceToNextLevel(this.level);
        }
    }
    
    public void incrementSyncCounter() {
        syncCounter++;
    }
    
    public void resetSyncCounter() {
        syncCounter = 0;
        lastSyncedExperience = experience;
    }
    
    public boolean shouldSync() {
        return syncCounter >= 20 || Math.abs(experience - lastSyncedExperience) >= 5.0f;
    }
}
