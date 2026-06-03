package com.blockcivilization.globaldata;

import com.blockcivilization.minesia.MinesiaData;
import com.blockcivilization.minesia.MinesiaManager;
import com.blockcivilization.stamina.StaminaData;
import com.blockcivilization.stamina.StaminaManager;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.StringTag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class GlobalPlayerData {
    private static final Logger LOGGER = LoggerFactory.getLogger("BlockCivilization/GlobalData");
    private static final int DATA_VERSION = 1;

    private int minesiaLevel;
    private float minesiaExperience;
    private Set<Identifier> visitedBiomes;
    private float health;
    private float maxHealth;
    private int foodLevel;
    private float saturationLevel;
    private float stamina;
    private float maxStamina;
    private Map<String, Long> statistics;
    private ListTag inventoryList;
    private Map<String, CompoundTag> storyProgress;
    private long lastSaveTime;
    private UUID playerUUID;
    private String playerName;
    private boolean hasData;

    public GlobalPlayerData() {
        this.minesiaLevel = 1;
        this.minesiaExperience = 0;
        this.visitedBiomes = new HashSet<>();
        this.health = 20.0F;
        this.maxHealth = 20.0F;
        this.foodLevel = 20;
        this.saturationLevel = 5.0F;
        this.stamina = 100.0F;
        this.maxStamina = 100.0F;
        this.statistics = new HashMap<>();
        this.inventoryList = new ListTag();
        this.storyProgress = new HashMap<>();
        this.lastSaveTime = System.currentTimeMillis();
        this.hasData = false;
    }

    public static GlobalPlayerData fromPlayer(ServerPlayer player, MinesiaData minesiaData, StaminaData staminaData) {
        GlobalPlayerData data = new GlobalPlayerData();
        data.playerUUID = player.getUUID();
        data.playerName = player.getName().getString();
        data.minesiaLevel = minesiaData.getLevel();
        data.minesiaExperience = minesiaData.getExperience();
        data.visitedBiomes = new HashSet<>(minesiaData.getVisitedBiomes());
        data.health = player.getHealth();
        data.maxHealth = player.getMaxHealth();
        data.foodLevel = player.getFoodData().getFoodLevel();
        data.saturationLevel = player.getFoodData().getSaturationLevel();
        data.stamina = staminaData.getStamina();
        data.maxStamina = staminaData.getMaxStamina();
        data.hasData = true;

        data.inventoryList = new ListTag();
        var ops = player.registryAccess().createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE);
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            var stack = player.getInventory().getItem(i);
            if (!stack.isEmpty()) {
                var result = ItemStack.CODEC.encodeStart(ops, stack);
                if (result.result().isPresent() && result.result().get() instanceof CompoundTag itemTag) {
                    itemTag.putInt("Slot", i);
                    data.inventoryList.add(itemTag);
                }
            }
        }

        return data;
    }

    private static IntArrayTag uuidToNBT(UUID uuid) {
        return new IntArrayTag(uuidToIntArray(uuid));
    }

    private static int[] uuidToIntArray(UUID uuid) {
        long msb = uuid.getMostSignificantBits();
        long lsb = uuid.getLeastSignificantBits();
        return new int[]{(int) (msb >> 32), (int) msb, (int) (lsb >> 32), (int) lsb};
    }

    private static UUID uuidFromNBT(IntArrayTag tag) {
        int[] arr = tag.getAsIntArray();
        if (arr.length != 4) return null;
        return new UUID(
            (long) arr[0] << 32 | ((long) arr[1] & 0xFFFFFFFFL),
            (long) arr[2] << 32 | ((long) arr[3] & 0xFFFFFFFFL)
        );
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("DataVersion", DATA_VERSION);
        tag.putBoolean("HasData", hasData);
        tag.putInt("MinesiaLevel", minesiaLevel);
        tag.putFloat("MinesiaExperience", minesiaExperience);
        tag.putFloat("Health", health);
        tag.putFloat("MaxHealth", maxHealth);
        tag.putInt("FoodLevel", foodLevel);
        tag.putFloat("SaturationLevel", saturationLevel);
        tag.putFloat("Stamina", stamina);
        tag.putFloat("MaxStamina", maxStamina);
        tag.putLong("LastSaveTime", lastSaveTime);
        if (playerUUID != null) {
            tag.put("PlayerUUID", uuidToNBT(playerUUID));
        }
        if (playerName != null) {
            tag.putString("PlayerName", playerName);
        }

        ListTag biomesList = new ListTag();
        for (Identifier biome : visitedBiomes) {
            biomesList.add(StringTag.valueOf(biome.toString()));
        }
        tag.put("VisitedBiomes", biomesList);

        CompoundTag statsTag = new CompoundTag();
        for (Map.Entry<String, Long> entry : statistics.entrySet()) {
            statsTag.putLong(entry.getKey(), entry.getValue());
        }
        tag.put("Statistics", statsTag);

        tag.put("Inventory", inventoryList);

        CompoundTag storyTag = new CompoundTag();
        for (Map.Entry<String, CompoundTag> entry : storyProgress.entrySet()) {
            storyTag.put(entry.getKey(), entry.getValue());
        }
        tag.put("StoryProgress", storyTag);

        return tag;
    }

    public void load(CompoundTag tag) {
        this.hasData = tag.getBoolean("HasData").orElse(false);
        this.minesiaLevel = tag.getInt("MinesiaLevel").orElse(1);
        this.minesiaExperience = tag.getFloat("MinesiaExperience").orElse(0.0F);
        this.health = tag.getFloat("Health").orElse(20.0F);
        this.maxHealth = tag.getFloat("MaxHealth").orElse(20.0F);
        this.foodLevel = tag.getInt("FoodLevel").orElse(20);
        this.saturationLevel = tag.getFloat("SaturationLevel").orElse(5.0F);
        this.stamina = tag.getFloat("Stamina").orElse(100.0F);
        this.maxStamina = tag.getFloat("MaxStamina").orElse(100.0F);
        this.lastSaveTime = tag.getLong("LastSaveTime").orElse(System.currentTimeMillis());

        if (tag.contains("PlayerUUID")) {
            var uuidTag = tag.getIntArray("PlayerUUID");
            if (uuidTag.isPresent()) {
                this.playerUUID = uuidFromNBT(new IntArrayTag(uuidTag.get()));
            }
        }
        this.playerName = tag.getString("PlayerName").orElse(null);

        this.visitedBiomes.clear();
        ListTag biomesList = tag.getList("VisitedBiomes").orElse(new ListTag());
        for (int i = 0; i < biomesList.size(); i++) {
            String biomeString = biomesList.getString(i).orElse("");
            if (!biomeString.isEmpty()) {
                try {
                    this.visitedBiomes.add(Identifier.parse(biomeString));
                } catch (Exception ignored) {
                }
            }
        }

        this.statistics.clear();
        CompoundTag statsTag = tag.getCompound("Statistics").orElse(new CompoundTag());
        for (String key : statsTag.keySet()) {
            statsTag.getLong(key).ifPresent(val -> this.statistics.put(key, val));
        }

        this.inventoryList = tag.getList("Inventory").orElse(new ListTag());

        this.storyProgress.clear();
        CompoundTag storyTag = tag.getCompound("StoryProgress").orElse(new CompoundTag());
        for (String key : storyTag.keySet()) {
            storyTag.getCompound(key).ifPresent(val -> this.storyProgress.put(key, val));
        }
    }

    public static Path getGlobalDataDir() {
        return Path.of("block_civilization", "player_data");
    }

    public static Path getPlayerDataPath(UUID uuid) {
        return getGlobalDataDir().resolve(uuid.toString() + ".dat");
    }

    public static GlobalPlayerData loadFromDisk(UUID uuid) {
        Path path = getPlayerDataPath(uuid);
        if (!Files.exists(path)) {
            return null;
        }
        try {
            CompoundTag tag = NbtIo.read(path);
            if (tag == null) return null;
            GlobalPlayerData data = new GlobalPlayerData();
            data.load(tag);
            return data;
        } catch (Exception e) {
            LOGGER.error("Failed to load global player data for {}", uuid, e);
            return null;
        }
    }

    public boolean saveToDisk() {
        this.lastSaveTime = System.currentTimeMillis();
        try {
            Path dir = getGlobalDataDir();
            Files.createDirectories(dir);
            Path path = getPlayerDataPath(playerUUID);
            CompoundTag tag = save();
            NbtIo.write(tag, path);
            return true;
        } catch (Exception e) {
            LOGGER.error("Failed to save global player data for {}", playerUUID, e);
            return false;
        }
    }

    public static boolean exportToFile(UUID uuid, Path exportPath) {
        GlobalPlayerData data = loadFromDisk(uuid);
        if (data == null) return false;
        try {
            Files.createDirectories(exportPath.getParent());
            CompoundTag tag = data.save();
            NbtIo.write(tag, exportPath);
            return true;
        } catch (Exception e) {
            LOGGER.error("Failed to export global player data", e);
            return false;
        }
    }

    public static GlobalPlayerData importFromFile(Path importPath) {
        if (!Files.exists(importPath)) return null;
        try {
            CompoundTag tag = NbtIo.read(importPath);
            if (tag == null) return null;
            GlobalPlayerData data = new GlobalPlayerData();
            data.load(tag);
            return data;
        } catch (Exception e) {
            LOGGER.error("Failed to import global player data", e);
            return null;
        }
    }

    public int getMinesiaLevel() { return minesiaLevel; }
    public float getMinesiaExperience() { return minesiaExperience; }
    public Set<Identifier> getVisitedBiomes() { return visitedBiomes; }
    public float getHealth() { return health; }
    public float getMaxHealth() { return maxHealth; }
    public int getFoodLevel() { return foodLevel; }
    public float getSaturationLevel() { return saturationLevel; }
    public float getStamina() { return stamina; }
    public float getMaxStamina() { return maxStamina; }
    public boolean hasData() { return hasData; }
    public Map<String, Long> getStatistics() { return statistics; }
    public ListTag getInventoryList() { return inventoryList; }
    public Map<String, CompoundTag> getStoryProgress() { return storyProgress; }
    public UUID getPlayerUUID() { return playerUUID; }
    public String getPlayerName() { return playerName; }
    public long getLastSaveTime() { return lastSaveTime; }

    public void setPlayerUUID(UUID uuid) { this.playerUUID = uuid; }
    public void setStoryProgress(String key, CompoundTag value) { storyProgress.put(key, value); }
    public CompoundTag getStoryProgress(String key) { return storyProgress.getOrDefault(key, new CompoundTag()); }
    public void setStatistic(String key, long value) { statistics.put(key, value); }
    public long getStatistic(String key) { return statistics.getOrDefault(key, 0L); }

    public void applyToPlayer(ServerPlayer player) {
        CompoundTag minesiaTag = new CompoundTag();
        minesiaTag.putInt("Level", minesiaLevel);
        minesiaTag.putFloat("Experience", minesiaExperience);
        minesiaTag.putFloat("ExperienceToNextLevel", 100 + (minesiaLevel - 1) * 50);
        ListTag biomesList = new ListTag();
        for (Identifier biome : visitedBiomes) {
            biomesList.add(StringTag.valueOf(biome.toString()));
        }
        minesiaTag.put("VisitedBiomes", biomesList);
        MinesiaData newMinesiaData = new MinesiaData();
        newMinesiaData.load(minesiaTag);
        MinesiaManager.loadPlayerData(player, newMinesiaData);
        MinesiaManager.syncMinesiaToClient(player, newMinesiaData);

        if (health > 0 && health <= maxHealth) {
            player.setHealth(health);
        }

        player.getFoodData().setFoodLevel(foodLevel);
        player.getFoodData().setSaturation(saturationLevel);

        CompoundTag staminaTag = new CompoundTag();
        staminaTag.putFloat("Stamina", stamina);
        staminaTag.putFloat("MaxStamina", maxStamina);
        staminaTag.putInt("RegenCooldown", 0);
        StaminaData newStaminaData = new StaminaData();
        newStaminaData.load(staminaTag);
        StaminaManager.loadPlayerData(player, newStaminaData);
        StaminaManager.syncStaminaToClient(player, newStaminaData);

        if (!inventoryList.isEmpty()) {
            player.getInventory().clearContent();
            var ops = player.registryAccess().createSerializationContext(NbtOps.INSTANCE);
            for (int i = 0; i < inventoryList.size(); i++) {
                CompoundTag itemTag = inventoryList.getCompound(i).orElse(new CompoundTag());
                if (itemTag.isEmpty()) continue;
                int slot = itemTag.getInt("Slot").orElse(-1);
                CompoundTag parseTag = new CompoundTag();
                parseTag.merge(itemTag);
                parseTag.remove("Slot");
                var parseResult = ItemStack.CODEC.parse(ops, parseTag);
                if (parseResult.result().isPresent()) {
                    ItemStack stack = parseResult.result().get();
                    if (!stack.isEmpty() && slot >= 0 && slot < player.getInventory().getContainerSize()) {
                        player.getInventory().setItem(slot, stack);
                    }
                }
            }
            player.getInventory().setChanged();
        }

        LOGGER.info("Applied global data to player {}: level={}, exp={}, health={}, stamina={}, items={}",
            player.getName().getString(), minesiaLevel, minesiaExperience, health, stamina, inventoryList.size());
    }
}
