package com.blockcivilization.neoforge;

import com.blockcivilization.BlockCivilization;
import com.blockcivilization.command.MinesiaCommand;
import com.blockcivilization.minesia.MinesiaManager;
import com.blockcivilization.minesia.MinesiaSyncHandler;
import com.blockcivilization.neoforge.attribute.NeoForgeAttributeLimiter;
import com.blockcivilization.neoforge.client.NeoForgeKeybindRegistry;
import com.blockcivilization.neoforge.network.NeoForgeNetworkHandler;
import com.blockcivilization.neoforge.registry.NeoForgeItemRegistry;
import com.blockcivilization.shield.ShieldManager;
import com.blockcivilization.shield.ShieldSyncHandler;
import com.blockcivilization.stamina.StaminaManager;
import com.blockcivilization.stamina.StaminaSyncHandler;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(BlockCivilization.MOD_ID)
public class BlockCivilizationNeoForge {
    public static final Logger LOGGER = LoggerFactory.getLogger(BlockCivilization.MOD_ID);

    public BlockCivilizationNeoForge(IEventBus modEventBus, Dist dist) {
        LOGGER.info("Initializing {} v{}", BlockCivilization.MOD_NAME, BlockCivilization.VERSION);
        
        StaminaManager.setSyncHandler(new StaminaSyncHandler() {
            @Override
            public void sync(ServerPlayer player, float stamina, float maxStamina, int displayTimer) {
                NeoForgeNetworkHandler.sendStaminaSync(player, stamina, maxStamina, displayTimer);
            }
        });
        
        MinesiaManager.setSyncHandler(new MinesiaSyncHandler() {
            @Override
            public void sync(ServerPlayer player, int level, float experience, float experienceToNextLevel) {
                NeoForgeNetworkHandler.sendMinesiaSync(player, level, experience, experienceToNextLevel);
            }
        });

        ShieldManager.setSyncHandler(new ShieldSyncHandler() {
            @Override
            public void sync(ServerPlayer player, float shield, float maxShield, int displayTimer) {
                NeoForgeNetworkHandler.sendShieldSync(player, shield, maxShield, displayTimer);
            }
        });
        
        NeoForgeItemRegistry.register(modEventBus);
        
        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::registerKeyMappings);

        NeoForge.EVENT_BUS.addListener(this::registerCommands);

        if (dist.isClient()) {
            NeoForgeKeybindRegistry.registerClientTick();
        }
    }

    private void registerKeyMappings(RegisterKeyMappingsEvent event) {
        NeoForgeKeybindRegistry.register(event);
    }

    private void registerCommands(RegisterCommandsEvent event) {
        MinesiaCommand.register(event.getDispatcher());
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            NeoForgeAttributeLimiter.INSTANCE.removeAttributeLimits();
        });
        LOGGER.info("{} initialized successfully!", BlockCivilization.MOD_NAME);
    }
}
