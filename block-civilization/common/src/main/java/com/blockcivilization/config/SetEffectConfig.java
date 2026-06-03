package com.blockcivilization.config;

import java.util.HashMap;
import java.util.Map;

public class SetEffectConfig {
    public static class SetBonus {
        public final double maxHealthBonus;
        public final double armorBonus;
        public final double armorToughnessBonus;
        public final double attackDamageBonus;
        public final double movementSpeedBonus;

        public SetBonus(double maxHealthBonus, double armorBonus, double armorToughnessBonus, 
                        double attackDamageBonus, double movementSpeedBonus) {
            this.maxHealthBonus = maxHealthBonus;
            this.armorBonus = armorBonus;
            this.armorToughnessBonus = armorToughnessBonus;
            this.attackDamageBonus = attackDamageBonus;
            this.movementSpeedBonus = movementSpeedBonus;
        }

        public static SetBonus health(double maxHealthBonus) {
            return new SetBonus(maxHealthBonus, 0, 0, 0, 0);
        }

        public static SetBonus armor(double armorBonus) {
            return new SetBonus(0, armorBonus, 0, 0, 0);
        }
    }

    private static final Map<String, SetBonus> setBonuses = new HashMap<>();

    static {
        setBonuses.put("steel", new SetBonus(4.0, 2.0, 1.0, 0, 0));
    }

    public static SetBonus getBonus(String setId) {
        return setBonuses.get(setId);
    }

    public static void setBonus(String setId, SetBonus bonus) {
        setBonuses.put(setId, bonus);
    }

    public static void setBonus(String setId, double maxHealthBonus, double armorBonus, 
                                double armorToughnessBonus, double attackDamageBonus, 
                                double movementSpeedBonus) {
        setBonuses.put(setId, new SetBonus(maxHealthBonus, armorBonus, armorToughnessBonus, 
                                           attackDamageBonus, movementSpeedBonus));
    }

    public static Map<String, SetBonus> getAllBonuses() {
        return new HashMap<>(setBonuses);
    }
}
