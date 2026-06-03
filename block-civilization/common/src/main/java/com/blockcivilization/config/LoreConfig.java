package com.blockcivilization.config;

import net.minecraft.network.chat.Component;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

public class LoreConfig {
    private static final Map<String, List<Component>> itemLores = new HashMap<>();

    static {
        itemLores.put("wooden_coin", List.of(
                Component.translatable("lore.block_civilization.wooden_coin.desc")
        ));
        itemLores.put("stone_coin", List.of(
                Component.translatable("lore.block_civilization.stone_coin.desc")
        ));
        itemLores.put("silver_coin", List.of(
                Component.translatable("lore.block_civilization.silver_coin.desc")
        ));
        itemLores.put("gold_coin", List.of(
                Component.translatable("lore.block_civilization.gold_coin.desc")
        ));
        itemLores.put("diamond_coin", List.of(
                Component.translatable("lore.block_civilization.diamond_coin.desc")
        ));
        itemLores.put("emerald_coin", List.of(
                Component.translatable("lore.block_civilization.emerald_coin.desc")
        ));
        itemLores.put("ruby_coin", List.of(
                Component.translatable("lore.block_civilization.ruby_coin.desc")
        ));

        itemLores.put("toy_sword", List.of(
                Component.translatable("lore.block_civilization.toy_sword.stamina"),
                Component.translatable("lore.block_civilization.toy_sword.desc")
        ));

        itemLores.put("steel_sword", List.of(
                Component.translatable("lore.block_civilization.steel_sword.stamina")
        ));

        itemLores.put("steel_helmet", List.of(
                Component.translatable("lore.block_civilization.steel_set"),
                Component.translatable("lore.block_civilization.steel_set.effect"),
                Component.translatable("lore.block_civilization.steel_set.bonus")
        ));
        itemLores.put("steel_chestplate", List.of(
                Component.translatable("lore.block_civilization.steel_set"),
                Component.translatable("lore.block_civilization.steel_set.effect"),
                Component.translatable("lore.block_civilization.steel_set.bonus")
        ));
        itemLores.put("steel_leggings", List.of(
                Component.translatable("lore.block_civilization.steel_set"),
                Component.translatable("lore.block_civilization.steel_set.effect"),
                Component.translatable("lore.block_civilization.steel_set.bonus")
        ));
        itemLores.put("steel_boots", List.of(
                Component.translatable("lore.block_civilization.steel_set"),
                Component.translatable("lore.block_civilization.steel_set.effect"),
                Component.translatable("lore.block_civilization.steel_set.bonus")
        ));

        itemLores.put("wooden_dagger", List.of(
                Component.translatable("lore.block_civilization.wooden_dagger.stamina")
        ));
        itemLores.put("stone_dagger", List.of(
                Component.translatable("lore.block_civilization.stone_dagger.stamina")
        ));
        itemLores.put("copper_dagger", List.of(
                Component.translatable("lore.block_civilization.copper_dagger.stamina")
        ));
        itemLores.put("iron_dagger", List.of(
                Component.translatable("lore.block_civilization.iron_dagger.stamina")
        ));
        itemLores.put("steel_dagger", List.of(
                Component.translatable("lore.block_civilization.steel_dagger.stamina")
        ));
        itemLores.put("golden_dagger", List.of(
                Component.translatable("lore.block_civilization.golden_dagger.stamina")
        ));
        itemLores.put("diamond_dagger", List.of(
                Component.translatable("lore.block_civilization.diamond_dagger.stamina")
        ));
        itemLores.put("netherite_dagger", List.of(
                Component.translatable("lore.block_civilization.netherite_dagger.stamina")
        ));

        itemLores.put("golden_phantom_membrane", List.of(
                Component.translatable("lore.block_civilization.golden_phantom_membrane.slot"),
                Component.translatable("lore.block_civilization.golden_phantom_membrane.slow_falling"),
                Component.translatable("lore.block_civilization.golden_phantom_membrane.stamina"),
                Component.translatable("lore.block_civilization.golden_phantom_membrane.durability")
        ));

        itemLores.put("desert_walker", List.of(
                Component.translatable("lore.block_civilization.desert_walker.stamina"),
                Component.translatable("lore.block_civilization.desert_walker.effect")
        ));

        itemLores.put("desert_scythe", List.of(
                Component.translatable("lore.block_civilization.desert_scythe.stamina"),
                Component.translatable("lore.block_civilization.desert_scythe.effect")
        ));

        itemLores.put("tina", List.of(
                Component.translatable("lore.block_civilization.tina.stamina"),
                Component.translatable("lore.block_civilization.tina.effect"),
                Component.translatable("lore.block_civilization.tina.desc")
        ));

        itemLores.put("wooden_scythe", List.of(
                Component.translatable("lore.block_civilization.wooden_scythe.stamina")
        ));
        itemLores.put("copper_scythe", List.of(
                Component.translatable("lore.block_civilization.copper_scythe.stamina")
        ));
        itemLores.put("stone_scythe", List.of(
                Component.translatable("lore.block_civilization.stone_scythe.stamina")
        ));
        itemLores.put("iron_scythe", List.of(
                Component.translatable("lore.block_civilization.iron_scythe.stamina")
        ));
        itemLores.put("golden_scythe", List.of(
                Component.translatable("lore.block_civilization.golden_scythe.stamina")
        ));
        itemLores.put("diamond_scythe", List.of(
                Component.translatable("lore.block_civilization.diamond_scythe.stamina")
        ));
        itemLores.put("netherite_scythe", List.of(
                Component.translatable("lore.block_civilization.netherite_scythe.stamina")
        ));
        itemLores.put("steel_scythe", List.of(
                Component.translatable("lore.block_civilization.steel_scythe.stamina")
        ));

        itemLores.put("flamie", List.of(
                Component.translatable("lore.block_civilization.flamie.stamina"),
                Component.translatable("lore.block_civilization.flamie.effect"),
                Component.translatable("lore.block_civilization.flamie.slot"),
                Component.translatable("lore.block_civilization.flamie.offhand_effect")
        ));

        itemLores.put("the_forest", List.of(
                Component.translatable("lore.block_civilization.the_forest.stamina"),
                Component.translatable("lore.block_civilization.the_forest.effect"),
                Component.translatable("lore.block_civilization.the_forest.stamina_regen")
        ));

        itemLores.put("life_stone", List.of(
                Component.translatable("lore.block_civilization.life_stone.slot"),
                Component.translatable("lore.block_civilization.life_stone.effect")
        ));

        itemLores.put("spider_leg", List.of(
                Component.translatable("lore.block_civilization.spider_leg.slot"),
                Component.translatable("lore.block_civilization.spider_leg.effect")
        ));

        itemLores.put("ender_pearl_sword", List.of(
                Component.translatable("lore.block_civilization.ender_pearl_sword.stamina"),
                Component.translatable("lore.block_civilization.ender_pearl_sword.effect"),
                Component.translatable("lore.block_civilization.ender_pearl_sword.slot"),
                Component.translatable("lore.block_civilization.ender_pearl_sword.offhand_effect")
        ));

        itemLores.put("duty_ice", List.of(
                Component.translatable("lore.block_civilization.duty_ice.stamina"),
                Component.translatable("lore.block_civilization.duty_ice.effect"),
                Component.translatable("lore.block_civilization.duty_ice.desc")
        ));

        itemLores.put("pioneer", List.of(
                Component.translatable("lore.block_civilization.pioneer.stamina"),
                Component.translatable("lore.block_civilization.pioneer.effect"),
                Component.translatable("lore.block_civilization.pioneer.stamina_cost"),
                Component.translatable("lore.block_civilization.pioneer.desc")
        ));

        itemLores.put("selfish", List.of(
                Component.translatable("lore.block_civilization.selfish.stamina"),
                Component.translatable("lore.block_civilization.selfish.effect"),
                Component.translatable("lore.block_civilization.selfish.desc")
        ));

        itemLores.put("statue_totem", List.of(
                Component.translatable("lore.block_civilization.statue_totem.slot"),
                Component.translatable("lore.block_civilization.statue_totem.buff"),
                Component.translatable("lore.block_civilization.statue_totem.regen"),
                Component.translatable("lore.block_civilization.statue_totem.trigger"),
                Component.translatable("lore.block_civilization.statue_totem.crit"),
                Component.translatable("lore.block_civilization.statue_totem.desc")
        ));

        itemLores.put("black_dagger", List.of(
                Component.translatable("lore.block_civilization.black_dagger.stamina"),
                Component.translatable("lore.block_civilization.black_dagger.crit"),
                Component.translatable("lore.block_civilization.black_dagger.effect"),
                Component.translatable("lore.block_civilization.black_dagger.desc")
        ));

        itemLores.put("white_golden_sword", List.of(
                Component.translatable("lore.block_civilization.white_golden_sword.stamina"),
                Component.translatable("lore.block_civilization.white_golden_sword.effect"),
                Component.translatable("lore.block_civilization.white_golden_sword.desc")
        ));

        itemLores.put("desert_pyramid_shard", List.of(
                Component.translatable("lore.block_civilization.desert_pyramid_shard.desc")
        ));

        itemLores.put("desert_snow", List.of(
                Component.translatable("lore.block_civilization.desert_snow.stamina"),
                Component.translatable("lore.block_civilization.desert_snow.effect"),
                Component.translatable("lore.block_civilization.desert_snow.desc")
        ));

        itemLores.put("desert_pyramid_pearl", List.of(
                Component.translatable("lore.block_civilization.desert_pyramid_pearl.slot"),
                Component.translatable("lore.block_civilization.desert_pyramid_pearl.stamina"),
                Component.translatable("lore.block_civilization.desert_pyramid_pearl.health"),
                Component.translatable("lore.block_civilization.desert_pyramid_pearl.regen"),
                Component.translatable("lore.block_civilization.desert_pyramid_pearl.desc")
        ));

        itemLores.put("desert_pyramid_eye", List.of(
                Component.translatable("lore.block_civilization.desert_pyramid_eye.slot"),
                Component.translatable("lore.block_civilization.desert_pyramid_eye.stamina"),
                Component.translatable("lore.block_civilization.desert_pyramid_eye.regen"),
                Component.translatable("lore.block_civilization.desert_pyramid_eye.crit"),
                Component.translatable("lore.block_civilization.desert_pyramid_eye.desc")
        ));
    }

    public static List<Component> getLore(String itemId) {
        return itemLores.getOrDefault(itemId, List.of());
    }
}
