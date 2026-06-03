package com.blockcivilization.stamina;

import net.minecraft.server.level.ServerPlayer;

public interface StaminaSyncHandler {
    void sync(ServerPlayer player, float stamina, float maxStamina, int displayTimer);
}
