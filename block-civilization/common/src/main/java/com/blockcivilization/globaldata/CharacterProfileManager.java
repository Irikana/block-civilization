package com.blockcivilization.globaldata;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class CharacterProfileManager {
    private static final Logger LOGGER = LoggerFactory.getLogger("BlockCivilization/CharacterProfile");
    private static final Map<UUID, String> activeProfiles = new HashMap<>();

    public static Path getProfilesDir() {
        return Path.of("block_civilization", "profiles");
    }

    public static Path getProfilePath(String profileName) {
        return getProfilesDir().resolve(sanitizeName(profileName) + ".dat");
    }

    public static Path getProfileListPath() {
        return Path.of("block_civilization", "profile_list.dat");
    }

    private static String sanitizeName(String name) {
        return name.toLowerCase().replaceAll("[^a-z0-9_-]", "_");
    }

    public static boolean createProfile(String profileName) {
        Path path = getProfilePath(profileName);
        if (Files.exists(path)) return false;
        try {
            Files.createDirectories(path.getParent());
            CompoundTag tag = new CompoundTag();
            tag.putString("ProfileName", profileName);
            tag.putLong("CreateTime", System.currentTimeMillis());
            tag.putLong("LastPlayTime", System.currentTimeMillis());
            NbtIo.write(tag, path);
            LOGGER.info("Created profile: {}", profileName);
            return true;
        } catch (Exception e) {
            LOGGER.error("Failed to create profile {}", profileName, e);
            return false;
        }
    }

    public static boolean deleteProfile(String profileName) {
        Path path = getProfilePath(profileName);
        if (!Files.exists(path)) return false;
        try {
            Files.delete(path);
            LOGGER.info("Deleted profile: {}", profileName);
            return true;
        } catch (Exception e) {
            LOGGER.error("Failed to delete profile {}", profileName, e);
            return false;
        }
    }

    public static List<String> listProfiles() {
        List<String> profiles = new ArrayList<>();
        Path dir = getProfilesDir();
        if (!Files.exists(dir)) return profiles;
        try {
            Files.list(dir)
                .filter(p -> p.toString().endsWith(".dat"))
                .forEach(p -> {
                    try {
                        CompoundTag tag = NbtIo.read(p);
                        if (tag != null) {
                            String name = tag.getString("ProfileName").orElse("");
                            if (!name.isEmpty()) {
                                profiles.add(name);
                            }
                        }
                    } catch (Exception ignored) {
                    }
                });
        } catch (Exception e) {
            LOGGER.error("Failed to list profiles", e);
        }
        return profiles;
    }

    public static boolean profileExists(String profileName) {
        return Files.exists(getProfilePath(profileName));
    }

    public static void setActiveProfile(UUID playerUUID, String profileName) {
        if (profileName == null || profileName.isEmpty()) {
            activeProfiles.remove(playerUUID);
        } else {
            activeProfiles.put(playerUUID, profileName);
        }
        saveActiveProfiles();
    }

    public static String getActiveProfile(UUID playerUUID) {
        return activeProfiles.getOrDefault(playerUUID, null);
    }

    public static void clearActiveProfile(UUID playerUUID) {
        activeProfiles.remove(playerUUID);
        saveActiveProfiles();
    }

    public static GlobalPlayerData loadProfileData(String profileName) {
        Path path = getProfilePath(profileName);
        if (!Files.exists(path)) return null;
        try {
            CompoundTag tag = NbtIo.read(path);
            if (tag == null) return null;
            if (!tag.contains("HasData") && !tag.contains("DataVersion")) {
                return null;
            }
            GlobalPlayerData data = new GlobalPlayerData();
            data.load(tag);
            if (!data.hasData()) {
                return null;
            }
            return data;
        } catch (Exception e) {
            LOGGER.error("Failed to load profile data for {}", profileName, e);
            return null;
        }
    }

    public static boolean saveProfileData(String profileName, GlobalPlayerData data) {
        Path path = getProfilePath(profileName);
        try {
            Files.createDirectories(path.getParent());
            CompoundTag tag = data.save();
            tag.putString("ProfileName", profileName);
            tag.putLong("LastPlayTime", System.currentTimeMillis());
            NbtIo.write(tag, path);
            return true;
        } catch (Exception e) {
            LOGGER.error("Failed to save profile data for {}", profileName, e);
            return false;
        }
    }

    public static void saveActiveProfiles() {
        try {
            Path path = getProfileListPath();
            Files.createDirectories(path.getParent());
            CompoundTag tag = new CompoundTag();
            for (Map.Entry<UUID, String> entry : activeProfiles.entrySet()) {
                tag.putString(entry.getKey().toString(), entry.getValue());
            }
            NbtIo.write(tag, path);
        } catch (Exception e) {
            LOGGER.error("Failed to save active profiles", e);
        }
    }

    public static void loadActiveProfiles() {
        Path path = getProfileListPath();
        if (!Files.exists(path)) return;
        try {
            CompoundTag tag = NbtIo.read(path);
            if (tag == null) return;
            activeProfiles.clear();
            for (String key : tag.keySet()) {
                String value = tag.getString(key).orElse("");
                if (!value.isEmpty()) {
                    try {
                        UUID uuid = UUID.fromString(key);
                        activeProfiles.put(uuid, value);
                    } catch (Exception ignored) {
                    }
                }
            }
        } catch (Exception e) {
            LOGGER.error("Failed to load active profiles", e);
        }
    }

    public static boolean exportProfile(String profileName, String exportFilename) {
        GlobalPlayerData data = loadProfileData(profileName);
        if (data == null) return false;
        Path exportPath = Path.of("block_civilization", "exports", sanitizeName(exportFilename) + ".dat");
        try {
            Files.createDirectories(exportPath.getParent());
            CompoundTag tag = data.save();
            tag.putString("ProfileName", profileName);
            NbtIo.write(tag, exportPath);
            return true;
        } catch (Exception e) {
            LOGGER.error("Failed to export profile {}", profileName, e);
            return false;
        }
    }

    public static boolean importProfile(String importFilename, String newProfileName) {
        Path importPath = Path.of("block_civilization", "imports", sanitizeName(importFilename) + ".dat");
        if (!Files.exists(importPath)) return false;
        try {
            CompoundTag tag = NbtIo.read(importPath);
            if (tag == null) return false;
            GlobalPlayerData data = new GlobalPlayerData();
            data.load(tag);
            return saveProfileData(newProfileName, data);
        } catch (Exception e) {
            LOGGER.error("Failed to import profile from {}", importFilename, e);
            return false;
        }
    }

    public static boolean importProfileFromFile(String newProfileName, Path importPath) {
        if (!Files.exists(importPath)) return false;
        try {
            CompoundTag tag = NbtIo.read(importPath);
            if (tag == null) return false;
            GlobalPlayerData data = new GlobalPlayerData();
            data.load(tag);
            return saveProfileData(newProfileName, data);
        } catch (Exception e) {
            LOGGER.error("Failed to import profile from file {}", importPath, e);
            return false;
        }
    }
}
