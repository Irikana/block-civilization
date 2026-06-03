package com.blockcivilization.neoforge.client;

import com.blockcivilization.config.MinesiaHUDConfig;
import com.blockcivilization.config.StaminaConfig;
import com.blockcivilization.stamina.ClientStaminaData;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class StaminaBarRenderer {
    private static final Identifier BACKGROUND =
        Identifier.fromNamespaceAndPath("block_civilization", "textures/gui/sprites/hud/stamina_bar_background.png");
    private static final Identifier FILL =
        Identifier.fromNamespaceAndPath("block_civilization", "textures/gui/sprites/hud/stamina_bar_fill.png");
    private static final Identifier EXHAUSTED =
        Identifier.fromNamespaceAndPath("block_civilization", "textures/gui/sprites/hud/stamina_bar_exhausted.png");

    private static final int BAR_WIDTH = 100;
    private static final int BAR_HEIGHT = 5;

    private static int applyOpacity(int color, float opacity) {
        int alpha = (int) (((color >> 24) & 0xFF) * opacity);
        return (alpha << 24) | (color & 0x00FFFFFF);
    }

    public static void render(GuiGraphicsExtractor guiGraphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.options.hideGui) {
            return;
        }

        if (minecraft.player.isCreative() || minecraft.player.isSpectator()) {
            return;
        }

        ClientStaminaData.tickDisplayTimer();

        if (!ClientStaminaData.shouldDisplayBar()) {
            return;
        }

        float staminaRatio = ClientStaminaData.getStaminaRatio();
        boolean isInExhaustedRecovery = ClientStaminaData.isInExhaustedRecovery();
        float opacity = MinesiaHUDConfig.getOpacity();
        int color = applyOpacity(0xFFFFFFFF, opacity);

        int screenWidth = guiGraphics.guiWidth();
        int screenHeight = guiGraphics.guiHeight();

        int x = screenWidth / 2 - BAR_WIDTH / 2 + StaminaConfig.STAMINA_BAR_X_OFFSET;
        int y = screenHeight / 2 + 15 + StaminaConfig.STAMINA_BAR_Y_OFFSET;

        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, x, y, 0, 0, BAR_WIDTH, BAR_HEIGHT, BAR_WIDTH, BAR_HEIGHT, color);

        if (staminaRatio > 0.001F) {
            int fillWidth = (int) (BAR_WIDTH * Mth.clamp(staminaRatio, 0, 1));
            if (fillWidth > 0) {
                guiGraphics.blit(RenderPipelines.GUI_TEXTURED, FILL, x, y, 0, 0, fillWidth, BAR_HEIGHT, BAR_WIDTH, BAR_HEIGHT, color);
            }
        }

        if (isInExhaustedRecovery) {
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, EXHAUSTED, x, y, 0, 0, BAR_WIDTH, BAR_HEIGHT, BAR_WIDTH, BAR_HEIGHT, color);
        }
    }
}
