package com.blockcivilization.compass;

import net.minecraft.network.chat.Component;

public class CompassMarker {
    private final float angle;
    private final Component label;
    private final int color;

    public CompassMarker(float angle, Component label, int color) {
        this.angle = ((angle % 360) + 360) % 360;
        this.label = label;
        this.color = color;
    }

    public float getAngle() {
        return angle;
    }

    public Component getLabel() {
        return label;
    }

    public int getColor() {
        return color;
    }
}
