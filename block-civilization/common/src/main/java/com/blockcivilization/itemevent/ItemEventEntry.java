package com.blockcivilization.itemevent;

import java.util.List;

public class ItemEventEntry {
    public final String itemId;
    public final ItemEventType eventType;

    public final float chance;
    public final List<EffectApplication> effects;
    public final float staminaRecover;
    public final float extraStaminaCost;

    public final int durabilityLossMin;
    public final int durabilityLossMax;

    public final float healthBonusPercent;
    public final float staminaBonusPercent;
    public final float staminaBonusFlat;
    public final float staminaRegenPerSecond;
    public final int staminaRegenTickInterval;
    public final float staminaRegenPerInterval;
    public final float critBonus;
    public final int durabilityPerSecond;

    public final float healthThreshold;
    public final boolean consumeOnTrigger;

    public final SpecialAction specialAction;
    public final float specialActionValue;
    public final float specialActionValue2;

    private ItemEventEntry(Builder builder) {
        this.itemId = builder.itemId;
        this.eventType = builder.eventType;
        this.chance = builder.chance;
        this.effects = builder.effects;
        this.staminaRecover = builder.staminaRecover;
        this.extraStaminaCost = builder.extraStaminaCost;
        this.durabilityLossMin = builder.durabilityLossMin;
        this.durabilityLossMax = builder.durabilityLossMax;
        this.healthBonusPercent = builder.healthBonusPercent;
        this.staminaBonusPercent = builder.staminaBonusPercent;
        this.staminaBonusFlat = builder.staminaBonusFlat;
        this.staminaRegenPerSecond = builder.staminaRegenPerSecond;
        this.staminaRegenTickInterval = builder.staminaRegenTickInterval;
        this.staminaRegenPerInterval = builder.staminaRegenPerInterval;
        this.critBonus = builder.critBonus;
        this.durabilityPerSecond = builder.durabilityPerSecond;
        this.healthThreshold = builder.healthThreshold;
        this.consumeOnTrigger = builder.consumeOnTrigger;
        this.specialAction = builder.specialAction;
        this.specialActionValue = builder.specialActionValue;
        this.specialActionValue2 = builder.specialActionValue2;
    }

    public static Builder builder(String itemId, ItemEventType eventType) {
        return new Builder(itemId, eventType);
    }

    public static class Builder {
        private final String itemId;
        private final ItemEventType eventType;

        private float chance = 1.0F;
        private List<EffectApplication> effects = List.of();
        private float staminaRecover = 0;
        private float extraStaminaCost = 0;
        private int durabilityLossMin = 0;
        private int durabilityLossMax = 0;
        private float healthBonusPercent = 0;
        private float staminaBonusPercent = 0;
        private float staminaBonusFlat = 0;
        private float staminaRegenPerSecond = 0;
        private int staminaRegenTickInterval = 0;
        private float staminaRegenPerInterval = 0;
        private float critBonus = 0;
        private int durabilityPerSecond = 0;
        private float healthThreshold = 0;
        private boolean consumeOnTrigger = false;
        private SpecialAction specialAction = SpecialAction.NONE;
        private float specialActionValue = 0;
        private float specialActionValue2 = 0;

        private Builder(String itemId, ItemEventType eventType) {
            this.itemId = itemId;
            this.eventType = eventType;
        }

        public Builder chance(float chance) {
            this.chance = chance;
            return this;
        }

        public Builder effects(EffectApplication... effects) {
            this.effects = List.of(effects);
            return this;
        }

        public Builder effects(List<EffectApplication> effects) {
            this.effects = effects;
            return this;
        }

        public Builder staminaRecover(float staminaRecover) {
            this.staminaRecover = staminaRecover;
            return this;
        }

        public Builder extraStaminaCost(float extraStaminaCost) {
            this.extraStaminaCost = extraStaminaCost;
            return this;
        }

        public Builder durabilityLoss(int min, int max) {
            this.durabilityLossMin = min;
            this.durabilityLossMax = max;
            return this;
        }

        public Builder healthBonusPercent(float percent) {
            this.healthBonusPercent = percent;
            return this;
        }

        public Builder staminaBonusPercent(float percent) {
            this.staminaBonusPercent = percent;
            return this;
        }

        public Builder staminaBonusFlat(float flat) {
            this.staminaBonusFlat = flat;
            return this;
        }

        public Builder staminaRegenPerSecond(float regen) {
            this.staminaRegenPerSecond = regen;
            return this;
        }

        public Builder staminaRegenPerInterval(int tickInterval, float amount) {
            this.staminaRegenTickInterval = tickInterval;
            this.staminaRegenPerInterval = amount;
            return this;
        }

        public Builder critBonus(float critBonus) {
            this.critBonus = critBonus;
            return this;
        }

        public Builder durabilityPerSecond(int durabilityPerSecond) {
            this.durabilityPerSecond = durabilityPerSecond;
            return this;
        }

        public Builder healthThreshold(float threshold) {
            this.healthThreshold = threshold;
            return this;
        }

        public Builder consumeOnTrigger(boolean consume) {
            this.consumeOnTrigger = consume;
            return this;
        }

        public Builder specialAction(SpecialAction action) {
            this.specialAction = action;
            return this;
        }

        public Builder specialAction(SpecialAction action, float value) {
            this.specialAction = action;
            this.specialActionValue = value;
            return this;
        }

        public Builder specialAction(SpecialAction action, float value, float value2) {
            this.specialAction = action;
            this.specialActionValue = value;
            this.specialActionValue2 = value2;
            return this;
        }

        public ItemEventEntry build() {
            return new ItemEventEntry(this);
        }
    }
}
