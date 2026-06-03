package com.blockcivilization.neoforge.registry;

import com.blockcivilization.BlockCivilization;
import com.blockcivilization.config.WeaponConfig;
import com.blockcivilization.item.BCArmorMaterials;
import com.blockcivilization.item.BCToolMaterials;
import com.blockcivilization.item.DaggerItem;
import com.blockcivilization.item.ScytheItem;
import com.blockcivilization.util.LoreHelper;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.*;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.food.FoodProperties;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

public class NeoForgeItemRegistry {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(BlockCivilization.MOD_ID);
    private static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, BlockCivilization.MOD_ID);

    private static final Map<String, DeferredItem<Item>> REGISTERED_ITEMS = new LinkedHashMap<>();

    public static final Supplier<CreativeModeTab> MATERIALS_TAB = CREATIVE_MODE_TABS.register(
            "materials", () -> CreativeModeTab.builder(CreativeModeTab.Row.BOTTOM, 0)
                    .title(Component.translatable("itemGroup.block_civilization.materials"))
                    .icon(() -> new ItemStack(Items.IRON_INGOT))
                    .displayItems((parameters, output) -> addItemsByPrefix(output, "steel_ingot"))
                    .build());

    public static final Supplier<CreativeModeTab> DAGGERS_TAB = CREATIVE_MODE_TABS.register(
            "daggers", () -> CreativeModeTab.builder(CreativeModeTab.Row.BOTTOM, 1)
                    .title(Component.translatable("itemGroup.block_civilization.daggers"))
                    .icon(() -> new ItemStack(Items.IRON_SWORD))
                    .displayItems((parameters, output) -> addItemsBySuffix(output, "_dagger"))
                    .build());

    public static final Supplier<CreativeModeTab> SCYTHES_TAB = CREATIVE_MODE_TABS.register(
            "scythes", () -> CreativeModeTab.builder(CreativeModeTab.Row.BOTTOM, 2)
                    .title(Component.translatable("itemGroup.block_civilization.scythes"))
                    .icon(() -> new ItemStack(Items.DIAMOND_HOE))
                    .displayItems((parameters, output) -> addItemsBySuffix(output, "_scythe"))
                    .build());

    public static final Supplier<CreativeModeTab> SPECIAL_WEAPONS_TAB = CREATIVE_MODE_TABS.register(
            "special_weapons", () -> CreativeModeTab.builder(CreativeModeTab.Row.BOTTOM, 3)
                    .title(Component.translatable("itemGroup.block_civilization.special_weapons"))
                    .icon(() -> new ItemStack(Items.NETHERITE_SWORD))
                    .displayItems((parameters, output) -> {
                        String[] specialWeapons = {
                                "steel_sword", "toy_sword", "black_dagger", "flamie", "the_forest",
                                "ender_pearl_sword", "duty_ice", "pioneer", "selfish",
                                "white_golden_sword", "desert_walker", "desert_scythe",
                                "desert_snow", "tina"
                        };
                        for (String name : specialWeapons) {
                            DeferredItem<Item> item = REGISTERED_ITEMS.get(name);
                            if (item != null) output.accept(item.get());
                        }
                    })
                    .build());

    public static final Supplier<CreativeModeTab> ARMOR_TAB = CREATIVE_MODE_TABS.register(
            "armor", () -> CreativeModeTab.builder(CreativeModeTab.Row.BOTTOM, 4)
                    .title(Component.translatable("itemGroup.block_civilization.armor"))
                    .icon(() -> new ItemStack(Items.IRON_CHESTPLATE))
                    .displayItems((parameters, output) -> addItemsBySuffix(output, "_helmet", "_chestplate", "_leggings", "_boots"))
                    .build());

    public static final Supplier<CreativeModeTab> ACCESSORIES_TAB = CREATIVE_MODE_TABS.register(
            "accessories", () -> CreativeModeTab.builder(CreativeModeTab.Row.BOTTOM, 5)
                    .title(Component.translatable("itemGroup.block_civilization.accessories"))
                    .icon(() -> new ItemStack(Items.TOTEM_OF_UNDYING))
                    .displayItems((parameters, output) -> {
                        String[] accessories = {
                                "life_stone", "spider_leg", "statue_totem", "golden_phantom_membrane",
                                "desert_pyramid_shard", "desert_pyramid_pearl", "desert_pyramid_eye"
                        };
                        for (String name : accessories) {
                            DeferredItem<Item> item = REGISTERED_ITEMS.get(name);
                            if (item != null) output.accept(item.get());
                        }
                    })
                    .build());

    public static final Supplier<CreativeModeTab> CURRENCY_TAB = CREATIVE_MODE_TABS.register(
            "currency", () -> CreativeModeTab.builder(CreativeModeTab.Row.BOTTOM, 6)
                    .title(Component.translatable("itemGroup.block_civilization.currency"))
                    .icon(() -> new ItemStack(Items.EMERALD))
                    .displayItems((parameters, output) -> addItemsBySuffix(output, "_coin"))
                    .build());

    public static final Supplier<CreativeModeTab> FOOD_TAB = CREATIVE_MODE_TABS.register(
            "food", () -> CreativeModeTab.builder(CreativeModeTab.Row.BOTTOM, 7)
                    .title(Component.translatable("itemGroup.block_civilization.food"))
                    .icon(() -> new ItemStack(Items.COOKED_BEEF))
                    .displayItems((parameters, output) -> {
                        String[] foods = {"fat_apple", "cooked_beef_super"};
                        for (String name : foods) {
                            DeferredItem<Item> item = REGISTERED_ITEMS.get(name);
                            if (item != null) output.accept(item.get());
                        }
                    })
                    .build());

    public static void register(IEventBus modEventBus) {
        registerMaterials();
        registerDaggers();
        registerScythes();
        registerSpecialWeapons();
        registerArmor();
        registerAccessories();
        registerCurrency();
        registerFood();

        ITEMS.register(modEventBus);
        CREATIVE_MODE_TABS.register(modEventBus);
    }

    private static Item.Properties props(String name) {
        return new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(BlockCivilization.MOD_ID, name)));
    }

    private static Item.Properties propsWithLore(String name) {
        ItemLore lore = LoreHelper.createLore(name);
        if (lore.lines().isEmpty()) {
            return props(name);
        }
        return props(name).component(DataComponents.LORE, lore);
    }

    private static void registerMaterials() {
        registerItem("steel_ingot", () -> new Item(props("steel_ingot")));
    }

    private static void registerDaggers() {
        registerItem("wooden_dagger", () -> new DaggerItem(ToolMaterial.WOOD, propsWithLore("wooden_dagger").durability(50)));
        registerItem("stone_dagger", () -> new DaggerItem(ToolMaterial.STONE, propsWithLore("stone_dagger").durability(100)));
        registerItem("copper_dagger", () -> new DaggerItem(ToolMaterial.COPPER, propsWithLore("copper_dagger").durability(120)));
        registerItem("iron_dagger", () -> new DaggerItem(ToolMaterial.IRON, propsWithLore("iron_dagger").durability(210)));
        registerItem("golden_dagger", () -> new DaggerItem(ToolMaterial.GOLD, propsWithLore("golden_dagger").durability(40)));
        registerItem("diamond_dagger", () -> new DaggerItem(ToolMaterial.DIAMOND, propsWithLore("diamond_dagger").durability(1300)));
        registerItem("netherite_dagger", () -> new DaggerItem(ToolMaterial.NETHERITE, propsWithLore("netherite_dagger").durability(1700).fireResistant()));
        registerItem("steel_dagger", () -> new DaggerItem(BCToolMaterials.STEEL, propsWithLore("steel_dagger").durability(1000)));
    }

    private static void registerScythes() {
        registerItem("wooden_scythe", () -> new ScytheItem(ToolMaterial.WOOD, propsWithLore("wooden_scythe").durability(90)));
        registerItem("stone_scythe", () -> new ScytheItem(ToolMaterial.STONE, propsWithLore("stone_scythe").durability(180)));
        registerItem("copper_scythe", () -> new ScytheItem(ToolMaterial.COPPER, propsWithLore("copper_scythe").durability(200)));
        registerItem("iron_scythe", () -> new ScytheItem(ToolMaterial.IRON, propsWithLore("iron_scythe").durability(375)));
        registerItem("golden_scythe", () -> new ScytheItem(ToolMaterial.GOLD, propsWithLore("golden_scythe").durability(60)));
        registerItem("diamond_scythe", () -> new ScytheItem(ToolMaterial.DIAMOND, propsWithLore("diamond_scythe").durability(2343)));
        registerItem("netherite_scythe", () -> new ScytheItem(ToolMaterial.NETHERITE, propsWithLore("netherite_scythe").durability(3046).fireResistant()));
        registerItem("steel_scythe", () -> new ScytheItem(BCToolMaterials.STEEL, propsWithLore("steel_scythe").durability(1800)));
    }

    private static Item createSword(String name, ToolMaterial material, Item.Properties p) {
        WeaponConfig.WeaponStats stats = WeaponConfig.getStats(name);
        float damageBonus = stats.damage - 1.0F - material.attackDamageBonus();
        return new Item(material.applySwordProperties(p, damageBonus, stats.attackSpeed));
    }

    private static void registerSpecialWeapons() {
        registerItem("steel_sword", () -> createSword("steel_sword", BCToolMaterials.STEEL, propsWithLore("steel_sword").durability(1200)));
        registerItem("toy_sword", () -> createSword("toy_sword", ToolMaterial.WOOD, propsWithLore("toy_sword").durability(30)));
        registerItem("black_dagger", () -> new DaggerItem(ToolMaterial.IRON, propsWithLore("black_dagger").durability(150)));
        registerItem("flamie", () -> createSword("flamie", ToolMaterial.IRON, propsWithLore("flamie").durability(300)));
        registerItem("the_forest", () -> createSword("the_forest", ToolMaterial.IRON, propsWithLore("the_forest").durability(400)));
        registerItem("ender_pearl_sword", () -> createSword("ender_pearl_sword", ToolMaterial.IRON, propsWithLore("ender_pearl_sword").durability(500)));
        registerItem("duty_ice", () -> createSword("duty_ice", ToolMaterial.IRON, propsWithLore("duty_ice").durability(450)));
        registerItem("pioneer", () -> createSword("pioneer", ToolMaterial.DIAMOND, propsWithLore("pioneer").durability(2000)));
        registerItem("selfish", () -> createSword("selfish", ToolMaterial.IRON, propsWithLore("selfish").durability(350)));
        registerItem("white_golden_sword", () -> createSword("white_golden_sword", ToolMaterial.GOLD, propsWithLore("white_golden_sword").durability(100)));
        registerItem("desert_walker", () -> createSword("desert_walker", ToolMaterial.IRON, propsWithLore("desert_walker").durability(300)));
        registerItem("desert_scythe", () -> new ScytheItem(ToolMaterial.IRON, propsWithLore("desert_scythe").durability(400)));
        registerItem("desert_snow", () -> createSword("desert_snow", ToolMaterial.IRON, propsWithLore("desert_snow").durability(350)));
        registerItem("tina", () -> createSword("tina", ToolMaterial.DIAMOND, propsWithLore("tina").durability(3000)));
    }

    private static void registerArmor() {
        registerItem("steel_helmet", () -> new Item(propsWithLore("steel_helmet").humanoidArmor(BCArmorMaterials.STEEL, ArmorType.HELMET).durability(ArmorType.HELMET.getDurability(15))));
        registerItem("steel_chestplate", () -> new Item(propsWithLore("steel_chestplate").humanoidArmor(BCArmorMaterials.STEEL, ArmorType.CHESTPLATE).durability(ArmorType.CHESTPLATE.getDurability(15))));
        registerItem("steel_leggings", () -> new Item(propsWithLore("steel_leggings").humanoidArmor(BCArmorMaterials.STEEL, ArmorType.LEGGINGS).durability(ArmorType.LEGGINGS.getDurability(15))));
        registerItem("steel_boots", () -> new Item(propsWithLore("steel_boots").humanoidArmor(BCArmorMaterials.STEEL, ArmorType.BOOTS).durability(ArmorType.BOOTS.getDurability(15))));
    }

    private static void registerAccessories() {
        registerItem("life_stone", () -> new Item(propsWithLore("life_stone").stacksTo(1)));
        registerItem("spider_leg", () -> new Item(propsWithLore("spider_leg").stacksTo(1)));
        registerItem("statue_totem", () -> new Item(propsWithLore("statue_totem").stacksTo(1)));
        registerItem("golden_phantom_membrane", () -> new Item(propsWithLore("golden_phantom_membrane").stacksTo(1).durability(300)));
        registerItem("desert_pyramid_shard", () -> new Item(propsWithLore("desert_pyramid_shard").stacksTo(16)));
        registerItem("desert_pyramid_pearl", () -> new Item(propsWithLore("desert_pyramid_pearl").stacksTo(1)));
        registerItem("desert_pyramid_eye", () -> new Item(propsWithLore("desert_pyramid_eye").stacksTo(1)));
    }

    private static void registerCurrency() {
        registerItem("wooden_coin", () -> new Item(propsWithLore("wooden_coin").stacksTo(64)));
        registerItem("stone_coin", () -> new Item(propsWithLore("stone_coin").stacksTo(64)));
        registerItem("silver_coin", () -> new Item(propsWithLore("silver_coin").stacksTo(64)));
        registerItem("gold_coin", () -> new Item(propsWithLore("gold_coin").stacksTo(64)));
        registerItem("diamond_coin", () -> new Item(propsWithLore("diamond_coin").stacksTo(64)));
        registerItem("emerald_coin", () -> new Item(propsWithLore("emerald_coin").stacksTo(64)));
        registerItem("ruby_coin", () -> new Item(propsWithLore("ruby_coin").stacksTo(64)));
    }

    private static void registerFood() {
        registerItem("fat_apple", () -> new Item(props("fat_apple").food(
                new FoodProperties(4, 1.2F, false),
                Consumable.builder().build()
        ).stacksTo(64)));
        registerItem("cooked_beef_super", () -> new Item(props("cooked_beef_super").food(
                new FoodProperties(14, 1.2F, false),
                Consumable.builder().build()
        ).stacksTo(64)));
    }

    private static DeferredItem<Item> registerItem(String name, Supplier<Item> itemSupplier) {
        DeferredItem<Item> item = ITEMS.register(name, itemSupplier);
        REGISTERED_ITEMS.put(name, item);
        return item;
    }

    private static void addItemsByPrefix(CreativeModeTab.Output output, String... prefixes) {
        for (Map.Entry<String, DeferredItem<Item>> entry : REGISTERED_ITEMS.entrySet()) {
            for (String prefix : prefixes) {
                if (entry.getKey().equals(prefix)) {
                    output.accept(entry.getValue().get());
                    break;
                }
            }
        }
    }

    private static void addItemsBySuffix(CreativeModeTab.Output output, String... suffixes) {
        for (Map.Entry<String, DeferredItem<Item>> entry : REGISTERED_ITEMS.entrySet()) {
            for (String suffix : suffixes) {
                if (entry.getKey().endsWith(suffix)) {
                    output.accept(entry.getValue().get());
                    break;
                }
            }
        }
    }

    public static Item getItem(String name) {
        DeferredItem<Item> deferredItem = REGISTERED_ITEMS.get(name);
        return deferredItem != null ? deferredItem.get() : null;
    }
}
