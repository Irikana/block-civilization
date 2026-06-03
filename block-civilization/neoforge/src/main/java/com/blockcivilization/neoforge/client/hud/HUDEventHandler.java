package com.blockcivilization.neoforge.client.hud;

import com.blockcivilization.config.MinesiaHUDConfig;
import com.blockcivilization.neoforge.client.StaminaBarRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

@EventBusSubscriber(value = Dist.CLIENT, modid = "block_civilization")
public class HUDEventHandler {

    @SubscribeEvent
    public static void onPreRenderPlayerHealth(RenderGuiLayerEvent.Pre event) {
        if (MinesiaHUDConfig.isEnabled() && event.getName().equals(VanillaGuiLayers.PLAYER_HEALTH)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onPreRenderFoodLevel(RenderGuiLayerEvent.Pre event) {
        if (MinesiaHUDConfig.isEnabled() && event.getName().equals(VanillaGuiLayers.FOOD_LEVEL)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onPreRenderAirLevel(RenderGuiLayerEvent.Pre event) {
        if (MinesiaHUDConfig.isEnabled() && event.getName().equals(VanillaGuiLayers.AIR_LEVEL)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onPreRenderArmorLevel(RenderGuiLayerEvent.Pre event) {
        if (MinesiaHUDConfig.isEnabled() && event.getName().equals(VanillaGuiLayers.ARMOR_LEVEL)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onPreRenderHotbar(RenderGuiLayerEvent.Pre event) {
        if (MinesiaHUDConfig.isEnabled() && event.getName().equals(VanillaGuiLayers.HOTBAR)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onPreRenderExperienceLevel(RenderGuiLayerEvent.Pre event) {
        if (MinesiaHUDConfig.isEnabled() && event.getName().equals(VanillaGuiLayers.EXPERIENCE_LEVEL)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onPreRenderContextualInfoBarBackground(RenderGuiLayerEvent.Pre event) {
        if (MinesiaHUDConfig.isEnabled() && event.getName().equals(VanillaGuiLayers.CONTEXTUAL_INFO_BAR_BACKGROUND)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onPreRenderContextualInfoBar(RenderGuiLayerEvent.Pre event) {
        if (MinesiaHUDConfig.isEnabled() && event.getName().equals(VanillaGuiLayers.CONTEXTUAL_INFO_BAR)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onPostRenderCrosshair(RenderGuiLayerEvent.Post event) {
        if (event.getName().equals(VanillaGuiLayers.CROSSHAIR)) {
            StaminaBarRenderer.render(event.getGuiGraphics(), event.getPartialTick());
            CompassRenderer.render(event.getGuiGraphics(), event.getPartialTick());
            MinesiaHUDRenderer.render(event.getGuiGraphics(), event.getPartialTick());
            VerticalHotbarRenderer.render(event.getGuiGraphics(), event.getPartialTick());
            DebugHUDRenderer.render(event.getGuiGraphics(), event.getPartialTick());
        }
    }

    @SubscribeEvent
    public static void onPostRenderHotbar(RenderGuiLayerEvent.Post event) {
        if (event.getName().equals(VanillaGuiLayers.HOTBAR)) {
            BiomeDisplayRenderer.render(event.getGuiGraphics(), event.getPartialTick());
        }
    }
}
