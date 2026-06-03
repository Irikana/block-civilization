package com.blockcivilization.neoforge.client.hud;

import com.blockcivilization.config.MinesiaHUDConfig;
import com.blockcivilization.minesia.ClientMinesiaData;
import com.blockcivilization.shield.ClientShieldData;
import com.blockcivilization.stamina.ClientStaminaData;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class DebugHUDRenderer {
    private static final int LEFT_MARGIN = 10;
    private static final int TOP_MARGIN = 30;
    private static final int LINE_HEIGHT = 10;
    private static final int BACKGROUND_COLOR = 0x80000000;
    private static final int TEXT_COLOR = 0xFFFFFFFF;
    private static final int TITLE_COLOR = 0xFFFFFF00;
    private static final int SECTION_COLOR = 0xFF00CCFF;

    public static void render(GuiGraphicsExtractor guiGraphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.options.hideGui) {
            return;
        }

        if (!MinesiaHUDConfig.isDebugEnabled()) {
            return;
        }

        int x = LEFT_MARGIN;
        int y = TOP_MARGIN;
        int line = 0;

        line++;

        float health = minecraft.player.getHealth();
        float maxHealth = minecraft.player.getMaxHealth();
        line++;

        int foodLevel = minecraft.player.getFoodData().getFoodLevel();
        line++;

        float stamina = ClientStaminaData.getStamina();
        float maxStamina = ClientStaminaData.getMaxStamina();
        line++;

        float shield = ClientShieldData.getShield();
        float maxShield = ClientShieldData.getMaxShield();
        line++;

        int airSupply = minecraft.player.getAirSupply();
        int maxAir = minecraft.player.getMaxAirSupply();
        line++;

        line++;

        int level = ClientMinesiaData.getLevel();
        float exp = ClientMinesiaData.getExperience();
        float expToNext = ClientMinesiaData.getExperienceToNextLevel();
        line++;
        line++;

        double armor = minecraft.player.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR);
        double armorToughness = minecraft.player.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR_TOUGHNESS);
        line++;

        line++;

        var effects = minecraft.player.getActiveEffects();
        int effectLines = effects.size();
        if (!effects.isEmpty()) {
            line++;
            effectLines = effects.size();
        }

        int bgWidth = 220;
        int bgHeight = (line + effectLines) * LINE_HEIGHT + 4;
        guiGraphics.fill(x - 2, y - 2, x + bgWidth, y + bgHeight, BACKGROUND_COLOR);

        line = 0;
        guiGraphics.text(minecraft.font, Component.literal("=== Minesia Debug ==="), x, y + line * LINE_HEIGHT, TITLE_COLOR, true);
        line++;

        guiGraphics.text(minecraft.font, Component.translatable("minesia.debug.health", String.format("%.1f", health), String.format("%.1f", maxHealth)), x, y + line * LINE_HEIGHT, TEXT_COLOR, true);
        line++;
        guiGraphics.text(minecraft.font, Component.translatable("minesia.debug.hunger", foodLevel, 20), x, y + line * LINE_HEIGHT, TEXT_COLOR, true);
        line++;
        guiGraphics.text(minecraft.font, Component.translatable("minesia.debug.stamina", String.format("%.1f", stamina), String.format("%.1f", maxStamina)), x, y + line * LINE_HEIGHT, TEXT_COLOR, true);
        line++;
        guiGraphics.text(minecraft.font, Component.translatable("minesia.debug.shield", String.format("%.1f", shield), String.format("%.1f", maxShield)), x, y + line * LINE_HEIGHT, TEXT_COLOR, true);
        line++;
        guiGraphics.text(minecraft.font, Component.translatable("minesia.debug.oxygen", airSupply / 20, maxAir / 20), x, y + line * LINE_HEIGHT, TEXT_COLOR, true);
        line++;

        guiGraphics.text(minecraft.font, Component.literal("--- Minesia ---"), x, y + line * LINE_HEIGHT, SECTION_COLOR, true);
        line++;
        guiGraphics.text(minecraft.font, Component.translatable("minesia.debug.minesia_level", level), x, y + line * LINE_HEIGHT, TEXT_COLOR, true);
        line++;
        guiGraphics.text(minecraft.font, Component.translatable("minesia.debug.minesia_exp", String.format("%.1f", exp), String.format("%.1f", expToNext)), x, y + line * LINE_HEIGHT, TEXT_COLOR, true);
        line++;
        guiGraphics.text(minecraft.font, Component.translatable("minesia.debug.armor", String.format("%.1f", armor), String.format("%.1f", armorToughness)), x, y + line * LINE_HEIGHT, TEXT_COLOR, true);
        line++;

        guiGraphics.text(minecraft.font, Component.literal("--- Effects ---"), x, y + line * LINE_HEIGHT, SECTION_COLOR, true);
        line++;

        if (!effects.isEmpty()) {
            for (var effect : effects) {
                String name = effect.getEffect().value().getDescriptionId();
                int amplifier = effect.getAmplifier() + 1;
                int duration = effect.getDuration() / 20;
                guiGraphics.text(minecraft.font, Component.translatable("minesia.debug.effect_entry", Component.translatable(name), amplifier, duration), x + 5, y + line * LINE_HEIGHT, TEXT_COLOR, true);
                line++;
            }
        } else {
            guiGraphics.text(minecraft.font, Component.literal("  None"), x, y + line * LINE_HEIGHT, 0xFF888888, true);
            line++;
        }
    }
}
