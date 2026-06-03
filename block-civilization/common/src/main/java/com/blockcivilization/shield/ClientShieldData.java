package com.blockcivilization.shield;

public class ClientShieldData {
    private static float shield = 0;
    private static float maxShield = 0;
    private static int displayTimer = 0;

    public static void set(float shield, float maxShield, int displayTimer) {
        ClientShieldData.shield = shield;
        ClientShieldData.maxShield = maxShield;
        ClientShieldData.displayTimer = displayTimer;
    }

    public static float getShield() {
        return shield;
    }

    public static float getMaxShield() {
        return maxShield;
    }

    public static float getShieldRatio() {
        return maxShield > 0 ? shield / maxShield : 0;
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
        return displayTimer > 0 || shield < maxShield;
    }
}
