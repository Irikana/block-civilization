package com.blockcivilization.neoforge.client.hud;

import com.blockcivilization.compass.CompassMarker;
import com.blockcivilization.compass.CompassMarkers;
import com.blockcivilization.config.MinesiaHUDConfig;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class CompassRenderer {
    private static final int BASE_COMPASS_WIDTH = 182;
    private static final int BASE_COMPASS_HEIGHT = 14;
    private static final int BASE_COMPASS_Y_OFFSET = 2;
    private static final float DEGREES_VISIBLE = 180.0F;

    private static final int BACKGROUND_COLOR = 0x80000000;
    private static final int BORDER_COLOR = 0xFF444444;
    private static final int TICK_COLOR = 0xFFAAAAAA;
    private static final int CARDINAL_COLOR = 0xFFFFFFFF;
    private static final int NORTH_COLOR = 0xFFFF6644;
    private static final int CENTER_INDICATOR_COLOR = 0xFFFF4444;

    private static final String[] CARDINAL_KEYS = {
        "compass.north", "compass.east", "compass.south", "compass.west"
    };
    private static final float[] CARDINAL_ANGLES = {0, 90, 180, 270};
    private static final float[] INTERCARDINAL_ANGLES = {45, 135, 225, 315};

    private static int applyOpacity(int color, float opacity) {
        int alpha = (int) (((color >> 24) & 0xFF) * opacity);
        return (alpha << 24) | (color & 0x00FFFFFF);
    }

    private static float normalizeAngleOffset(float offset) {
        while (offset > 180) offset -= 360;
        while (offset < -180) offset += 360;
        return offset;
    }

    public static void render(GuiGraphicsExtractor guiGraphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.options.hideGui) {
            return;
        }

        float scale = MinesiaHUDConfig.getScale();
        float opacity = MinesiaHUDConfig.getOpacity();

        int compassWidth = (int) (BASE_COMPASS_WIDTH * scale);
        int compassHeight = (int) (BASE_COMPASS_HEIGHT * scale);
        int compassY = (int) (BASE_COMPASS_Y_OFFSET * scale);

        int screenWidth = guiGraphics.guiWidth();
        int compassX = screenWidth / 2 - compassWidth / 2;
        int centerX = compassX + compassWidth / 2;

        float yaw = minecraft.player.getYRot();
        float compassYaw = ((yaw + 180) % 360 + 360) % 360;

        float pixelsPerDegree = compassWidth / DEGREES_VISIBLE;

        guiGraphics.fill(compassX, compassY, compassX + compassWidth, compassY + compassHeight, applyOpacity(BACKGROUND_COLOR, opacity));

        guiGraphics.enableScissor(compassX, compassY, compassX + compassWidth, compassY + compassHeight);

        guiGraphics.fill(compassX, compassY, compassX + compassWidth, compassY + 1, applyOpacity(BORDER_COLOR, opacity));
        guiGraphics.fill(compassX, compassY + compassHeight - 1, compassX + compassWidth, compassY + compassHeight, applyOpacity(BORDER_COLOR, opacity));

        for (int deg = 0; deg < 360; deg += 15) {
            if (deg % 45 == 0) continue;
            float offset = normalizeAngleOffset(deg - compassYaw);
            int tickX = centerX + (int) (offset * pixelsPerDegree);
            int tickHeight = (int) (2 * scale);
            int tickY = compassY + compassHeight - tickHeight - 1;
            guiGraphics.fill(tickX, tickY, tickX + 1, tickY + tickHeight, applyOpacity(TICK_COLOR, opacity));
        }

        for (float angle : INTERCARDINAL_ANGLES) {
            float offset = normalizeAngleOffset(angle - compassYaw);
            int tickX = centerX + (int) (offset * pixelsPerDegree);
            int tickHeight = (int) (4 * scale);
            int tickY = compassY + compassHeight - tickHeight - 1;
            guiGraphics.fill(tickX, tickY, tickX + 1, tickY + tickHeight, applyOpacity(TICK_COLOR, opacity));
        }

        for (int i = 0; i < CARDINAL_ANGLES.length; i++) {
            float offset = normalizeAngleOffset(CARDINAL_ANGLES[i] - compassYaw);
            int tickX = centerX + (int) (offset * pixelsPerDegree);

            int tickHeight = (int) (6 * scale);
            int tickY = compassY + compassHeight - tickHeight - 1;
            guiGraphics.fill(tickX, tickY, tickX + 1, tickY + tickHeight, applyOpacity(CARDINAL_COLOR, opacity));

            Component label = Component.translatable(CARDINAL_KEYS[i]);
            int labelWidth = minecraft.font.width(label);
            int labelX = tickX - labelWidth / 2;
            int labelY = compassY + 2;

            boolean isNorth = i == 0;
            int labelColor = isNorth ? NORTH_COLOR : CARDINAL_COLOR;

            guiGraphics.text(minecraft.font, label, labelX, labelY, applyOpacity(labelColor, opacity), true);
        }

        for (CompassMarker marker : CompassMarkers.getMarkers()) {
            float offset = normalizeAngleOffset(marker.getAngle() - compassYaw);
            int markerX = centerX + (int) (offset * pixelsPerDegree);

            int markerSize = (int) (2 * scale);
            int markerY = compassY + compassHeight - markerSize - (int) (6 * scale) - 1;
            guiGraphics.fill(markerX - markerSize, markerY + markerSize, markerX + markerSize + 1, markerY + markerSize + 1, applyOpacity(marker.getColor(), opacity));
            guiGraphics.fill(markerX - markerSize + 1, markerY + markerSize - 1, markerX + markerSize, markerY + markerSize, applyOpacity(marker.getColor(), opacity));
            guiGraphics.fill(markerX, markerY + markerSize - 2, markerX + 1, markerY + markerSize - 1, applyOpacity(marker.getColor(), opacity));

            int labelWidth = minecraft.font.width(marker.getLabel());
            int labelX = markerX - labelWidth / 2;
            guiGraphics.text(minecraft.font, marker.getLabel(), labelX, compassY + 2, applyOpacity(marker.getColor(), opacity), true);
        }

        guiGraphics.disableScissor();

        int triSize = (int) (3 * scale);
        guiGraphics.fill(centerX - triSize, compassY + 1, centerX + triSize + 1, compassY + 2, applyOpacity(CENTER_INDICATOR_COLOR, opacity));
        guiGraphics.fill(centerX - triSize + 1, compassY + 2, centerX + triSize, compassY + 3, applyOpacity(CENTER_INDICATOR_COLOR, opacity));
        guiGraphics.fill(centerX - triSize + 2, compassY + 3, centerX + triSize - 1, compassY + 4, applyOpacity(CENTER_INDICATOR_COLOR, opacity));
    }
}
