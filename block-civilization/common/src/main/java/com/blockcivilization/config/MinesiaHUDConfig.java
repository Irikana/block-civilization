package com.blockcivilization.config;

public class MinesiaHUDConfig {
    private static boolean enabled = true;
    private static boolean debugEnabled = false;
    private static float opacity = 1.0F;
    private static float scale = 1.0F;
    private static int hotbarMode = 1;
    private static int shieldRegenDelay = 100;
    private static String selectedProfile = "";

    public static final int HOTBAR_MODE_FIXED = 0;
    public static final int HOTBAR_MODE_ON_DEMAND = 1;

    public static final int SHIELD_BAR_DISPLAY_TIME = 60;
    public static final int OXYGEN_BAR_DISPLAY_TIME = 60;

    public static final float SHIELD_REGEN_RATE = 0.1F;
    public static final int DEFAULT_SHIELD_REGEN_DELAY = 100;

    public static boolean isEnabled() {
        return enabled;
    }

    public static void setEnabled(boolean value) {
        enabled = value;
    }

    public static boolean isDebugEnabled() {
        return debugEnabled;
    }

    public static void setDebugEnabled(boolean value) {
        debugEnabled = value;
    }

    public static float getOpacity() {
        return opacity;
    }

    public static void setOpacity(float value) {
        opacity = Mth.clamp(value, 0.1F, 1.0F);
    }

    public static float getScale() {
        return scale;
    }

    public static void setScale(float value) {
        scale = Mth.clamp(value, 0.5F, 2.0F);
    }

    public static int getHotbarMode() {
        return hotbarMode;
    }

    public static void setHotbarMode(int value) {
        if (value == HOTBAR_MODE_FIXED || value == HOTBAR_MODE_ON_DEMAND) {
            hotbarMode = value;
        }
    }

    public static boolean isHotbarFixed() {
        return hotbarMode == HOTBAR_MODE_FIXED;
    }

    public static int getShieldRegenDelay() {
        return shieldRegenDelay;
    }

    public static void setShieldRegenDelay(int value) {
        shieldRegenDelay = Mth.clamp(value, 0, 6000);
    }

    public static String getSelectedProfile() {
        return selectedProfile;
    }

    public static void setSelectedProfile(String value) {
        selectedProfile = value != null ? value : "";
    }

    private static class Mth {
        static float clamp(float value, float min, float max) {
            return value < min ? min : (value > max ? max : value);
        }

        static int clamp(int value, int min, int max) {
            return value < min ? min : (value > max ? max : value);
        }
    }
}
