package com.blockcivilization.neoforge.client;

import com.blockcivilization.config.MinesiaHUDKeybinds;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.lwjgl.glfw.GLFW;

public class NeoForgeKeybindRegistry {
    private static KeyMapping toggleHudKey;
    private static KeyMapping toggleDebugKey;
    private static KeyMapping.Category modCategory;

    public static void register(RegisterKeyMappingsEvent event) {
        modCategory = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath("block_civilization", "main")
        );

        toggleHudKey = new KeyMapping(
            MinesiaHUDKeybinds.TOGGLE_HUD_KEY,
            GLFW.GLFW_KEY_F10,
            modCategory
        );
        event.register(toggleHudKey);

        toggleDebugKey = new KeyMapping(
            MinesiaHUDKeybinds.TOGGLE_DEBUG_KEY,
            GLFW.GLFW_KEY_F12,
            modCategory
        );
        event.register(toggleDebugKey);
    }

    public static void registerClientTick() {
        NeoForge.EVENT_BUS.addListener(NeoForgeKeybindRegistry::onClientTick);
    }

    private static void onClientTick(ClientTickEvent.Post event) {
        boolean isPressed = toggleHudKey.isDown();
        if (isPressed && !MinesiaHUDKeybinds.getLastKeyState()) {
            MinesiaHUDKeybinds.onKeyToggle();
        }
        MinesiaHUDKeybinds.setLastKeyState(isPressed);

        boolean isDebugPressed = toggleDebugKey.isDown();
        if (isDebugPressed && !MinesiaHUDKeybinds.getLastDebugKeyState()) {
            MinesiaHUDKeybinds.onDebugKeyToggle();
        }
        MinesiaHUDKeybinds.setLastDebugKeyState(isDebugPressed);
    }
}
