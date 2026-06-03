package com.blockcivilization.armor;

import com.blockcivilization.config.SetEffectConfig;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.Identifier;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class SetEffectManager {
    private static final Map<UUID, String> activeSetEffects = new HashMap<>();

    private static final Map<String, AttributeModifier> healthModifiers = new HashMap<>();
    private static final Map<String, AttributeModifier> armorModifiers = new HashMap<>();
    private static final Map<String, AttributeModifier> toughnessModifiers = new HashMap<>();
    private static final Map<String, AttributeModifier> damageModifiers = new HashMap<>();
    private static final Map<String, AttributeModifier> speedModifiers = new HashMap<>();

    static {
        initModifiers();
    }

    private static void initModifiers() {
        for (Map.Entry<String, SetEffectConfig.SetBonus> entry : SetEffectConfig.getAllBonuses().entrySet()) {
            String setId = entry.getKey();
            SetEffectConfig.SetBonus bonus = entry.getValue();

            if (bonus.maxHealthBonus != 0) {
                healthModifiers.put(setId, new AttributeModifier(
                    Identifier.fromNamespaceAndPath("block_civilization", setId + "_set_health"),
                    bonus.maxHealthBonus,
                    AttributeModifier.Operation.ADD_VALUE
                ));
            }
            if (bonus.armorBonus != 0) {
                armorModifiers.put(setId, new AttributeModifier(
                    Identifier.fromNamespaceAndPath("block_civilization", setId + "_set_armor"),
                    bonus.armorBonus,
                    AttributeModifier.Operation.ADD_VALUE
                ));
            }
            if (bonus.armorToughnessBonus != 0) {
                toughnessModifiers.put(setId, new AttributeModifier(
                    Identifier.fromNamespaceAndPath("block_civilization", setId + "_set_toughness"),
                    bonus.armorToughnessBonus,
                    AttributeModifier.Operation.ADD_VALUE
                ));
            }
            if (bonus.attackDamageBonus != 0) {
                damageModifiers.put(setId, new AttributeModifier(
                    Identifier.fromNamespaceAndPath("block_civilization", setId + "_set_damage"),
                    bonus.attackDamageBonus,
                    AttributeModifier.Operation.ADD_VALUE
                ));
            }
            if (bonus.movementSpeedBonus != 0) {
                speedModifiers.put(setId, new AttributeModifier(
                    Identifier.fromNamespaceAndPath("block_civilization", setId + "_set_speed"),
                    bonus.movementSpeedBonus,
                    AttributeModifier.Operation.ADD_VALUE
                ));
            }
        }
    }

    public static void checkSetEffects(Player player) {
        String currentSet = detectFullSet(player);
        UUID playerId = player.getUUID();
        String previousSet = activeSetEffects.get(playerId);

        if (!currentSet.equals(previousSet)) {
            if (previousSet != null) {
                removeSetEffect(player, previousSet);
            }
            if (!currentSet.isEmpty()) {
                applySetEffect(player, currentSet);
            }
            activeSetEffects.put(playerId, currentSet);
        }
    }

    private static String detectFullSet(Player player) {
        ItemStack helmet = player.getItemBySlot(EquipmentSlot.HEAD);
        ItemStack chestplate = player.getItemBySlot(EquipmentSlot.CHEST);
        ItemStack leggings = player.getItemBySlot(EquipmentSlot.LEGS);
        ItemStack boots = player.getItemBySlot(EquipmentSlot.FEET);

        if (isSteelSet(helmet, chestplate, leggings, boots)) {
            return "steel";
        }

        return "";
    }

    private static boolean isSteelSet(ItemStack helmet, ItemStack chestplate, ItemStack leggings, ItemStack boots) {
        return isSteelArmor(helmet) && isSteelArmor(chestplate) && isSteelArmor(leggings) && isSteelArmor(boots);
    }

    private static boolean isSteelArmor(ItemStack stack) {
        if (stack.isEmpty()) return false;
        Item item = stack.getItem();
        String itemId = item.toString();
        return itemId.startsWith("block_civilization:steel_") &&
               (itemId.endsWith("_helmet") || itemId.endsWith("_chestplate") ||
                itemId.endsWith("_leggings") || itemId.endsWith("_boots"));
    }

    private static void applySetEffect(Player player, String setId) {
        SetEffectConfig.SetBonus bonus = SetEffectConfig.getBonus(setId);
        if (bonus == null) return;

        AttributeModifier healthMod = healthModifiers.get(setId);
        if (healthMod != null && bonus.maxHealthBonus != 0) {
            var attr = player.getAttribute(Attributes.MAX_HEALTH);
            if (attr != null && attr.getModifier(healthMod.id()) == null) {
                attr.addPermanentModifier(healthMod);
            }
        }

        AttributeModifier armorMod = armorModifiers.get(setId);
        if (armorMod != null && bonus.armorBonus != 0) {
            var attr = player.getAttribute(Attributes.ARMOR);
            if (attr != null && attr.getModifier(armorMod.id()) == null) {
                attr.addPermanentModifier(armorMod);
            }
        }

        AttributeModifier toughnessMod = toughnessModifiers.get(setId);
        if (toughnessMod != null && bonus.armorToughnessBonus != 0) {
            var attr = player.getAttribute(Attributes.ARMOR_TOUGHNESS);
            if (attr != null && attr.getModifier(toughnessMod.id()) == null) {
                attr.addPermanentModifier(toughnessMod);
            }
        }

        AttributeModifier damageMod = damageModifiers.get(setId);
        if (damageMod != null && bonus.attackDamageBonus != 0) {
            var attr = player.getAttribute(Attributes.ATTACK_DAMAGE);
            if (attr != null && attr.getModifier(damageMod.id()) == null) {
                attr.addPermanentModifier(damageMod);
            }
        }

        AttributeModifier speedMod = speedModifiers.get(setId);
        if (speedMod != null && bonus.movementSpeedBonus != 0) {
            var attr = player.getAttribute(Attributes.MOVEMENT_SPEED);
            if (attr != null && attr.getModifier(speedMod.id()) == null) {
                attr.addPermanentModifier(speedMod);
            }
        }
    }

    private static void removeSetEffect(Player player, String setId) {
        AttributeModifier healthMod = healthModifiers.get(setId);
        if (healthMod != null) {
            var attr = player.getAttribute(Attributes.MAX_HEALTH);
            if (attr != null) {
                float oldMaxHealth = player.getMaxHealth();
                float currentHealth = player.getHealth();
                
                attr.removeModifier(healthMod.id());
                
                float newMaxHealth = player.getMaxHealth();
                if (currentHealth > newMaxHealth) {
                    player.setHealth(newMaxHealth);
                }
            }
        }

        AttributeModifier armorMod = armorModifiers.get(setId);
        if (armorMod != null) {
            var attr = player.getAttribute(Attributes.ARMOR);
            if (attr != null) {
                attr.removeModifier(armorMod.id());
            }
        }

        AttributeModifier toughnessMod = toughnessModifiers.get(setId);
        if (toughnessMod != null) {
            var attr = player.getAttribute(Attributes.ARMOR_TOUGHNESS);
            if (attr != null) {
                attr.removeModifier(toughnessMod.id());
            }
        }

        AttributeModifier damageMod = damageModifiers.get(setId);
        if (damageMod != null) {
            var attr = player.getAttribute(Attributes.ATTACK_DAMAGE);
            if (attr != null) {
                attr.removeModifier(damageMod.id());
            }
        }

        AttributeModifier speedMod = speedModifiers.get(setId);
        if (speedMod != null) {
            var attr = player.getAttribute(Attributes.MOVEMENT_SPEED);
            if (attr != null) {
                attr.removeModifier(speedMod.id());
            }
        }
    }

    public static void onPlayerTick(Player player) {
        checkSetEffects(player);
    }

    public static void onPlayerLogout(Player player) {
        activeSetEffects.remove(player.getUUID());
    }

    public static void onPlayerRespawn(Player player) {
        activeSetEffects.remove(player.getUUID());
        checkSetEffects(player);
    }
}
