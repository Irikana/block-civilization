package com.blockcivilization.neoforge.client;

import com.blockcivilization.damage.DamageDisplayData;
import com.blockcivilization.damage.DamageDisplayData.DamageRecord;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@EventBusSubscriber(value = Dist.CLIENT)
public class NeoForgeDamageRenderer {
    private static final int DISPLAY_OFFSET_X = 25;
    private static final int DISPLAY_OFFSET_Y = 10;
    private static final int LINE_HEIGHT = 12;
    private static final int HEART_SIZE = 9;
    
    private static final Identifier HEART_CONTAINER = Identifier.fromNamespaceAndPath("block_civilization", "textures/gui/sprites/hud/heart_container.png");
    private static final Identifier HEART = Identifier.fromNamespaceAndPath("block_civilization", "textures/gui/sprites/hud/heart.png");

    @SubscribeEvent
    public static void onRenderGuiPost(RenderGuiLayerEvent.Post event) {
        if (!event.getName().equals(VanillaGuiLayers.CROSSHAIR)) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) {
            return;
        }

        UUID playerId = mc.player.getUUID();
        List<DamageRecord> records = new ArrayList<>(DamageDisplayData.getDamageRecords(playerId));

        if (records.isEmpty()) {
            return;
        }

        int screenWidth = mc.getWindow().getGuiScaledWidth();
        int screenHeight = mc.getWindow().getGuiScaledHeight();
        int centerX = screenWidth / 2;
        int centerY = screenHeight / 2;

        Font font = mc.font;
        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(false);

        for (int i = 0; i < records.size(); i++) {
            DamageRecord record = records.get(i);
            DamageDisplayData.updateAnimation(record, partialTick);

            if (record.alpha <= 0) continue;

            int x = centerX + DISPLAY_OFFSET_X;
            int y = centerY + DISPLAY_OFFSET_Y + i * LINE_HEIGHT + (int) record.offsetY;

            renderDamageEntry(event.getGuiGraphics(), font, record, x, y);
        }

        DamageDisplayData.tickDown(playerId);
    }

    private static void renderDamageEntry(GuiGraphicsExtractor guiGraphics, Font font, DamageRecord record, int x, int y) {
        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, HEART_CONTAINER, x, y, 0, 0, HEART_SIZE, HEART_SIZE, HEART_SIZE, HEART_SIZE);
        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, HEART, x, y, 0, 0, HEART_SIZE, HEART_SIZE, HEART_SIZE, HEART_SIZE);

        String damageText = formatDamage(record.damage);
        int color = getColor(record.isCritical, record.alpha);
        
        guiGraphics.text(font, Component.literal(damageText), x + HEART_SIZE + 2, y + 1, color, true);
    }

    private static String formatDamage(float damage) {
        if (damage >= 10.0f) {
            return String.format("%.0f", damage);
        } else {
            return String.format("%.1f", damage);
        }
    }

    private static int getColor(boolean isCritical, int alpha) {
        int a = Math.min(255, Math.max(0, alpha));
        if (isCritical) {
            return (a << 24) | 0xFFFF55;
        } else {
            return (a << 24) | 0xFFFFFF;
        }
    }
}
