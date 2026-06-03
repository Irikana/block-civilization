package com.blockcivilization.config;

public class MinesiaHUDKeybinds {
    public static final String TOGGLE_HUD_KEY = "key.block_civilization.toggle_minesia_hud";
    public static final String TOGGLE_DEBUG_KEY = "key.block_civilization.toggle_debug_hud";

    private static boolean lastKeyState = false;
    private static boolean lastDebugKeyState = false;

    public static void onKeyToggle() {
        MinesiaHUDConfig.setEnabled(!MinesiaHUDConfig.isEnabled());
    }

    public static void onDebugKeyToggle() {
        MinesiaHUDConfig.setDebugEnabled(!MinesiaHUDConfig.isDebugEnabled());
    }

    public static void setLastKeyState(boolean state) {
        lastKeyState = state;
    }

    public static boolean getLastKeyState() {
        return lastKeyState;
    }

    public static void setLastDebugKeyState(boolean state) {
        lastDebugKeyState = state;
    }

    public static boolean getLastDebugKeyState() {
        return lastDebugKeyState;
    }
}
