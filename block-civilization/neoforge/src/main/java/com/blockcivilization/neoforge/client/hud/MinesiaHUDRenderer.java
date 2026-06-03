package com.blockcivilization.neoforge.client.hud;

import com.blockcivilization.config.MinesiaHUDConfig;
import com.blockcivilization.config.StaminaConfig;
import com.blockcivilization.minesia.ClientMinesiaData;
import com.blockcivilization.shield.ClientShieldData;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class MinesiaHUDRenderer {
    private static final int BASE_BAR_WIDTH = 100;
    private static final int BASE_BAR_HEIGHT = 5;
    private static final int BASE_MINESIA_EXP_BAR_WIDTH = 182;
    private static final int BASE_MINESIA_EXP_BAR_Y_OFFSET = 20;
    private static final int BASE_LEFT_MARGIN = 10;
    private static final int BASE_BOTTOM_MARGIN = 40;
    private static final int BASE_BAR_GAP = 8;
    private static final int BASE_TEXT_GAP = 4;

    private static final int HEALTH_FILL_COLOR = 0xFFDD0000;
    private static final int HUNGER_FILL_COLOR = 0xFFDD8800;
    private static final int SHIELD_FILL_COLOR = 0xFF6688CC;
    private static final int OXYGEN_FILL_COLOR = 0xFF44CCFF;
    private static final int MINESIA_EXP_FILL_COLOR = 0xFFFFFFFF;
    private static final int VANILLA_EXP_FILL_COLOR = 0xFF80FF20;
    private static final int BACKGROUND_COLOR = 0x80000000;

    private static int oxygenDisplayTimer = 0;
    private static int lastAirSupply = -1;

    private static float healthHighlightTimer = 0;
    private static float hungerHighlightTimer = 0;
    private static float shieldHighlightTimer = 0;
    private static float oxygenHighlightTimer = 0;
    private static float vanillaExpHighlightTimer = 0;
    private static float lastHealth = -1;
    private static int lastFoodLevel = -1;
    private static float lastShield = -1;
    private static int lastVanillaExpLevel = -1;
    private static final float HIGHLIGHT_DURATION = 20.0F;

    private static int applyOpacity(int color, float opacity) {
        int alpha = (int) (((color >> 24) & 0xFF) * opacity);
        return (alpha << 24) | (color & 0x00FFFFFF);
    }

    public static void render(GuiGraphicsExtractor guiGraphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.options.hideGui) {
            return;
        }

        renderMinesiaExperienceBar(guiGraphics, minecraft);

        if (!MinesiaHUDConfig.isEnabled()) {
            return;
        }

        if (minecraft.player.isSpectator()) {
            return;
        }

        renderShieldBar(guiGraphics, minecraft);
        renderVanillaExperienceBar(guiGraphics, minecraft);
        renderHealthBar(guiGraphics, minecraft);
        renderHungerBar(guiGraphics, minecraft);
        renderOxygenBar(guiGraphics, minecraft);
    }

    private static void renderMinesiaExperienceBar(GuiGraphicsExtractor guiGraphics, Minecraft minecraft) {
        float scale = MinesiaHUDConfig.getScale();
        float opacity = MinesiaHUDConfig.getOpacity();
        int barWidth = (int) (BASE_MINESIA_EXP_BAR_WIDTH * scale);
        int barHeight = (int) (BASE_BAR_HEIGHT * scale);
        int barY = (int) (BASE_MINESIA_EXP_BAR_Y_OFFSET * scale);
        int textGap = (int) (BASE_TEXT_GAP * scale);

        int level = ClientMinesiaData.getLevel();
        float progress = ClientMinesiaData.getExperienceProgress();

        int screenWidth = guiGraphics.guiWidth();
        int barX = screenWidth / 2 - barWidth / 2;

        guiGraphics.fill(barX, barY, barX + barWidth, barY + barHeight, applyOpacity(BACKGROUND_COLOR, opacity));

        if (progress > 0) {
            int fillWidth = (int) (barWidth * Mth.clamp(progress, 0, 1));
            if (fillWidth > 0) {
                guiGraphics.fill(barX, barY, barX + fillWidth, barY + barHeight, applyOpacity(MINESIA_EXP_FILL_COLOR, opacity));
            }
        }

        String levelText = String.valueOf(level);
        int levelTextWidth = minecraft.font.width(levelText);
        guiGraphics.text(minecraft.font, levelText, barX - levelTextWidth - textGap, barY - 1, applyOpacity(0xFFFFFFFF, opacity), true);

        Component nextLevelText = Component.translatable("minesia.next_level");
        guiGraphics.text(minecraft.font, nextLevelText, barX + barWidth + textGap, barY - 1, applyOpacity(0xFFFFFFFF, opacity), true);
    }

    private static void renderVanillaExperienceBar(GuiGraphicsExtractor guiGraphics, Minecraft minecraft) {
        if (minecraft.player.isCreative()) {
            return;
        }

        float scale = MinesiaHUDConfig.getScale();
        float opacity = MinesiaHUDConfig.getOpacity();
        int barWidth = (int) (BASE_BAR_WIDTH * scale);
        int barHeight = (int) (BASE_BAR_HEIGHT * scale);
        int leftMargin = (int) (BASE_LEFT_MARGIN * scale);
        int bottomMargin = (int) (BASE_BOTTOM_MARGIN * scale);
        int barGap = (int) (BASE_BAR_GAP * scale);
        int textGap = (int) (BASE_TEXT_GAP * scale);

        int level = minecraft.player.experienceLevel;
        float progress = minecraft.player.experienceProgress;

        if (lastVanillaExpLevel >= 0 && (level != lastVanillaExpLevel || (progress > 0.01F && progress < 0.99F))) {
            vanillaExpHighlightTimer = HIGHLIGHT_DURATION;
        }
        lastVanillaExpLevel = level;
        if (vanillaExpHighlightTimer > 0) vanillaExpHighlightTimer--;

        int screenHeight = guiGraphics.guiHeight();
        int barX = leftMargin;
        int barY = screenHeight - bottomMargin - barHeight - barGap - barHeight - barGap;

        guiGraphics.fill(barX, barY, barX + barWidth, barY + barHeight, applyOpacity(BACKGROUND_COLOR, opacity));

        if (progress > 0.001F) {
            int fillWidth = (int) (barWidth * Mth.clamp(progress, 0, 1));
            if (fillWidth > 0) {
                guiGraphics.fill(barX, barY, barX + fillWidth, barY + barHeight, applyOpacity(VANILLA_EXP_FILL_COLOR, opacity));
            }
        }

        if (vanillaExpHighlightTimer > 0) {
            float alpha = vanillaExpHighlightTimer / HIGHLIGHT_DURATION;
            int highlightAlpha = (int) (alpha * 0x40 * opacity);
            int highlight = (highlightAlpha << 24) | 0xFFFFFF;
            guiGraphics.fill(barX, barY, barX + barWidth, barY + barHeight, highlight);
        }

        if (level > 0) {
            String levelText = String.valueOf(level);
            guiGraphics.text(minecraft.font, levelText, barX + barWidth + textGap, barY - 1, applyOpacity(VANILLA_EXP_FILL_COLOR, opacity), true);
        }
    }

    private static void renderShieldBar(GuiGraphicsExtractor guiGraphics, Minecraft minecraft) {
        ClientShieldData.tickDisplayTimer();

        if (!ClientShieldData.shouldDisplayBar()) {
            return;
        }

        if (ClientShieldData.getMaxShield() <= 0) {
            return;
        }

        float scale = MinesiaHUDConfig.getScale();
        float opacity = MinesiaHUDConfig.getOpacity();
        int barWidth = (int) (BASE_BAR_WIDTH * scale);
        int barHeight = (int) (BASE_BAR_HEIGHT * scale);
        int barGap = (int) (BASE_BAR_GAP * scale);
        int barYOffset = (int) (BASE_MINESIA_EXP_BAR_Y_OFFSET * scale);

        float ratio = ClientShieldData.getShieldRatio();
        int screenWidth = guiGraphics.guiWidth();
        int barX = screenWidth / 2 - barWidth / 2;
        int barY = barYOffset + barHeight + barGap + 2;

        if (lastShield >= 0 && Math.abs(ClientShieldData.getShield() - lastShield) > 0.01F) {
            shieldHighlightTimer = HIGHLIGHT_DURATION;
        }
        lastShield = ClientShieldData.getShield();
        if (shieldHighlightTimer > 0) shieldHighlightTimer--;

        guiGraphics.fill(barX, barY, barX + barWidth, barY + barHeight, applyOpacity(BACKGROUND_COLOR, opacity));

        if (ratio > 0.001F) {
            int fillWidth = (int) (barWidth * Mth.clamp(ratio, 0, 1));
            if (fillWidth > 0) {
                guiGraphics.fill(barX, barY, barX + fillWidth, barY + barHeight, applyOpacity(SHIELD_FILL_COLOR, opacity));
            }
        }

        if (shieldHighlightTimer > 0) {
            float alpha = shieldHighlightTimer / HIGHLIGHT_DURATION;
            int highlightAlpha = (int) (alpha * 0x40 * opacity);
            int highlight = (highlightAlpha << 24) | 0xFFFFFF;
            guiGraphics.fill(barX, barY, barX + barWidth, barY + barHeight, highlight);
        }
    }

    private static void renderHealthBar(GuiGraphicsExtractor guiGraphics, Minecraft minecraft) {
        float scale = MinesiaHUDConfig.getScale();
        float opacity = MinesiaHUDConfig.getOpacity();
        int barWidth = (int) (BASE_BAR_WIDTH * scale);
        int barHeight = (int) (BASE_BAR_HEIGHT * scale);
        int leftMargin = (int) (BASE_LEFT_MARGIN * scale);
        int bottomMargin = (int) (BASE_BOTTOM_MARGIN * scale);
        int textGap = (int) (BASE_TEXT_GAP * scale);

        float health = minecraft.player.getHealth();
        float maxHealth = minecraft.player.getMaxHealth();
        float ratio = maxHealth > 0 ? health / maxHealth : 0;

        if (lastHealth >= 0 && Math.abs(health - lastHealth) > 0.01F) {
            healthHighlightTimer = HIGHLIGHT_DURATION;
        }
        lastHealth = health;
        if (healthHighlightTimer > 0) healthHighlightTimer--;

        int screenHeight = guiGraphics.guiHeight();
        int barX = leftMargin;
        int barY = screenHeight - bottomMargin;

        guiGraphics.fill(barX, barY, barX + barWidth, barY + barHeight, applyOpacity(BACKGROUND_COLOR, opacity));

        if (ratio > 0.001F) {
            int fillWidth = (int) (barWidth * Mth.clamp(ratio, 0, 1));
            if (fillWidth > 0) {
                guiGraphics.fill(barX, barY, barX + fillWidth, barY + barHeight, applyOpacity(HEALTH_FILL_COLOR, opacity));
            }
        }

        if (healthHighlightTimer > 0) {
            float alpha = healthHighlightTimer / HIGHLIGHT_DURATION;
            int highlightAlpha = (int) (alpha * 0x40 * opacity);
            int highlight = (highlightAlpha << 24) | 0xFFFFFF;
            guiGraphics.fill(barX, barY, barX + barWidth, barY + barHeight, highlight);
        }

        String healthText = String.valueOf((int) health);
        guiGraphics.text(minecraft.font, healthText, barX + barWidth + textGap, barY - 1, applyOpacity(HEALTH_FILL_COLOR, opacity), true);
    }

    private static void renderHungerBar(GuiGraphicsExtractor guiGraphics, Minecraft minecraft) {
        float scale = MinesiaHUDConfig.getScale();
        float opacity = MinesiaHUDConfig.getOpacity();
        int barWidth = (int) (BASE_BAR_WIDTH * scale);
        int barHeight = (int) (BASE_BAR_HEIGHT * scale);
        int leftMargin = (int) (BASE_LEFT_MARGIN * scale);
        int bottomMargin = (int) (BASE_BOTTOM_MARGIN * scale);
        int barGap = (int) (BASE_BAR_GAP * scale);
        int textGap = (int) (BASE_TEXT_GAP * scale);

        int foodLevel = minecraft.player.getFoodData().getFoodLevel();
        float ratio = foodLevel / 20.0F;

        if (lastFoodLevel >= 0 && foodLevel != lastFoodLevel) {
            hungerHighlightTimer = HIGHLIGHT_DURATION;
        }
        lastFoodLevel = foodLevel;
        if (hungerHighlightTimer > 0) hungerHighlightTimer--;

        int screenHeight = guiGraphics.guiHeight();
        int barX = leftMargin;
        int barY = screenHeight - bottomMargin - barHeight - barGap;

        guiGraphics.fill(barX, barY, barX + barWidth, barY + barHeight, applyOpacity(BACKGROUND_COLOR, opacity));

        if (ratio > 0.001F) {
            int fillWidth = (int) (barWidth * Mth.clamp(ratio, 0, 1));
            if (fillWidth > 0) {
                guiGraphics.fill(barX, barY, barX + fillWidth, barY + barHeight, applyOpacity(HUNGER_FILL_COLOR, opacity));
            }
        }

        if (hungerHighlightTimer > 0) {
            float alpha = hungerHighlightTimer / HIGHLIGHT_DURATION;
            int highlightAlpha = (int) (alpha * 0x40 * opacity);
            int highlight = (highlightAlpha << 24) | 0xFFFFFF;
            guiGraphics.fill(barX, barY, barX + barWidth, barY + barHeight, highlight);
        }

        String hungerText = String.valueOf(foodLevel);
        guiGraphics.text(minecraft.font, hungerText, barX + barWidth + textGap, barY - 1, applyOpacity(HUNGER_FILL_COLOR, opacity), true);
    }

    private static void renderOxygenBar(GuiGraphicsExtractor guiGraphics, Minecraft minecraft) {
        float scale = MinesiaHUDConfig.getScale();
        float opacity = MinesiaHUDConfig.getOpacity();
        int barWidth = (int) (BASE_BAR_WIDTH * scale);
        int barHeight = (int) (BASE_BAR_HEIGHT * scale);
        int barGap = (int) (BASE_BAR_GAP * scale);

        int currentAir = minecraft.player.getAirSupply();
        int maxAir = minecraft.player.getMaxAirSupply();

        if (lastAirSupply < 0) {
            lastAirSupply = currentAir;
        }

        if (currentAir != lastAirSupply) {
            oxygenDisplayTimer = MinesiaHUDConfig.OXYGEN_BAR_DISPLAY_TIME;
            oxygenHighlightTimer = HIGHLIGHT_DURATION;
            lastAirSupply = currentAir;
        }

        if (oxygenDisplayTimer > 0) {
            oxygenDisplayTimer--;
        }
        if (oxygenHighlightTimer > 0) oxygenHighlightTimer--;

        boolean isUnderwater = currentAir < maxAir;
        if (!isUnderwater && oxygenDisplayTimer <= 0) {
            return;
        }

        float ratio = maxAir > 0 ? (float) currentAir / maxAir : 0;

        int screenWidth = guiGraphics.guiWidth();
        int screenHeight = guiGraphics.guiHeight();
        int barX = screenWidth / 2 - barWidth / 2;
        int barY = screenHeight / 2 + 15 + (int)(StaminaConfig.STAMINA_BAR_Y_OFFSET * scale) - barHeight - barGap;

        guiGraphics.fill(barX, barY, barX + barWidth, barY + barHeight, applyOpacity(BACKGROUND_COLOR, opacity));

        if (ratio > 0.001F) {
            int fillWidth = (int) (barWidth * Mth.clamp(ratio, 0, 1));
            if (fillWidth > 0) {
                guiGraphics.fill(barX, barY, barX + fillWidth, barY + barHeight, applyOpacity(OXYGEN_FILL_COLOR, opacity));
            }
        }

        if (oxygenHighlightTimer > 0) {
            float alpha = oxygenHighlightTimer / HIGHLIGHT_DURATION;
            int highlightAlpha = (int) (alpha * 0x40 * opacity);
            int highlight = (highlightAlpha << 24) | 0xFFFFFF;
            guiGraphics.fill(barX, barY, barX + barWidth, barY + barHeight, highlight);
        }
    }
}
