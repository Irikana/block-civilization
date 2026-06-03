package com.blockcivilization.config;

public class StaminaConfig {
    public static final int DEFAULT_MAX_STAMINA = 100;
    public static final int DEFAULT_STAMINA = 100;
    
    public static final float WALK_STAMINA_COST = 0.0F;
    public static final float SPRINT_STAMINA_COST_PER_TICK = 0.5F;
    public static final float JUMP_STAMINA_COST = 5.0F;
    public static final float SWIM_STAMINA_COST_PER_TICK = 0.25F;
    
    public static final float BASE_STAMINA_REGEN_PER_TICK = 0.5F;
    public static final int REGEN_DELAY_TICKS = 40;
    public static final float EXHAUSTED_REGEN_MULTIPLIER = 0.5F;
    
    public static final float STAMINA_PER_HUNGER = 20.0F;
    public static final float FULL_HUNGER_REGEN_MULTIPLIER = 2.0F;
    public static final float IDLE_REGEN_MULTIPLIER = 2.0F;
    
    public static final float STAMINA_BAR_DISPLAY_TIME = 60;
    
    public static final boolean ENABLE_STAMINA_EFFECTS = true;
    public static final float SLOWNESS_WHEN_EXHAUSTED = 0.3F;
    public static final boolean PREVENT_SPRINT_WHEN_EXHAUSTED = true;
    public static final boolean PREVENT_JUMP_WHEN_EXHAUSTED = true;
    
    public static final int STAMINA_BAR_WIDTH = 100;
    public static final int STAMINA_BAR_HEIGHT = 5;
    public static final int STAMINA_BAR_X_OFFSET = 0;
    public static final int STAMINA_BAR_Y_OFFSET = 60;
    
    private static int maxStamina = DEFAULT_MAX_STAMINA;
    private static float sprintCost = SPRINT_STAMINA_COST_PER_TICK;
    private static float jumpCost = JUMP_STAMINA_COST;
    private static float swimCost = SWIM_STAMINA_COST_PER_TICK;
    private static float regenRate = BASE_STAMINA_REGEN_PER_TICK;
    private static int regenDelay = REGEN_DELAY_TICKS;
    
    public static int getMaxStamina() {
        return maxStamina;
    }
    
    public static void setMaxStamina(int value) {
        maxStamina = value;
    }
    
    public static float getSprintCost() {
        return sprintCost;
    }
    
    public static void setSprintCost(float value) {
        sprintCost = value;
    }
    
    public static float getJumpCost() {
        return jumpCost;
    }
    
    public static void setJumpCost(float value) {
        jumpCost = value;
    }
    
    public static float getSwimCost() {
        return swimCost;
    }
    
    public static void setSwimCost(float value) {
        swimCost = value;
    }
    
    public static float getRegenRate() {
        return regenRate;
    }
    
    public static void setRegenRate(float value) {
        regenRate = value;
    }
    
    public static int getRegenDelay() {
        return regenDelay;
    }
    
    public static void setRegenDelay(int value) {
        regenDelay = value;
    }
}
