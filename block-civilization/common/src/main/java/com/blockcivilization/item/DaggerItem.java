package com.blockcivilization.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;

public class DaggerItem extends Item {
    public DaggerItem(ToolMaterial material, Properties properties) {
        super(material.applySwordProperties(properties, 0.0F, -1.5F));
    }
}
