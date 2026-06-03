package com.blockcivilization.fabric.attribute;

import com.blockcivilization.attribute.AttributeLimiter;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;

public class FabricAttributeLimiter implements AttributeLimiter {
    public static final FabricAttributeLimiter INSTANCE = new FabricAttributeLimiter();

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
