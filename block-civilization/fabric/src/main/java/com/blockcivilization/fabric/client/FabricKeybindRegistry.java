package com.blockcivilization.fabric.client;

import com.blockcivilization.config.MinesiaHUDKeybinds;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class FabricKeybindRegistry {
    private static KeyMapping toggleHudKey;
    private static KeyMapping toggleDebugKey;
    private static KeyMapping.Category modCategory;

    public static void register() {
        modCategory = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath("block_civilization", "main")
        );

        toggleHudKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            MinesiaHUDKeybinds.TOGGLE_HUD_KEY,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_F10,
            modCategory
        ));

        toggleDebugKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            MinesiaHUDKeybinds.TOGGLE_DEBUG_KEY,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_F12,
            modCategory
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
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
        });
    }
}
