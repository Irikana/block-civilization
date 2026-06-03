package com.blockcivilization.neoforge.mixin;

import com.blockcivilization.itemevent.ItemEventSystem;
import com.blockcivilization.neoforge.network.NeoForgeNetworkHandler;
import com.blockcivilization.shield.ShieldData;
import com.blockcivilization.shield.ShieldManager;
import com.blockcivilization.stamina.StaminaData;
import com.blockcivilization.stamina.StaminaManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {
    @Inject(method = "hurtServer", at = @At("HEAD"))
    private void beforeHurtServer(ServerLevel level, DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (entity instanceof ServerPlayer player) {
            ShieldManager.storePreDamageHealth(player);
        }
    }

    @Inject(method = "hurtServer", at = @At("RETURN"))
    private void onHurtServer(ServerLevel level, DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity entity = (LivingEntity) (Object) this;
        
        if (!cir.getReturnValueZ()) {
            return;
        }
        
        if (amount <= 0) {
            return;
        }
        
        if (entity instanceof ServerPlayer player) {
            float preHealth = ShieldManager.getPreDamageHealth(player);
            float postHealth = player.getHealth();

            if (preHealth > 0 && postHealth > 0 && preHealth > postHealth) {
                float actualDamage = preHealth - postHealth;
                ShieldData shield = ShieldManager.getShieldData(player);
                float absorbed = shield.absorbDamage(actualDamage);
                if (absorbed > 0) {
                    player.setHealth(Math.min(postHealth + absorbed, preHealth));
                    NeoForgeNetworkHandler.sendShieldSync(
                        player,
                        shield.getShield(),
                        shield.getMaxShield(),
                        shield.getDisplayTimer()
                    );
                }
            }
        }

        if (source.getEntity() instanceof ServerPlayer player) {
            boolean isCritical = player.fallDistance > 0.0F && 
                                 !player.onGround() && 
                                 !player.isInWater() && 
                                 !player.isPassenger();
            
            NeoForgeNetworkHandler.sendToPlayer(player, amount, isCritical);

            ItemEventSystem.onPlayerAttack(player, entity);
        }

        if (entity instanceof ServerPlayer hurtPlayer) {
            ItemEventSystem.onPlayerHurt(hurtPlayer, amount);
        }
    }
    
    @Inject(method = "jumpFromGround", at = @At("HEAD"), cancellable = true)
    private void onJumpFromGround(CallbackInfo ci) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (entity instanceof ServerPlayer serverPlayer) {
            if (!StaminaManager.onPlayerJump(serverPlayer)) {
                ci.cancel();
            } else {
                syncStamina(serverPlayer);
            }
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
