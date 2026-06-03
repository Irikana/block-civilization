package com.blockcivilization.config;

import java.util.HashMap;
import java.util.Map;

public class AttributeConfig {
    public static final double DEFAULT_MAX_VALUE = Double.MAX_VALUE;

    private static final Map<String, Double> attributeMaxValues = new HashMap<>();

    static {
        attributeMaxValues.put("minecraft:max_health", DEFAULT_MAX_VALUE);
        attributeMaxValues.put("minecraft:attack_damage", DEFAULT_MAX_VALUE);
        attributeMaxValues.put("minecraft:attack_speed", DEFAULT_MAX_VALUE);
        attributeMaxValues.put("minecraft:armor", DEFAULT_MAX_VALUE);
        attributeMaxValues.put("minecraft:armor_toughness", DEFAULT_MAX_VALUE);
        attributeMaxValues.put("minecraft:follow_range", DEFAULT_MAX_VALUE);
        attributeMaxValues.put("minecraft:knockback_resistance", DEFAULT_MAX_VALUE);
        attributeMaxValues.put("minecraft:movement_speed", DEFAULT_MAX_VALUE);
        attributeMaxValues.put("minecraft:flying_speed", DEFAULT_MAX_VALUE);
        attributeMaxValues.put("minecraft:attack_knockback", DEFAULT_MAX_VALUE);
        attributeMaxValues.put("minecraft:luck", DEFAULT_MAX_VALUE);
        attributeMaxValues.put("minecraft:max_absorption", DEFAULT_MAX_VALUE);
    }

    public static double getMaxValue(String attributeId) {
        return attributeMaxValues.getOrDefault(attributeId, DEFAULT_MAX_VALUE);
    }

    public static void setMaxValue(String attributeId, double maxValue) {
        attributeMaxValues.put(attributeId, maxValue);
    }

    public static Map<String, Double> getAllMaxValues() {
        return new HashMap<>(attributeMaxValues);
    }

    public static void removeLimit(String attributeId) {
        attributeMaxValues.put(attributeId, DEFAULT_MAX_VALUE);
    }

    public static void removeAllLimits() {
        attributeMaxValues.replaceAll((k, v) -> DEFAULT_MAX_VALUE);
    }
}
