package com.blockcivilization.config;

public class DamageDisplayConfig {
    public static final int DISPLAY_DURATION_TICKS = 40;
    public static final int MAX_RECORDS = 5;
    public static final int DISPLAY_OFFSET_X = 25;
    public static final int DISPLAY_OFFSET_Y = 10;
    public static final int HEART_SIZE = 9;
    public static final int LINE_HEIGHT = 12;
    
    public static final int NORMAL_HEART_U = 52;
    public static final int CRITICAL_HEART_U = 36;
    public static final int HEART_V = 0;
    
    public static final int NORMAL_COLOR = 0xFFFFFF;
    public static final int CRITICAL_COLOR = 0xFFFF55;
    
    public static final float INITIAL_SCALE = 1.5f;
    public static final float BOUNCE_SCALE = 0.5f;
    public static final float FINAL_SCALE = 1.2f;
    
    public static final float CRITICAL_MULTIPLIER = 1.5f;
    
    private static boolean enabled = true;
    private static boolean showHeart = true;
    private static boolean showAnimation = true;

    public static boolean isEnabled() {
        return enabled;
    }

    public static void setEnabled(boolean enabled) {
        DamageDisplayConfig.enabled = enabled;
    }

    public static boolean isShowHeart() {
        return showHeart;
    }

    public static void setShowHeart(boolean showHeart) {
        DamageDisplayConfig.showHeart = showHeart;
    }

    public static boolean isShowAnimation() {
        return showAnimation;
    }

    public static void setShowAnimation(boolean showAnimation) {
        DamageDisplayConfig.showAnimation = showAnimation;
    }
}
