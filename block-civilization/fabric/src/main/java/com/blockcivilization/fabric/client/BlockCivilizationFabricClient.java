package com.blockcivilization.fabric.client;

import com.blockcivilization.fabric.client.hud.BiomeDisplayRenderer;
import com.blockcivilization.fabric.client.hud.CompassRenderer;
import com.blockcivilization.fabric.client.hud.DebugHUDRenderer;
import com.blockcivilization.fabric.client.hud.MinesiaHUDRenderer;
import com.blockcivilization.fabric.client.hud.VerticalHotbarRenderer;
import com.blockcivilization.fabric.network.FabricNetworkHandler;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.resources.Identifier;

public class BlockCivilizationFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        FabricKeybindRegistry.register();

        HudElementRegistry.addLast(
            Identifier.fromNamespaceAndPath("block_civilization", "damage_display"),
            (context, tickCounter) -> DamageDisplayRenderer.render(context, tickCounter)
        );
        
        HudElementRegistry.addLast(
            Identifier.fromNamespaceAndPath("block_civilization", "stamina_bar"),
            (context, tickCounter) -> StaminaBarRenderer.render(context, tickCounter)
        );

        HudElementRegistry.addLast(
            Identifier.fromNamespaceAndPath("block_civilization", "compass"),
            (context, tickCounter) -> CompassRenderer.render(context, tickCounter)
        );
        
        HudElementRegistry.addLast(
            Identifier.fromNamespaceAndPath("block_civilization", "minesia_hud"),
            (context, tickCounter) -> MinesiaHUDRenderer.render(context, tickCounter)
        );
        
        HudElementRegistry.addLast(
            Identifier.fromNamespaceAndPath("block_civilization", "biome_display"),
            (context, tickCounter) -> BiomeDisplayRenderer.render(context, tickCounter)
        );

        HudElementRegistry.addLast(
            Identifier.fromNamespaceAndPath("block_civilization", "debug_hud"),
            (context, tickCounter) -> DebugHUDRenderer.render(context, tickCounter)
        );

        HudElementRegistry.addLast(
            Identifier.fromNamespaceAndPath("block_civilization", "vertical_hotbar"),
            (context, tickCounter) -> VerticalHotbarRenderer.render(context, tickCounter)
        );
        
        FabricNetworkHandler.registerClient();
    }
}
