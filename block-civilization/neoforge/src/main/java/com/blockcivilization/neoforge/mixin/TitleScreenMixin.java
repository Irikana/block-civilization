package com.blockcivilization.neoforge.mixin;

import com.blockcivilization.client.screen.CharacterSelectionScreen;
import com.blockcivilization.client.screen.WorldTemplateScreen;
import com.mojang.realmsclient.RealmsMainScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {

    protected TitleScreenMixin(Component title) {
        super(title);
    }

    @Invoker("getMultiplayerDisabledReason")
    abstract @Nullable Component callGetMultiplayerDisabledReason();

    @Overwrite
    private int createNormalMenuOptions(int topPos, int spacing) {
        this.addRenderableWidget(
            Button.builder(Component.translatable("menu.singleplayer"), button ->
                this.minecraft.setScreen(new CharacterSelectionScreen((TitleScreen)(Object)this, true))
            ).bounds(this.width / 2 - 100, topPos, 200, 20).build()
        );
        Component multiplayerDisabledReason = this.callGetMultiplayerDisabledReason();
        boolean multiplayerAllowed = multiplayerDisabledReason == null;
        Tooltip tooltip = multiplayerDisabledReason != null ? Tooltip.create(multiplayerDisabledReason) : null;
        int var6;
        this.addRenderableWidget(Button.builder(Component.translatable("menu.multiplayer"), button -> {
            this.minecraft.setScreen(new CharacterSelectionScreen((TitleScreen)(Object)this, false));
        }).bounds(this.width / 2 - 100, var6 = topPos + spacing, 200, 20).tooltip(tooltip).build()).active = multiplayerAllowed;
        this.addRenderableWidget(
                Button.builder(Component.translatable("menu.online"), button -> this.minecraft.setScreen(new RealmsMainScreen(this)))
                    .bounds(this.width / 2 - 100, topPos = var6 + spacing, 200, 20)
                    .tooltip(tooltip)
                    .build()
            )
            .active = multiplayerAllowed;
        return topPos;
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void onInit(CallbackInfo ci) {
        TitleScreen self = (TitleScreen) (Object) this;
        Button templateButton = Button.builder(
            Component.translatable("minesia.world_template.button"),
            button -> Minecraft.getInstance().setScreen(new WorldTemplateScreen(self))
        ).bounds(self.width / 2 - 100, self.height / 4 + 32 + 24 * 5 + 12, 200, 20).build();
        this.addRenderableWidget(templateButton);
    }
}
