package com.blockcivilization.damage;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class DamageDisplayData {
    private static final ConcurrentHashMap<UUID, List<DamageRecord>> playerDamageRecords = new ConcurrentHashMap<>();
    private static final int MAX_RECORDS = 5;
    private static final int DISPLAY_DURATION_TICKS = 80;

    public static class DamageRecord {
        public float damage;
        public long timestamp;
        public float progress;
        public float offsetY;
        public float scale;
        public int alpha;
        public boolean isCritical;

        public DamageRecord(float damage, boolean isCritical) {
            this.damage = damage;
            this.timestamp = System.currentTimeMillis();
            this.progress = 0.0f;
            this.offsetY = 0.0f;
            this.scale = 1.5f;
            this.alpha = 255;
            this.isCritical = isCritical;
        }
    }

    public static void recordDamage(UUID playerId, float damage, boolean isCritical) {
        List<DamageRecord> records = playerDamageRecords.computeIfAbsent(playerId, k -> new ArrayList<>());
        
        synchronized (records) {
            records.add(0, new DamageRecord(damage, isCritical));
            
            while (records.size() > MAX_RECORDS) {
                records.remove(records.size() - 1);
            }
        }
    }

    public static List<DamageRecord> getDamageRecords(UUID playerId) {
        return playerDamageRecords.getOrDefault(playerId, new ArrayList<>());
    }

    public static void tickDown(UUID playerId) {
        List<DamageRecord> records = playerDamageRecords.get(playerId);
        if (records != null) {
            synchronized (records) {
                records.removeIf(record -> {
                    record.progress += 1.0f / DISPLAY_DURATION_TICKS;
                    return record.progress >= 1.0f;
                });
            }
        }
    }

    public static void clear(UUID playerId) {
        playerDamageRecords.remove(playerId);
    }

    public static void updateAnimation(DamageRecord record, float partialTick) {
        float p = record.progress;
        
        if (p < 0.1f) {
            float t = p / 0.1f;
            record.scale = 1.5f + 0.5f * (float) Math.sin(t * Math.PI);
            record.offsetY = -10 * t;
            record.alpha = 255;
        } else if (p < 0.3f) {
            float t = (p - 0.1f) / 0.2f;
            record.scale = 1.5f - 0.3f * t;
            record.offsetY = -10 + 5 * t;
            record.alpha = 255;
        } else {
            float t = (p - 0.3f) / 0.7f;
            record.scale = 1.2f;
            record.offsetY = -5 + 20 * t;
            record.alpha = (int) (255 * (1.0f - t));
        }
    }
}
