package com.blockcivilization.minesia;

public class ClientMinesiaData {
    private static int level = 1;
    private static float experience = 0;
    private static float experienceToNextLevel = 100;
    
    public static void setLevel(int lvl) {
        level = lvl;
    }
    
    public static int getLevel() {
        return level;
    }
    
    public static void setExperience(float exp) {
        experience = exp;
    }
    
    public static float getExperience() {
        return experience;
    }
    
    public static void setExperienceToNextLevel(float expToNext) {
        experienceToNextLevel = expToNext;
    }
    
    public static float getExperienceToNextLevel() {
        return experienceToNextLevel;
    }
    
    public static float getExperienceProgress() {
        return experienceToNextLevel > 0 ? experience / experienceToNextLevel : 0;
    }
}
