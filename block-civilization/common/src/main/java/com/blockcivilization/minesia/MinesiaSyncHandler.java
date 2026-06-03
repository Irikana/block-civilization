package com.blockcivilization.minesia;

import net.minecraft.server.level.ServerPlayer;

public interface MinesiaSyncHandler {
    void sync(ServerPlayer player, int level, float experience, float experienceToNextLevel);
}
