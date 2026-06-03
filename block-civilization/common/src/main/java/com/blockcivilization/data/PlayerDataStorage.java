package com.blockcivilization.data;

import com.blockcivilization.minesia.MinesiaData;
import com.blockcivilization.minesia.MinesiaManager;
import com.blockcivilization.shield.ShieldData;
import com.blockcivilization.shield.ShieldManager;
import com.blockcivilization.stamina.StaminaData;
import com.blockcivilization.stamina.StaminaManager;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;

public class PlayerDataStorage {
    private static final String DATA_KEY = "block_civilization";

    public static CompoundTag savePlayerData(ServerPlayer player) {
        CompoundTag modTag = new CompoundTag();

        MinesiaData minesiaData = MinesiaManager.savePlayerData(player);
        modTag.put("Minesia", minesiaData.save());

        StaminaData staminaData = StaminaManager.savePlayerData(player);
        modTag.put("Stamina", staminaData.save());

        ShieldData shieldData = ShieldManager.savePlayerData(player);
        modTag.put("Shield", shieldData.save());

        return modTag;
    }

    public static void loadPlayerData(ServerPlayer player, CompoundTag modTag) {
        if (modTag.contains("Minesia")) {
            MinesiaData minesiaData = new MinesiaData();
            minesiaData.load(modTag.getCompound("Minesia").orElse(new CompoundTag()));
            MinesiaManager.loadPlayerData(player, minesiaData);
        }

        if (modTag.contains("Stamina")) {
            StaminaData staminaData = new StaminaData();
            staminaData.load(modTag.getCompound("Stamina").orElse(new CompoundTag()));
            StaminaManager.loadPlayerData(player, staminaData);
        }

        if (modTag.contains("Shield")) {
            ShieldData shieldData = new ShieldData(0);
            shieldData.load(modTag.getCompound("Shield").orElse(new CompoundTag()));
            ShieldManager.loadPlayerData(player, shieldData);
        }
    }

    public static String getDataKey() {
        return DATA_KEY;
    }
}
