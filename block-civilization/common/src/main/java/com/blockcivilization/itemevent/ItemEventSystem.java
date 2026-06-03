package com.blockcivilization.itemevent;

import com.blockcivilization.config.StaminaConfig;
import com.blockcivilization.stamina.StaminaData;
import com.blockcivilization.stamina.StaminaManager;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;

import java.util.*;

public class ItemEventSystem {
    private static final Map<UUID, Set<String>> activePassiveItems = new HashMap<>();
    private static final Map<UUID, Integer> tickCounters = new HashMap<>();
    private static final Map<UUID, Float> playerCritBonuses = new HashMap<>();

    public static void onPlayerTick(ServerPlayer player) {
        if (player.isCreative() || player.isSpectator()) return;

        UUID playerId = player.getUUID();
        int tick = tickCounters.getOrDefault(playerId, 0) + 1;
        tickCounters.put(playerId, tick);

        Set<String> currentItems = detectPassiveItems(player);
        Set<String> previousItems = activePassiveItems.getOrDefault(playerId, Set.of());

        Set<String> removed = new HashSet<>(previousItems);
        removed.removeAll(currentItems);

        Set<String> added = new HashSet<>(currentItems);
        added.removeAll(previousItems);

        for (String itemId : removed) {
            removeHealthModifier(player, itemId);
        }
        for (String itemId : added) {
            applyHealthModifier(player, itemId);
        }

        recalculateStaminaBonus(player, currentItems);

        activePassiveItems.put(playerId, currentItems);

        processPassiveTickEffects(player, currentItems, tick);

        updateCritBonus(player, currentItems);
    }

    public static void onPlayerAttack(ServerPlayer player, LivingEntity target) {
        if (player.isCreative() || player.isSpectator()) return;

        ItemStack weapon = player.getMainHandItem();
        String weaponId = getItemId(weapon);

        List<ItemEventEntry> attackEntries = ItemEventConfig.getEntriesByItemAndType(weaponId, ItemEventType.ON_ATTACK);
        for (ItemEventEntry entry : attackEntries) {
            processAttackEvent(player, target, entry, weapon);
        }

        List<ItemEventEntry> offhandEntries = ItemEventConfig.getEntriesByType(ItemEventType.ON_OFFHAND_ATTACK);
        for (ItemEventEntry entry : offhandEntries) {
            if (hasItemInOffhand(player, entry.itemId)) {
                processOffhandAttackEvent(player, target, entry);
            }
        }
    }

    public static void onPlayerHurt(ServerPlayer player, float damageAmount) {
        if (player.isCreative() || player.isSpectator()) return;

        List<ItemEventEntry> lowHealthEntries = ItemEventConfig.getEntriesByType(ItemEventType.ON_LOW_HEALTH);
        for (ItemEventEntry entry : lowHealthEntries) {
            if (hasItemInOffhand(player, entry.itemId)) {
                if (player.getHealth() < entry.healthThreshold) {
                    triggerLowHealthEvent(player, entry);
                }
            }
        }
    }

    public static void onPlayerLogout(ServerPlayer player) {
        UUID playerId = player.getUUID();
        Set<String> active = activePassiveItems.remove(playerId);
        if (active != null) {
            for (String itemId : active) {
                removeHealthModifier(player, itemId);
            }
        }
        StaminaData data = StaminaManager.getStaminaData(player);
        data.setMaxStaminaBonus(0);
        tickCounters.remove(playerId);
        playerCritBonuses.remove(playerId);
    }

    public static void onPlayerRespawn(ServerPlayer player) {
        UUID playerId = player.getUUID();
        activePassiveItems.remove(playerId);
        tickCounters.remove(playerId);
        playerCritBonuses.remove(playerId);
    }

    public static float getCritBonus(ServerPlayer player) {
        return playerCritBonuses.getOrDefault(player.getUUID(), 0.0F);
    }

    private static Set<String> detectPassiveItems(ServerPlayer player) {
        Set<String> items = new HashSet<>();
        List<ItemEventEntry> passiveEntries = ItemEventConfig.getEntriesByType(ItemEventType.PASSIVE);
        for (ItemEventEntry entry : passiveEntries) {
            if (hasItemInOffhand(player, entry.itemId)) {
                items.add(entry.itemId);
            }
        }
        return items;
    }

    private static boolean hasItemInOffhand(ServerPlayer player, String itemId) {
        return isItemId(player.getOffhandItem(), itemId);
    }

    private static boolean isItemId(ItemStack stack, String itemId) {
        if (stack.isEmpty()) return false;
        return itemId.equals(getItemId(stack));
    }

    public static String getItemId(ItemStack stack) {
        if (stack.isEmpty()) return "";
        Identifier id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if ("block_civilization".equals(id.getNamespace())) {
            return id.getPath();
        }
        return "";
    }

    private static void processAttackEvent(ServerPlayer player, LivingEntity target, ItemEventEntry entry, ItemStack weapon) {
        if (entry.chance < 1.0F && player.getRandom().nextFloat() >= entry.chance) return;

        for (EffectApplication effect : entry.effects) {
            target.addEffect(new MobEffectInstance(effect.effect, effect.duration, effect.amplifier));
        }

        if (entry.specialAction != SpecialAction.NONE) {
            executeSpecialAction(player, target, entry, weapon);
        }

        if (entry.staminaRecover > 0) {
            StaminaData data = StaminaManager.getStaminaData(player);
            data.regenStamina(entry.staminaRecover);
        }

        if (entry.extraStaminaCost > 0) {
            StaminaData data = StaminaManager.getStaminaData(player);
            data.forceConsumeStamina(entry.extraStaminaCost);
        }
    }

    private static void processOffhandAttackEvent(ServerPlayer player, LivingEntity target, ItemEventEntry entry) {
        if (entry.chance < 1.0F && player.getRandom().nextFloat() >= entry.chance) return;

        for (EffectApplication effect : entry.effects) {
            target.addEffect(new MobEffectInstance(effect.effect, effect.duration, effect.amplifier));
        }

        if (entry.specialAction != SpecialAction.NONE) {
            executeSpecialAction(player, target, entry, ItemStack.EMPTY);
        }
    }

    private static void executeSpecialAction(ServerPlayer player, LivingEntity target, ItemEventEntry entry, ItemStack weapon) {
        switch (entry.specialAction) {
            case FIRE -> {
                int seconds = (int) entry.specialActionValue;
                target.igniteForSeconds(seconds);
            }
            case TELEPORT_RANDOM -> {
                double range = 8.0;
                double newX = target.getX() + (target.getRandom().nextDouble() - 0.5) * range * 2;
                double newZ = target.getZ() + (target.getRandom().nextDouble() - 0.5) * range * 2;
                target.teleportTo(newX, target.getY(), newZ);
            }
            case TELEPORT_UP -> {
                float blocks = entry.specialActionValue;
                target.teleportTo(target.getX(), target.getY() + blocks, target.getZ());
            }
            case AOE_SAME_TYPE -> {
                float range = entry.specialActionValue;
                float maxDamage = entry.specialActionValue2;
                float minDamage = 1.0F;
                Class<? extends LivingEntity> targetType = target.getClass();
                AABB searchBox = target.getBoundingBox().inflate(range);
                List<LivingEntity> nearby = target.level().getEntitiesOfClass(
                        LivingEntity.class, searchBox,
                        e -> e != target && e.isAlive() && targetType.isInstance(e) && e != player
                );
                for (LivingEntity entity : nearby) {
                    float damage = minDamage + player.getRandom().nextFloat() * (maxDamage - minDamage);
                    entity.hurt(player.level().damageSources().playerAttack(player), damage);
                }
            }
            case DURABILITY_LOSS -> {
                if (!weapon.isEmpty()) {
                    int loss = player.getRandom().nextIntBetweenInclusive(entry.durabilityLossMin, entry.durabilityLossMax);
                    if (loss > 0) {
                        weapon.hurtAndBreak(loss, player, EquipmentSlot.MAINHAND);
                    }
                }
            }
            case NONE -> {}
        }
    }

    private static void applyHealthModifier(ServerPlayer player, String itemId) {
        List<ItemEventEntry> entries = ItemEventConfig.getEntriesByItemAndType(itemId, ItemEventType.PASSIVE);
        for (ItemEventEntry entry : entries) {
            if (entry.healthBonusPercent > 0) {
                AttributeInstance attr = player.getAttribute(Attributes.MAX_HEALTH);
                if (attr == null) return;

                Identifier modifierId = Identifier.fromNamespaceAndPath("block_civilization", "item_" + itemId + "_health");
                if (attr.getModifier(modifierId) != null) return;

                float baseHealth = (float) player.getAttributeBaseValue(Attributes.MAX_HEALTH);
                float bonus = baseHealth * entry.healthBonusPercent;

                attr.addPermanentModifier(new AttributeModifier(
                        modifierId, bonus, AttributeModifier.Operation.ADD_VALUE
                ));

                if (player.getHealth() > player.getMaxHealth()) {
                    player.setHealth(player.getMaxHealth());
                }
            }
        }
    }

    private static void removeHealthModifier(ServerPlayer player, String itemId) {
        AttributeInstance attr = player.getAttribute(Attributes.MAX_HEALTH);
        if (attr == null) return;

        Identifier modifierId = Identifier.fromNamespaceAndPath("block_civilization", "item_" + itemId + "_health");
        if (attr.getModifier(modifierId) != null) {
            attr.removeModifier(modifierId);
            if (player.getHealth() > player.getMaxHealth()) {
                player.setHealth(player.getMaxHealth());
            }
        }
    }

    private static void recalculateStaminaBonus(ServerPlayer player, Set<String> activeItems) {
        float baseMaxStamina = StaminaConfig.getMaxStamina();
        float totalBonus = 0;

        for (String itemId : activeItems) {
            List<ItemEventEntry> entries = ItemEventConfig.getEntriesByItemAndType(itemId, ItemEventType.PASSIVE);
            for (ItemEventEntry entry : entries) {
                totalBonus += baseMaxStamina * entry.staminaBonusPercent;
                totalBonus += entry.staminaBonusFlat;
            }
        }

        StaminaData data = StaminaManager.getStaminaData(player);
        data.setMaxStaminaBonus(totalBonus);
    }

    private static void processPassiveTickEffects(ServerPlayer player, Set<String> activeItems, int tick) {
        for (String itemId : activeItems) {
            List<ItemEventEntry> entries = ItemEventConfig.getEntriesByItemAndType(itemId, ItemEventType.PASSIVE);
            for (ItemEventEntry entry : entries) {
                if (entry.staminaRegenPerSecond > 0 && tick % 20 == 0) {
                    StaminaData data = StaminaManager.getStaminaData(player);
                    data.regenStamina(entry.staminaRegenPerSecond);
                }

                if (entry.staminaRegenTickInterval > 0 && tick % entry.staminaRegenTickInterval == 0) {
                    StaminaData data = StaminaManager.getStaminaData(player);
                    data.regenStamina(entry.staminaRegenPerInterval);
                }

                if (entry.durabilityPerSecond != 0 && tick % 20 == 0) {
                    ItemStack targetStack = findItemStack(player, itemId);
                    if (!targetStack.isEmpty() && entry.durabilityPerSecond < 0) {
                        int loss = Math.abs(entry.durabilityPerSecond);
                        targetStack.hurtAndBreak(loss, player, EquipmentSlot.OFFHAND);
                    }
                }

                if (!entry.effects.isEmpty() && tick % 100 == 0) {
                    for (EffectApplication effect : entry.effects) {
                        player.addEffect(new MobEffectInstance(effect.effect, effect.duration + 40, effect.amplifier));
                    }
                }
            }
        }
    }

    private static ItemStack findItemStack(ServerPlayer player, String itemId) {
        if (isItemId(player.getOffhandItem(), itemId)) return player.getOffhandItem();
        return ItemStack.EMPTY;
    }

    private static void updateCritBonus(ServerPlayer player, Set<String> activeItems) {
        float totalCrit = 0;

        ItemStack weapon = player.getMainHandItem();
        String weaponId = getItemId(weapon);
        List<ItemEventEntry> weaponEntries = ItemEventConfig.getEntriesByItemAndType(weaponId, ItemEventType.ON_ATTACK);
        for (ItemEventEntry entry : weaponEntries) {
            totalCrit += entry.critBonus;
        }

        for (String itemId : activeItems) {
            List<ItemEventEntry> entries = ItemEventConfig.getEntriesByItemAndType(itemId, ItemEventType.PASSIVE);
            for (ItemEventEntry entry : entries) {
                totalCrit += entry.critBonus;
            }
        }

        playerCritBonuses.put(player.getUUID(), totalCrit);
    }

    private static void triggerLowHealthEvent(ServerPlayer player, ItemEventEntry entry) {
        if (entry.consumeOnTrigger) {
            ItemStack stack = findItemStack(player, entry.itemId);
            if (!stack.isEmpty()) {
                stack.shrink(1);
            }
        }
    }
}
