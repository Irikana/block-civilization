package com.blockcivilization.neoforge.mixin;

import com.blockcivilization.minesia.MinesiaManager;
import com.blockcivilization.neoforge.network.NeoForgeNetworkHandler;
import com.blockcivilization.stamina.StaminaData;
import com.blockcivilization.stamina.StaminaManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public class PlayerMixin {
    
    @Inject(method = "attack", at = @At("HEAD"), cancellable = true)
    private void onAttack(Entity target, CallbackInfo ci) {
        Player player = (Player) (Object) this;
        if (player instanceof ServerPlayer serverPlayer) {
            ItemStack weapon = serverPlayer.getMainHandItem();
            if (!StaminaManager.onPlayerAttack(serverPlayer, weapon)) {
                ci.cancel();
            } else {
                syncStamina(serverPlayer);
            }
        }
    }

    @Inject(method = "giveExperiencePoints", at = @At("TAIL"))
    private void onGiveExperiencePoints(int amount, CallbackInfo ci) {
        Player player = (Player) (Object) this;
        if (player instanceof ServerPlayer serverPlayer) {
            MinesiaManager.onVanillaExperienceGain(serverPlayer, amount);
        }
    }
    
    private void syncStamina(ServerPlayer player) {
        StaminaData data = StaminaManager.getStaminaData(player);
        NeoForgeNetworkHandler.sendStaminaSync(
            player, 
            data.getStamina(), 
            data.getMaxStamina(), 
            data.getDisplayTimer()
        );
    }
}
