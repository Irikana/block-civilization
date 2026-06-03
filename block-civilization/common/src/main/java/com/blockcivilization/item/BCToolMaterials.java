package com.blockcivilization.item;

import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;

public final class BCToolMaterials {
    private BCToolMaterials() {}

    public static final ToolMaterial STEEL = new ToolMaterial(
            TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("minecraft", "mineable/pickaxe")),
            1200,
            8.0F,
            3.0F,
            14,
            TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("minecraft", "iron_ingot"))
    );
}
