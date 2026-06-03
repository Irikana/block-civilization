package com.blockcivilization.item;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

import java.util.Map;

public final class BCArmorMaterials {
    private BCArmorMaterials() {}

    public static final ArmorMaterial STEEL = new ArmorMaterial(
            15,
            Map.of(
                    ArmorType.HELMET, 3,
                    ArmorType.CHESTPLATE, 5,
                    ArmorType.LEGGINGS, 4,
                    ArmorType.BOOTS, 3
            ),
            14,
            SoundEvents.ARMOR_EQUIP_IRON,
            0.0F,
            0.0F,
            TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("minecraft", "iron_ingot")),
            EquipmentAssets.createId("steel")
    );
}
