package com.blockcivilization.attribute;

import com.blockcivilization.config.AttributeConfig;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

public interface AttributeLimiter {
    Logger LOGGER = LoggerFactory.getLogger("BlockCivilization/AttributeLimiter");

    void setMaxValue(RangedAttribute attribute, double maxValue);
    double getMaxValue(RangedAttribute attribute);
    double getMinValue(RangedAttribute attribute);

    default void removeAttributeLimits() {
        LOGGER.info("Starting to remove attribute limits...");

        Map<String, Double> maxValues = AttributeConfig.getAllMaxValues();

        for (Map.Entry<String, Double> entry : maxValues.entrySet()) {
            String attributeId = entry.getKey();
            double newMaxValue = entry.getValue();

            try {
                Identifier identifier = Identifier.parse(attributeId);
                var attributeOptional = BuiltInRegistries.ATTRIBUTE.get(identifier);
                
                if (attributeOptional.isPresent()) {
                    Attribute attribute = attributeOptional.get().value();
                    if (attribute instanceof RangedAttribute) {
                        setAttributeMaxValue((RangedAttribute) attribute, newMaxValue, attributeId);
                    }
                }
            } catch (Exception e) {
                LOGGER.warn("Failed to set max value for attribute {}: {}", attributeId, e.getMessage());
            }
        }

        LOGGER.info("Attribute limits removal completed!");
    }

    default void setAttributeMaxValue(RangedAttribute attribute, double newMaxValue, String attributeId) {
        double oldMaxValue = getMaxValue(attribute);
        double minValue = getMinValue(attribute);

        if (newMaxValue < minValue) {
            LOGGER.warn("Cannot set max value for {} to {} (below min value {})", 
                attributeId, newMaxValue, minValue);
            return;
        }

        LOGGER.info("Setting max value for {}: {} -> {}", attributeId, oldMaxValue, newMaxValue);
        setMaxValue(attribute, newMaxValue);
    }
}
