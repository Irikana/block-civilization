package com.blockcivilization.itemevent;

import net.minecraft.world.effect.MobEffects;

import java.util.List;

public class ItemEventConfig {
    private static final List<ItemEventEntry> ENTRIES = List.of(
            ItemEventEntry.builder("flamie", ItemEventType.ON_ATTACK)
                    .specialAction(SpecialAction.FIRE, 5.0F)
                    .build(),

            ItemEventEntry.builder("flamie", ItemEventType.ON_OFFHAND_ATTACK)
                    .specialAction(SpecialAction.FIRE, 2.0F)
                    .build(),

            ItemEventEntry.builder("the_forest", ItemEventType.ON_ATTACK)
                    .effects(new EffectApplication(MobEffects.POISON, 60))
                    .staminaRecover(2.0F)
                    .build(),

            ItemEventEntry.builder("desert_walker", ItemEventType.ON_ATTACK)
                    .chance(0.5F)
                    .effects(new EffectApplication(MobEffects.SLOWNESS, 20))
                    .build(),

            ItemEventEntry.builder("desert_scythe", ItemEventType.ON_ATTACK)
                    .chance(0.25F)
                    .effects(new EffectApplication(MobEffects.SLOWNESS, 100))
                    .build(),

            ItemEventEntry.builder("ender_pearl_sword", ItemEventType.ON_ATTACK)
                    .specialAction(SpecialAction.TELEPORT_RANDOM)
                    .build(),

            ItemEventEntry.builder("ender_pearl_sword", ItemEventType.ON_OFFHAND_ATTACK)
                    .specialAction(SpecialAction.TELEPORT_UP, 4.0F)
                    .build(),

            ItemEventEntry.builder("duty_ice", ItemEventType.ON_ATTACK)
                    .chance(0.25F)
                    .effects(new EffectApplication(MobEffects.SLOWNESS, 200, 1))
                    .build(),

            ItemEventEntry.builder("pioneer", ItemEventType.ON_ATTACK)
                    .chance(0.25F)
                    .effects(new EffectApplication(MobEffects.SLOWNESS, 100, 2))
                    .extraStaminaCost(5.0F)
                    .build(),

            ItemEventEntry.builder("selfish", ItemEventType.ON_ATTACK)
                    .chance(0.25F)
                    .effects(new EffectApplication(MobEffects.WEAKNESS, 100))
                    .build(),

            ItemEventEntry.builder("black_dagger", ItemEventType.ON_ATTACK)
                    .chance(0.25F)
                    .effects(new EffectApplication(MobEffects.WITHER, 40))
                    .critBonus(0.5F)
                    .build(),

            ItemEventEntry.builder("white_golden_sword", ItemEventType.ON_ATTACK)
                    .specialAction(SpecialAction.DURABILITY_LOSS)
                    .durabilityLoss(0, 2)
                    .build(),

            ItemEventEntry.builder("desert_snow", ItemEventType.ON_ATTACK)
                    .chance(0.5F)
                    .effects(
                            new EffectApplication(MobEffects.WEAKNESS, 60),
                            new EffectApplication(MobEffects.SLOWNESS, 20, 2)
                    )
                    .build(),

            ItemEventEntry.builder("tina", ItemEventType.ON_ATTACK)
                    .specialAction(SpecialAction.AOE_SAME_TYPE, 5.0F, 5.0F)
                    .build(),

            ItemEventEntry.builder("golden_phantom_membrane", ItemEventType.PASSIVE)
                    .effects(new EffectApplication(MobEffects.SLOW_FALLING, 400, 0))
                    .staminaBonusFlat(20)
                    .durabilityPerSecond(-1)
                    .build(),

            ItemEventEntry.builder("life_stone", ItemEventType.PASSIVE)
                    .healthBonusPercent(0.5F)
                    .build(),

            ItemEventEntry.builder("spider_leg", ItemEventType.PASSIVE)
                    .staminaRegenPerInterval(5, 1.0F)
                    .build(),

            ItemEventEntry.builder("statue_totem", ItemEventType.PASSIVE)
                    .healthBonusPercent(0.25F)
                    .staminaBonusPercent(0.8F)
                    .staminaRegenPerInterval(10, 1.0F)
                    .critBonus(0.25F)
                    .build(),

            ItemEventEntry.builder("statue_totem", ItemEventType.ON_LOW_HEALTH)
                    .healthThreshold(4.0F)
                    .consumeOnTrigger(true)
                    .build(),

            ItemEventEntry.builder("desert_pyramid_pearl", ItemEventType.PASSIVE)
                    .staminaBonusPercent(1.0F)
                    .healthBonusPercent(0.5F)
                    .staminaRegenPerSecond(8.0F)
                    .build(),

            ItemEventEntry.builder("desert_pyramid_eye", ItemEventType.PASSIVE)
                    .staminaBonusPercent(0.5F)
                    .staminaRegenPerSecond(4.0F)
                    .critBonus(0.3F)
                    .build()
    );

    public static List<ItemEventEntry> getEntries() {
        return ENTRIES;
    }

    public static List<ItemEventEntry> getEntriesByType(ItemEventType type) {
        return ENTRIES.stream()
                .filter(e -> e.eventType == type)
                .toList();
    }

    public static List<ItemEventEntry> getEntriesByItem(String itemId) {
        return ENTRIES.stream()
                .filter(e -> e.itemId.equals(itemId))
                .toList();
    }

    public static List<ItemEventEntry> getEntriesByItemAndType(String itemId, ItemEventType type) {
        return ENTRIES.stream()
                .filter(e -> e.itemId.equals(itemId) && e.eventType == type)
                .toList();
    }
}
