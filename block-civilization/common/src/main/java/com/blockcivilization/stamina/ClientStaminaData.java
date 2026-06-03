package com.blockcivilization.stamina;

public class ClientStaminaData {
    private static float stamina = 100.0F;
    private static float maxStamina = 100.0F;
    private static int displayTimer = 0;
    private static boolean wasExhausted = false;
    
    public static void set(float stamina, float maxStamina, int displayTimer) {
        ClientStaminaData.stamina = stamina;
        ClientStaminaData.maxStamina = maxStamina;
        ClientStaminaData.displayTimer = displayTimer;
        
        if (stamina <= 0) {
            wasExhausted = true;
        } else if (stamina >= maxStamina * 0.5F) {
            wasExhausted = false;
        }
    }
    
    public static float getStamina() {
        return stamina;
    }
    
    public static float getMaxStamina() {
        return maxStamina;
    }
    
    public static float getStaminaRatio() {
        return maxStamina > 0 ? stamina / maxStamina : 0;
    }
    
    public static int getDisplayTimer() {
        return displayTimer;
    }
    
    public static void tickDisplayTimer() {
        if (displayTimer > 0) {
            displayTimer--;
        }
    }
    
    public static boolean shouldDisplayBar() {
        return displayTimer > 0 || stamina < maxStamina;
    }
    
    public static boolean isExhausted() {
        return stamina <= 0;
    }
    
    public static boolean wasExhausted() {
        return wasExhausted;
    }
    
    public static boolean isInExhaustedRecovery() {
        return wasExhausted && stamina < maxStamina * 0.5F;
    }
}
