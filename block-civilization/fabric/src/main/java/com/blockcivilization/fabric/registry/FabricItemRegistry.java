package com.blockcivilization.fabric.registry;

import com.blockcivilization.config.WeaponConfig;
import com.blockcivilization.item.*;
import com.blockcivilization.util.LoreHelper;
import net.minecraft.world.item.*;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

import java.util.LinkedHashMap;
import java.util.Map;

public class FabricItemRegistry {
    private static final Map<String, Item> REGISTERED_ITEMS = new LinkedHashMap<>();

    public static void register() {
        registerMaterials();
        registerDaggers();
        registerScythes();
        registerSpecialWeapons();
        registerArmor();
        registerAccessories();
        registerCurrency();
        registerFood();
        registerCreativeTabs();
    }

    private static Item.Properties props(String name) {
        return new Item.Properties().setId(ResourceKey.create(BuiltInRegistries.ITEM.key(), Identifier.fromNamespaceAndPath("block_civilization", name)));
    }

    private static Item.Properties propsWithLore(String name) {
        ItemLore lore = LoreHelper.createLore(name);
        if (lore.lines().isEmpty()) {
            return props(name);
        }
        return props(name).component(DataComponents.LORE, lore);
    }

    private static void registerItem(String name, Item item) {
        Registry.register(BuiltInRegistries.ITEM, Identifier.fromNamespaceAndPath("block_civilization", name), item);
        REGISTERED_ITEMS.put(name, item);
    }

    private static void registerMaterials() {
        registerItem("steel_ingot", new Item(props("steel_ingot")));
    }

    private static void registerDaggers() {
        registerItem("wooden_dagger", new DaggerItem(ToolMaterial.WOOD, propsWithLore("wooden_dagger").durability(50)));
        registerItem("stone_dagger", new DaggerItem(ToolMaterial.STONE, propsWithLore("stone_dagger").durability(100)));
        registerItem("copper_dagger", new DaggerItem(ToolMaterial.COPPER, propsWithLore("copper_dagger").durability(120)));
        registerItem("iron_dagger", new DaggerItem(ToolMaterial.IRON, propsWithLore("iron_dagger").durability(210)));
        registerItem("golden_dagger", new DaggerItem(ToolMaterial.GOLD, propsWithLore("golden_dagger").durability(40)));
        registerItem("diamond_dagger", new DaggerItem(ToolMaterial.DIAMOND, propsWithLore("diamond_dagger").durability(1300)));
        registerItem("netherite_dagger", new DaggerItem(ToolMaterial.NETHERITE, propsWithLore("netherite_dagger").durability(1700).fireResistant()));
        registerItem("steel_dagger", new DaggerItem(BCToolMaterials.STEEL, propsWithLore("steel_dagger").durability(1000)));
    }

    private static void registerScythes() {
        registerItem("wooden_scythe", new ScytheItem(ToolMaterial.WOOD, propsWithLore("wooden_scythe").durability(90)));
        registerItem("stone_scythe", new ScytheItem(ToolMaterial.STONE, propsWithLore("stone_scythe").durability(180)));
        registerItem("copper_scythe", new ScytheItem(ToolMaterial.COPPER, propsWithLore("copper_scythe").durability(200)));
        registerItem("iron_scythe", new ScytheItem(ToolMaterial.IRON, propsWithLore("iron_scythe").durability(375)));
        registerItem("golden_scythe", new ScytheItem(ToolMaterial.GOLD, propsWithLore("golden_scythe").durability(60)));
        registerItem("diamond_scythe", new ScytheItem(ToolMaterial.DIAMOND, propsWithLore("diamond_scythe").durability(2343)));
        registerItem("netherite_scythe", new ScytheItem(ToolMaterial.NETHERITE, propsWithLore("netherite_scythe").durability(3046).fireResistant()));
        registerItem("steel_scythe", new ScytheItem(BCToolMaterials.STEEL, propsWithLore("steel_scythe").durability(1800)));
    }

    private static Item createSword(String name, ToolMaterial material, Item.Properties p) {
        WeaponConfig.WeaponStats stats = WeaponConfig.getStats(name);
        float damageBonus = stats.damage - 1.0F - material.attackDamageBonus();
        return new Item(material.applySwordProperties(p, damageBonus, stats.attackSpeed));
    }

    private static void registerSpecialWeapons() {
        registerItem("steel_sword", createSword("steel_sword", BCToolMaterials.STEEL, propsWithLore("steel_sword").durability(1200)));
        registerItem("toy_sword", createSword("toy_sword", ToolMaterial.WOOD, propsWithLore("toy_sword").durability(30)));
        registerItem("black_dagger", new DaggerItem(ToolMaterial.IRON, propsWithLore("black_dagger").durability(150)));
        registerItem("flamie", createSword("flamie", ToolMaterial.IRON, propsWithLore("flamie").durability(300)));
        registerItem("the_forest", createSword("the_forest", ToolMaterial.IRON, propsWithLore("the_forest").durability(400)));
        registerItem("ender_pearl_sword", createSword("ender_pearl_sword", ToolMaterial.IRON, propsWithLore("ender_pearl_sword").durability(500)));
        registerItem("duty_ice", createSword("duty_ice", ToolMaterial.IRON, propsWithLore("duty_ice").durability(450)));
        registerItem("pioneer", createSword("pioneer", ToolMaterial.DIAMOND, propsWithLore("pioneer").durability(2000)));
        registerItem("selfish", createSword("selfish", ToolMaterial.IRON, propsWithLore("selfish").durability(350)));
        registerItem("white_golden_sword", createSword("white_golden_sword", ToolMaterial.GOLD, propsWithLore("white_golden_sword").durability(100)));
        registerItem("desert_walker", createSword("desert_walker", ToolMaterial.IRON, propsWithLore("desert_walker").durability(300)));
        registerItem("desert_scythe", new ScytheItem(ToolMaterial.IRON, propsWithLore("desert_scythe").durability(400)));
        registerItem("desert_snow", createSword("desert_snow", ToolMaterial.IRON, propsWithLore("desert_snow").durability(350)));
        registerItem("tina", createSword("tina", ToolMaterial.DIAMOND, propsWithLore("tina").durability(3000)));
    }

    private static void registerArmor() {
        registerItem("steel_helmet", new Item(propsWithLore("steel_helmet").humanoidArmor(BCArmorMaterials.STEEL, ArmorType.HELMET).durability(ArmorType.HELMET.getDurability(15))));
        registerItem("steel_chestplate", new Item(propsWithLore("steel_chestplate").humanoidArmor(BCArmorMaterials.STEEL, ArmorType.CHESTPLATE).durability(ArmorType.CHESTPLATE.getDurability(15))));
        registerItem("steel_leggings", new Item(propsWithLore("steel_leggings").humanoidArmor(BCArmorMaterials.STEEL, ArmorType.LEGGINGS).durability(ArmorType.LEGGINGS.getDurability(15))));
        registerItem("steel_boots", new Item(propsWithLore("steel_boots").humanoidArmor(BCArmorMaterials.STEEL, ArmorType.BOOTS).durability(ArmorType.BOOTS.getDurability(15))));
    }

    private static void registerAccessories() {
        registerItem("life_stone", new Item(propsWithLore("life_stone").stacksTo(1)));
        registerItem("spider_leg", new Item(propsWithLore("spider_leg").stacksTo(1)));
        registerItem("statue_totem", new Item(propsWithLore("statue_totem").stacksTo(1)));
        registerItem("golden_phantom_membrane", new Item(propsWithLore("golden_phantom_membrane").stacksTo(1).durability(300)));
        registerItem("desert_pyramid_shard", new Item(propsWithLore("desert_pyramid_shard").stacksTo(16)));
        registerItem("desert_pyramid_pearl", new Item(propsWithLore("desert_pyramid_pearl").stacksTo(1)));
        registerItem("desert_pyramid_eye", new Item(propsWithLore("desert_pyramid_eye").stacksTo(1)));
    }

    private static void registerCurrency() {
        registerItem("wooden_coin", new Item(propsWithLore("wooden_coin").stacksTo(64)));
        registerItem("stone_coin", new Item(propsWithLore("stone_coin").stacksTo(64)));
        registerItem("silver_coin", new Item(propsWithLore("silver_coin").stacksTo(64)));
        registerItem("gold_coin", new Item(propsWithLore("gold_coin").stacksTo(64)));
        registerItem("diamond_coin", new Item(propsWithLore("diamond_coin").stacksTo(64)));
        registerItem("emerald_coin", new Item(propsWithLore("emerald_coin").stacksTo(64)));
        registerItem("ruby_coin", new Item(propsWithLore("ruby_coin").stacksTo(64)));
    }

    private static void registerFood() {
        registerItem("fat_apple", new Item(props("fat_apple").food(
                new FoodProperties(4, 1.2F, false),
                Consumable.builder().build()
        ).stacksTo(64)));
        registerItem("cooked_beef_super", new Item(props("cooked_beef_super").food(
                new FoodProperties(14, 1.2F, false),
                Consumable.builder().build()
        ).stacksTo(64)));
    }

    private static void registerCreativeTabs() {
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Identifier.fromNamespaceAndPath("block_civilization", "materials"),
                CreativeModeTab.builder(CreativeModeTab.Row.BOTTOM, 0)
                        .title(Component.translatable("itemGroup.block_civilization.materials"))
                        .icon(() -> new ItemStack(REGISTERED_ITEMS.get("steel_ingot")))
                        .displayItems((parameters, output) -> addItemsByPrefix(output, "steel_ingot"))
                        .build());

        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Identifier.fromNamespaceAndPath("block_civilization", "daggers"),
                CreativeModeTab.builder(CreativeModeTab.Row.BOTTOM, 1)
                        .title(Component.translatable("itemGroup.block_civilization.daggers"))
                        .icon(() -> new ItemStack(REGISTERED_ITEMS.get("iron_dagger")))
                        .displayItems((parameters, output) -> addItemsBySuffix(output, "_dagger"))
                        .build());

        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Identifier.fromNamespaceAndPath("block_civilization", "scythes"),
                CreativeModeTab.builder(CreativeModeTab.Row.BOTTOM, 2)
                        .title(Component.translatable("itemGroup.block_civilization.scythes"))
                        .icon(() -> new ItemStack(REGISTERED_ITEMS.get("diamond_scythe")))
                        .displayItems((parameters, output) -> addItemsBySuffix(output, "_scythe"))
                        .build());

        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Identifier.fromNamespaceAndPath("block_civilization", "special_weapons"),
                CreativeModeTab.builder(CreativeModeTab.Row.BOTTOM, 3)
                        .title(Component.translatable("itemGroup.block_civilization.special_weapons"))
                        .icon(() -> new ItemStack(REGISTERED_ITEMS.get("netherite_scythe")))
                        .displayItems((parameters, output) -> {
                            String[] specialWeapons = {
                                    "steel_sword", "toy_sword", "black_dagger", "flamie", "the_forest",
                                    "ender_pearl_sword", "duty_ice", "pioneer", "selfish",
                                    "white_golden_sword", "desert_walker", "desert_scythe",
                                    "desert_snow", "tina"
                            };
                            for (String name : specialWeapons) {
                                Item item = REGISTERED_ITEMS.get(name);
                                if (item != null) output.accept(item);
                            }
                        })
                        .build());

        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Identifier.fromNamespaceAndPath("block_civilization", "armor"),
                CreativeModeTab.builder(CreativeModeTab.Row.BOTTOM, 4)
                        .title(Component.translatable("itemGroup.block_civilization.armor"))
                        .icon(() -> new ItemStack(REGISTERED_ITEMS.get("steel_chestplate")))
                        .displayItems((parameters, output) -> addItemsBySuffix(output, "_helmet", "_chestplate", "_leggings", "_boots"))
                        .build());

        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Identifier.fromNamespaceAndPath("block_civilization", "accessories"),
                CreativeModeTab.builder(CreativeModeTab.Row.BOTTOM, 5)
                        .title(Component.translatable("itemGroup.block_civilization.accessories"))
                        .icon(() -> new ItemStack(REGISTERED_ITEMS.get("statue_totem")))
                        .displayItems((parameters, output) -> {
                            String[] accessories = {
                                    "life_stone", "spider_leg", "statue_totem", "golden_phantom_membrane",
                                    "desert_pyramid_shard", "desert_pyramid_pearl", "desert_pyramid_eye"
                            };
                            for (String name : accessories) {
                                Item item = REGISTERED_ITEMS.get(name);
                                if (item != null) output.accept(item);
                            }
                        })
                        .build());

        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Identifier.fromNamespaceAndPath("block_civilization", "currency"),
                CreativeModeTab.builder(CreativeModeTab.Row.BOTTOM, 6)
                        .title(Component.translatable("itemGroup.block_civilization.currency"))
                        .icon(() -> new ItemStack(REGISTERED_ITEMS.get("gold_coin")))
                        .displayItems((parameters, output) -> addItemsBySuffix(output, "_coin"))
                        .build());

        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Identifier.fromNamespaceAndPath("block_civilization", "food"),
                CreativeModeTab.builder(CreativeModeTab.Row.BOTTOM, 7)
                        .title(Component.translatable("itemGroup.block_civilization.food"))
                        .icon(() -> new ItemStack(REGISTERED_ITEMS.get("cooked_beef_super")))
                        .displayItems((parameters, output) -> {
                            String[] foods = {"fat_apple", "cooked_beef_super"};
                            for (String name : foods) {
                                Item item = REGISTERED_ITEMS.get(name);
                                if (item != null) output.accept(item);
                            }
                        })
                        .build());
    }

    private static void addItemsByPrefix(CreativeModeTab.Output output, String... prefixes) {
        for (Map.Entry<String, Item> entry : REGISTERED_ITEMS.entrySet()) {
            for (String prefix : prefixes) {
                if (entry.getKey().equals(prefix)) {
                    output.accept(entry.getValue());
                    break;
                }
            }
        }
    }

    private static void addItemsBySuffix(CreativeModeTab.Output output, String... suffixes) {
        for (Map.Entry<String, Item> entry : REGISTERED_ITEMS.entrySet()) {
            for (String suffix : suffixes) {
                if (entry.getKey().endsWith(suffix)) {
                    output.accept(entry.getValue());
                    break;
                }
            }
        }
    }

    public static Item getItem(String name) {
        return REGISTERED_ITEMS.get(name);
    }
}
