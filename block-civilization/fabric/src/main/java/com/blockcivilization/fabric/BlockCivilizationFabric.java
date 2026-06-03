package com.blockcivilization.fabric;

import com.blockcivilization.BlockCivilization;
import com.blockcivilization.command.MinesiaCommand;
import com.blockcivilization.fabric.attribute.FabricAttributeLimiter;
import com.blockcivilization.fabric.event.FabricEventHandler;
import com.blockcivilization.fabric.network.FabricNetworkHandler;
import com.blockcivilization.fabric.registry.FabricItemRegistry;
import com.blockcivilization.minesia.MinesiaManager;
import com.blockcivilization.minesia.MinesiaSyncHandler;
import com.blockcivilization.shield.ShieldManager;
import com.blockcivilization.shield.ShieldSyncHandler;
import com.blockcivilization.stamina.StaminaManager;
import com.blockcivilization.stamina.StaminaSyncHandler;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.level.ServerPlayer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BlockCivilizationFabric implements ModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger(BlockCivilization.MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("Initializing {} v{}", BlockCivilization.MOD_NAME, BlockCivilization.VERSION);
        
        StaminaManager.setSyncHandler(new StaminaSyncHandler() {
            @Override
            public void sync(ServerPlayer player, float stamina, float maxStamina, int displayTimer) {
                FabricNetworkHandler.sendStaminaSync(player, stamina, maxStamina, displayTimer);
            }
        });
        
        MinesiaManager.setSyncHandler(new MinesiaSyncHandler() {
            @Override
            public void sync(ServerPlayer player, int level, float experience, float experienceToNextLevel) {
                FabricNetworkHandler.sendMinesiaSync(player, level, experience, experienceToNextLevel);
            }
        });

        ShieldManager.setSyncHandler(new ShieldSyncHandler() {
            @Override
            public void sync(ServerPlayer player, float shield, float maxShield, int displayTimer) {
                FabricNetworkHandler.sendShieldSync(player, shield, maxShield, displayTimer);
            }
        });
        
        FabricNetworkHandler.register();
        FabricItemRegistry.register();
        FabricEventHandler.register();

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            MinesiaCommand.register(dispatcher);
        });
        
        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            FabricAttributeLimiter.INSTANCE.removeAttributeLimits();
        });
        
        LOGGER.info("{} initialized successfully!", BlockCivilization.MOD_NAME);
    }
}
