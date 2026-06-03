package com.blockcivilization.neoforge.client.hud;

import com.blockcivilization.minesia.ClientMinesiaData;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class MinesiaLevelRenderer {
    private static final int BAR_WIDTH = 182;
    private static final int BAR_HEIGHT = 5;
    private static final int BAR_Y_OFFSET = 20;
    
    public static void render(GuiGraphicsExtractor guiGraphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.options.hideGui) {
            return;
        }
        
        if (minecraft.player.isSpectator()) {
            return;
        }
        
        int level = ClientMinesiaData.getLevel();
        float experience = ClientMinesiaData.getExperience();
        float experienceToNextLevel = ClientMinesiaData.getExperienceToNextLevel();
        float progress = ClientMinesiaData.getExperienceProgress();
        
        int screenWidth = guiGraphics.guiWidth();
        int screenHeight = guiGraphics.guiHeight();
        
        int barX = screenWidth / 2 - BAR_WIDTH / 2;
        int barY = BAR_Y_OFFSET;
        
        int backgroundColor = 0x80000000;
        guiGraphics.fill(barX, barY, barX + BAR_WIDTH, barY + BAR_HEIGHT, backgroundColor);
        
        if (progress > 0) {
            int fillWidth = (int) (BAR_WIDTH * Mth.clamp(progress, 0, 1));
            if (fillWidth > 0) {
                int fillColor = 0xFFFFFFFF;
                guiGraphics.fill(barX, barY, barX + fillWidth, barY + BAR_HEIGHT, fillColor);
            }
        }
        
        int borderColor = 0xFF000000;
        guiGraphics.fill(barX, barY, barX + BAR_WIDTH, barY + 1, borderColor);
        guiGraphics.fill(barX, barY + BAR_HEIGHT - 1, barX + BAR_WIDTH, barY + BAR_HEIGHT, borderColor);
        guiGraphics.fill(barX, barY, barX + 1, barY + BAR_HEIGHT, borderColor);
        guiGraphics.fill(barX + BAR_WIDTH - 1, barY, barX + BAR_WIDTH, barY + BAR_HEIGHT, borderColor);
        
        String levelText = String.valueOf(level);
        int levelTextWidth = minecraft.font.width(levelText);
        int levelX = barX - levelTextWidth - 5;
        int levelY = barY - 1;
        
        guiGraphics.text(minecraft.font, levelText, levelX, levelY, 0xFFFFFFFF, true);
        
        Component nextLevelText = Component.translatable("minesia.next_level");
        int nextLevelTextWidth = minecraft.font.width(nextLevelText);
        int nextLevelX = barX + BAR_WIDTH + 5;
        int nextLevelY = barY - 1;
        
        guiGraphics.text(minecraft.font, nextLevelText, nextLevelX, nextLevelY, 0xFFFFFFFF, true);
    }
}
