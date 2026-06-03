package com.blockcivilization.command;

import com.blockcivilization.network.HUDConfigSyncPacket;
import net.minecraft.server.level.ServerPlayer;

public class MinesiaCommandSyncHelper {
    private static MinesiaCommandSyncHelper instance;
    
    private MinesiaCommandSyncHelper() {}
    
    public static void setInstance(MinesiaCommandSyncHelper helper) {
        instance = helper;
    }

    public static void sendHUDConfigSync(ServerPlayer player, HUDConfigSyncPacket packet) {
        if (instance != null) {
            instance.doSendHUDConfigSync(player, packet);
        }
    }
    
    public void doSendHUDConfigSync(ServerPlayer player, HUDConfigSyncPacket packet) {
    }
    
    public static MinesiaCommandSyncHelper create(java.util.function.BiConsumer<ServerPlayer, HUDConfigSyncPacket> sender) {
        return new MinesiaCommandSyncHelper() {
            @Override
            public void doSendHUDConfigSync(ServerPlayer player, HUDConfigSyncPacket packet) {
                sender.accept(player, packet);
            }
        };
    }
}
