package com.blockcivilization.neoforge.client.hud;

import com.blockcivilization.config.MinesiaHUDConfig;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class VerticalHotbarRenderer {
    private static final int SLOT_SIZE = 20;
    private static final int SLOT_GAP = 2;
    private static final int HOTBAR_X = 6;
    private static final float FADE_SPEED = 0.06F;
    private static final int FADE_OUT_DELAY = 100;
    private static final int NAME_DISPLAY_TIME = 60;

    private static float currentAlpha = 0.0F;
    private static int slotChangeTimer = 0;
    private static int lastSelectedSlot = -1;
    private static int nameDisplayTimer = 0;
    private static String lastItemName = "";

    public static void render(GuiGraphicsExtractor guiGraphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.options.hideGui) {
            return;
        }

        if (!MinesiaHUDConfig.isEnabled()) {
            return;
        }

        if (minecraft.player.isSpectator()) {
            return;
        }

        int currentSlot = minecraft.player.getInventory().getSelectedSlot();

        if (currentSlot != lastSelectedSlot) {
            lastSelectedSlot = currentSlot;
            slotChangeTimer = FADE_OUT_DELAY;
            nameDisplayTimer = NAME_DISPLAY_TIME;
            ItemStack currentStack = minecraft.player.getInventory().getItem(currentSlot);
            lastItemName = currentStack.isEmpty() ? "" : currentStack.getHoverName().getString();
        }

        if (slotChangeTimer > 0) {
            slotChangeTimer--;
            currentAlpha = Math.min(1.0F, currentAlpha + FADE_SPEED);
        } else {
            if (MinesiaHUDConfig.isHotbarFixed()) {
                currentAlpha = 1.0F;
            } else {
                currentAlpha = Math.max(0.0F, currentAlpha - FADE_SPEED);
            }
        }

        if (nameDisplayTimer > 0) {
            nameDisplayTimer--;
        }

        if (currentAlpha <= 0.001F) {
            return;
        }

        int screenHeight = guiGraphics.guiHeight();
        int totalHeight = 9 * SLOT_SIZE + 8 * SLOT_GAP;
        int startY = screenHeight / 2 - totalHeight / 2;

        int alphaInt = (int) (currentAlpha * 255) << 24;

        for (int i = 0; i < 9; i++) {
            int slotY = startY + i * (SLOT_SIZE + SLOT_GAP);
            int slotColor = (i == currentSlot) ? (alphaInt | 0x80FFFFFF) : (alphaInt | 0x40000000);
            guiGraphics.fill(HOTBAR_X, slotY, HOTBAR_X + SLOT_SIZE, slotY + SLOT_SIZE, slotColor);

            if (i == currentSlot) {
                int borderColor = alphaInt | 0xFFFFFFFF;
                guiGraphics.fill(HOTBAR_X, slotY, HOTBAR_X + SLOT_SIZE, slotY + 1, borderColor);
                guiGraphics.fill(HOTBAR_X, slotY + SLOT_SIZE - 1, HOTBAR_X + SLOT_SIZE, slotY + SLOT_SIZE, borderColor);
                guiGraphics.fill(HOTBAR_X, slotY, HOTBAR_X + 1, slotY + SLOT_SIZE, borderColor);
                guiGraphics.fill(HOTBAR_X + SLOT_SIZE - 1, slotY, HOTBAR_X + SLOT_SIZE, slotY + SLOT_SIZE, borderColor);
            }

            ItemStack stack = minecraft.player.getInventory().getItem(i);
            if (!stack.isEmpty()) {
                guiGraphics.item(minecraft.player, stack, HOTBAR_X + 2, slotY + 2, 0);

                if (stack.getCount() > 1) {
                    String countText = String.valueOf(stack.getCount());
                    int textWidth = minecraft.font.width(countText);
                    int textX = HOTBAR_X + SLOT_SIZE - textWidth - 1;
                    int textY = slotY + SLOT_SIZE - 9;
                    guiGraphics.text(minecraft.font, countText, textX, textY, alphaInt | 0xFFFFFFFF, true);
                }

                if (stack.isDamageableItem()) {
                    int maxDamage = stack.getMaxDamage();
                    int damage = stack.getDamageValue();
                    int remaining = maxDamage - damage;
                    float durabilityRatio = (float) remaining / maxDamage;

                    int barWidth = SLOT_SIZE - 4;
                    int barHeight = 2;
                    int barX = HOTBAR_X + 2;
                    int barY = slotY + SLOT_SIZE - 2;

                    guiGraphics.fill(barX, barY, barX + barWidth, barY + barHeight, alphaInt | 0xFF000000);

                    int durabilityColor;
                    if (durabilityRatio > 0.7F) {
                        durabilityColor = alphaInt | 0xFF00FF00;
                    } else if (durabilityRatio > 0.4F) {
                        durabilityColor = alphaInt | 0xFFFFFF00;
                    } else {
                        durabilityColor = alphaInt | 0xFFFF0000;
                    }

                    int fillWidth = (int) (barWidth * durabilityRatio);
                    if (fillWidth > 0) {
                        guiGraphics.fill(barX, barY, barX + fillWidth, barY + barHeight, durabilityColor);
                    }
                }
            }
        }

        if (nameDisplayTimer > 0 && !lastItemName.isEmpty()) {
            float nameAlpha;
            if (nameDisplayTimer > 20) {
                nameAlpha = currentAlpha;
            } else {
                nameAlpha = currentAlpha * (nameDisplayTimer / 20.0F);
            }
            int nameAlphaInt = (int) (nameAlpha * 255) << 24;

            int nameX = HOTBAR_X + SLOT_SIZE + 4;
            int nameY = startY + currentSlot * (SLOT_SIZE + SLOT_GAP) + (SLOT_SIZE - 9) / 2;
            guiGraphics.text(minecraft.font, lastItemName, nameX, nameY, nameAlphaInt | 0xFFFFFFFF, true);
        }
    }
}
