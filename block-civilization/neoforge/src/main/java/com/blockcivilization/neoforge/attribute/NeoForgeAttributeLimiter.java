package com.blockcivilization.neoforge.attribute;

import com.blockcivilization.attribute.AttributeLimiter;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;

public class NeoForgeAttributeLimiter implements AttributeLimiter {
    public static final NeoForgeAttributeLimiter INSTANCE = new NeoForgeAttributeLimiter();

    @Override
    public void setMaxValue(RangedAttribute attribute, double maxValue) {
        attribute.maxValue = maxValue;
    }

    @Override
    public double getMaxValue(RangedAttribute attribute) {
        return attribute.maxValue;
    }

    @Override
    public double getMinValue(RangedAttribute attribute) {
        return attribute.minValue;
    }
}
