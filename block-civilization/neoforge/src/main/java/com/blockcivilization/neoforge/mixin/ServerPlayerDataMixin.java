package com.blockcivilization.neoforge.mixin;

import com.blockcivilization.data.PlayerDataStorage;
import com.mojang.serialization.Codec;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public class ServerPlayerDataMixin {

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void onSaveData(ValueOutput output, CallbackInfo ci) {
        ServerPlayer player = (ServerPlayer) (Object) this;
        CompoundTag modTag = PlayerDataStorage.savePlayerData(player);
        output.store(PlayerDataStorage.getDataKey(), CompoundTag.CODEC, modTag);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void onLoadData(ValueInput input, CallbackInfo ci) {
        ServerPlayer player = (ServerPlayer) (Object) this;
        CompoundTag modTag = input.read(PlayerDataStorage.getDataKey(), CompoundTag.CODEC).orElse(new CompoundTag());
        if (!modTag.isEmpty()) {
            PlayerDataStorage.loadPlayerData(player, modTag);
        }
    }
}
