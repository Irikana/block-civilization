package com.blockcivilization.shield;

import net.minecraft.server.level.ServerPlayer;

public interface ShieldSyncHandler {
    void sync(ServerPlayer player, float shield, float maxShield, int displayTimer);
}
