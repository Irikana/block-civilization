package com.blockcivilization.config;

import java.util.HashMap;
import java.util.Map;

public class WeaponConfig {
    public static class WeaponStats {
        public final float damage;
        public final float attackSpeed;
        public final int durability;
        public final float staminaCost;

        public WeaponStats(float damage, float attackSpeed, int durability) {
            this(damage, attackSpeed, durability, 2.0F);
        }
        
        public WeaponStats(float damage, float attackSpeed, int durability, float staminaCost) {
            this.damage = damage;
            this.attackSpeed = attackSpeed;
            this.durability = durability;
            this.staminaCost = staminaCost;
        }
    }

    private static final Map<String, WeaponStats> weaponStats = new HashMap<>();

    static {
        weaponStats.put("steel_sword", new WeaponStats(6.5F, -2.4F, 1200, 2.0F));
        weaponStats.put("toy_sword", new WeaponStats(1.0F, -2.4F, 30, 2.0F));
        weaponStats.put("black_dagger", new WeaponStats(5.0F, -1.8F, 150, 2.0F));
        weaponStats.put("flamie", new WeaponStats(6.0F, -2.4F, 300, 4.0F));
        weaponStats.put("the_forest", new WeaponStats(6.0F, -2.4F, 400, 1.0F));
        weaponStats.put("ender_pearl_sword", new WeaponStats(6.0F, -2.4F, 500, 4.0F));
        weaponStats.put("duty_ice", new WeaponStats(6.0F, -2.4F, 450, 3.0F));
        weaponStats.put("pioneer", new WeaponStats(7.0F, -2.4F, 2000, 5.0F));
        weaponStats.put("selfish", new WeaponStats(6.0F, -2.4F, 350, 3.0F));
        weaponStats.put("white_golden_sword", new WeaponStats(4.0F, -2.4F, 100, 2.0F));
        weaponStats.put("desert_walker", new WeaponStats(6.0F, -2.4F, 300, 2.0F));
        weaponStats.put("desert_scythe", new WeaponStats(8.0F, -2.8F, 400, 4.0F));
        weaponStats.put("desert_snow", new WeaponStats(6.0F, -2.4F, 350, 2.0F));
        weaponStats.put("tina", new WeaponStats(7.0F, -2.4F, 3000, 3.0F));
        
        weaponStats.put("wooden_dagger", new WeaponStats(1.0F, -1.5F, 50, 1.0F));
        weaponStats.put("stone_dagger", new WeaponStats(2.0F, -1.5F, 100, 1.0F));
        weaponStats.put("copper_dagger", new WeaponStats(2.0F, -1.5F, 120, 1.0F));
        weaponStats.put("iron_dagger", new WeaponStats(3.0F, -1.5F, 210, 1.0F));
        weaponStats.put("golden_dagger", new WeaponStats(1.0F, -1.5F, 40, 1.0F));
        weaponStats.put("diamond_dagger", new WeaponStats(4.0F, -1.5F, 1300, 1.0F));
        weaponStats.put("netherite_dagger", new WeaponStats(5.0F, -1.5F, 1700, 1.0F));
        weaponStats.put("steel_dagger", new WeaponStats(4.0F, -1.5F, 1000, 1.0F));
        
        weaponStats.put("wooden_scythe", new WeaponStats(6.0F, -3.2F, 90, 4.0F));
        weaponStats.put("stone_scythe", new WeaponStats(7.0F, -3.2F, 180, 4.0F));
        weaponStats.put("copper_scythe", new WeaponStats(6.5F, -3.2F, 200, 4.0F));
        weaponStats.put("iron_scythe", new WeaponStats(8.0F, -3.2F, 375, 4.0F));
        weaponStats.put("golden_scythe", new WeaponStats(6.0F, -3.2F, 60, 4.0F));
        weaponStats.put("diamond_scythe", new WeaponStats(9.0F, -3.2F, 2343, 4.0F));
        weaponStats.put("netherite_scythe", new WeaponStats(10.0F, -3.2F, 3046, 4.0F));
        weaponStats.put("steel_scythe", new WeaponStats(10.0F, -3.2F, 1800, 4.0F));
    }

    public static WeaponStats getStats(String weaponId) {
        return weaponStats.getOrDefault(weaponId, new WeaponStats(1.0F, -2.4F, 100, 2.0F));
    }

    public static void setStats(String weaponId, float damage, float attackSpeed, int durability) {
        weaponStats.put(weaponId, new WeaponStats(damage, attackSpeed, durability));
    }
    
    public static void setStats(String weaponId, float damage, float attackSpeed, int durability, float staminaCost) {
        weaponStats.put(weaponId, new WeaponStats(damage, attackSpeed, durability, staminaCost));
    }

    public static Map<String, WeaponStats> getAllStats() {
        return new HashMap<>(weaponStats);
    }
}
