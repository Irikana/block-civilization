package com.blockcivilization.util;

import com.blockcivilization.config.LoreConfig;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.network.chat.Component;

import java.util.List;

public class LoreHelper {
    public static ItemLore createLore(String itemId) {
        List<Component> rawLore = LoreConfig.getLore(itemId);
        return new ItemLore(rawLore);
    }
}
