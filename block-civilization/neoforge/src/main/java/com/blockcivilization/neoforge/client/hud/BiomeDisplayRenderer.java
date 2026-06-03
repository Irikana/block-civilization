package com.blockcivilization.neoforge.client.hud;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BiomeDisplayRenderer {
    private static String currentBiomeKey = "";
    private static int displayTimer = 0;
    private static final int DISPLAY_DURATION = 200;
    private static final int COOLDOWN_TICKS = 40;

    private static float animationProgress = 0.0f;
    private static final float ANIMATION_SPEED = 0.15f;
    private static int cooldownTimer = 0;

    public static void showBiome(String biomeKey) {
        if (cooldownTimer > 0 && biomeKey.equals(currentBiomeKey)) {
            return;
        }
        currentBiomeKey = biomeKey;
        displayTimer = DISPLAY_DURATION;
        animationProgress = 0.0f;
        cooldownTimer = COOLDOWN_TICKS;
    }

    public static void render(net.minecraft.client.gui.GuiGraphicsExtractor guiGraphics, net.minecraft.client.DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.options.hideGui) {
            return;
        }

        if (displayTimer <= 0 || currentBiomeKey.isEmpty()) {
            return;
        }

        displayTimer--;
        if (cooldownTimer > 0) cooldownTimer--;

        if (animationProgress < 1.0f) {
            animationProgress = Math.min(1.0f, animationProgress + ANIMATION_SPEED);
        }

        Component biomeName = Component.translatable(currentBiomeKey);
        int screenWidth = guiGraphics.guiWidth();
        int screenHeight = guiGraphics.guiHeight();

        int textWidth = minecraft.font.width(biomeName);
        int textHeight = 10;

        int x = screenWidth - textWidth - 20;
        int y = screenHeight - textHeight - 20;

        float fadeIn = animationProgress;
        float fadeOut = displayTimer < 30 ? displayTimer / 30.0f : 1.0f;
        float alpha = fadeIn * fadeOut;

        int alphaInt = (int) (alpha * 255);
        int textColor = (alphaInt << 24) | 0xFFFFFF;

        int bgAlpha = (int) (alpha * 128);
        int bgColor = (bgAlpha << 24);

        int padding = 5;
        guiGraphics.fill(
            x - padding,
            y - padding,
            x + textWidth + padding,
            y + textHeight + padding,
            bgColor
        );

        guiGraphics.text(minecraft.font, biomeName, x, y, textColor, true);
    }
}
