package com.blockcivilization.fabric.mixin;

import com.blockcivilization.config.MinesiaHUDConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public class GuiMixin {

    @Inject(method = "extractPlayerHealth", at = @At("HEAD"), cancellable = true)
    private void onExtractPlayerHealth(GuiGraphicsExtractor guiGraphics, CallbackInfo ci) {
        if (MinesiaHUDConfig.isEnabled()) {
            ci.cancel();
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && mc.player.isCreative()) {
            ci.cancel();
        }
    }

    @Inject(method = "extractFood", at = @At("HEAD"), cancellable = true)
    private void onExtractFood(GuiGraphicsExtractor guiGraphics, Player player, int x, int y, CallbackInfo ci) {
        if (MinesiaHUDConfig.isEnabled()) {
            ci.cancel();
            return;
        }
        if (player.isCreative()) {
            ci.cancel();
        }
    }

    @Inject(method = "extractAirBubbles", at = @At("HEAD"), cancellable = true)
    private void onExtractAirBubbles(GuiGraphicsExtractor guiGraphics, Player player, int x, int y, int tickCount, CallbackInfo ci) {
        if (MinesiaHUDConfig.isEnabled()) {
            ci.cancel();
        }
    }

    @Inject(method = "extractArmor", at = @At("HEAD"), cancellable = true)
    private static void onExtractArmor(GuiGraphicsExtractor guiGraphics, Player player, int x, int y, int width, int height, CallbackInfo ci) {
        if (MinesiaHUDConfig.isEnabled()) {
            ci.cancel();
        }
    }

    @Inject(method = "extractHotbarAndDecorations", at = @At("HEAD"), cancellable = true)
    private void onExtractHotbarAndDecorations(GuiGraphicsExtractor guiGraphics, net.minecraft.client.DeltaTracker deltaTracker, CallbackInfo ci) {
        if (MinesiaHUDConfig.isEnabled()) {
            ci.cancel();
        }
    }
}
