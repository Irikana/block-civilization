package com.blockcivilization.globaldata;

import com.blockcivilization.minesia.MinesiaData;
import com.blockcivilization.minesia.MinesiaManager;
import com.blockcivilization.stamina.StaminaData;
import com.blockcivilization.stamina.StaminaManager;
import net.minecraft.server.level.ServerPlayer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;
import java.util.UUID;

public class GlobalDataManager {
    private static final Logger LOGGER = LoggerFactory.getLogger("BlockCivilization/GlobalData");
    private static final int AUTO_SAVE_INTERVAL = 6000;
    private static int tickCounter = 0;
    private static boolean globalSaveEnabled = true;

    public static void onPlayerTick(ServerPlayer player) {
        if (!globalSaveEnabled) return;

        tickCounter++;
        if (tickCounter >= AUTO_SAVE_INTERVAL) {
            tickCounter = 0;
            autoSave(player);
        }
    }

    public static void onPlayerLogin(ServerPlayer player) {
        if (!globalSaveEnabled) return;

        String activeProfile = CharacterProfileManager.getActiveProfile(player.getUUID());
        if (activeProfile != null && CharacterProfileManager.profileExists(activeProfile)) {
            LOGGER.info("Player {} using profile: {}", player.getName().getString(), activeProfile);
            GlobalPlayerData profileData = CharacterProfileManager.loadProfileData(activeProfile);
            if (profileData != null) {
                profileData.applyToPlayer(player);
                return;
            }
        }

        GlobalPlayerData globalData = GlobalPlayerData.loadFromDisk(player.getUUID());
        if (globalData != null) {
            LOGGER.info("Applying global data for player {}", player.getName().getString());
            globalData.applyToPlayer(player);
        } else {
            LOGGER.info("No global data found for player {}, creating new", player.getName().getString());
            autoSave(player);
        }
    }

    public static void onPlayerLogout(ServerPlayer player) {
        if (!globalSaveEnabled) return;
        autoSave(player);
    }

    public static void autoSave(ServerPlayer player) {
        MinesiaData minesiaData = MinesiaManager.getMinesiaData(player);
        StaminaData staminaData = StaminaManager.getStaminaData(player);
        GlobalPlayerData globalData = GlobalPlayerData.fromPlayer(player, minesiaData, staminaData);

        String activeProfile = CharacterProfileManager.getActiveProfile(player.getUUID());
        if (activeProfile != null) {
            CharacterProfileManager.saveProfileData(activeProfile, globalData);
        }

        globalData.saveToDisk();
    }

    public static boolean exportPlayerData(UUID uuid, String filename) {
        Path exportPath = Path.of("block_civilization", "exports", filename + ".dat");
        return GlobalPlayerData.exportToFile(uuid, exportPath);
    }

    public static boolean importPlayerData(ServerPlayer player, String filename) {
        Path importPath = Path.of("block_civilization", "imports", filename + ".dat");
        GlobalPlayerData data = GlobalPlayerData.importFromFile(importPath);
        if (data == null) return false;
        data.setPlayerUUID(player.getUUID());
        data.applyToPlayer(player);
        data.saveToDisk();

        String activeProfile = CharacterProfileManager.getActiveProfile(player.getUUID());
        if (activeProfile != null) {
            CharacterProfileManager.saveProfileData(activeProfile, data);
        }

        return true;
    }

    public static boolean isGlobalSaveEnabled() {
        return globalSaveEnabled;
    }

    public static void setGlobalSaveEnabled(boolean enabled) {
        globalSaveEnabled = enabled;
    }

    public static void init() {
        CharacterProfileManager.loadActiveProfiles();
    }
}
