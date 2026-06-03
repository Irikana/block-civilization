package com.blockcivilization.client.screen;

import com.blockcivilization.globaldata.CharacterProfileManager;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class CreateProfileScreen extends Screen {
    private final Screen lastScreen;
    private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this, 8 + 9 + 8 + 20 + 4, 60);
    private EditBox nameInput;

    public CreateProfileScreen(Screen lastScreen) {
        super(Component.translatable("minesia.create_profile.title"));
        this.lastScreen = lastScreen;
    }

    @Override
    protected void init() {
        LinearLayout header = this.layout.addToHeader(LinearLayout.vertical().spacing(4));
        header.defaultCellSetting().alignHorizontallyCenter();
        header.addChild(new StringWidget(this.title, this.font));

        LinearLayout content = this.layout.addToContents(LinearLayout.vertical().spacing(8));
        content.defaultCellSetting().alignHorizontallyCenter();

        this.nameInput = content.addChild(
            new EditBox(this.font, 200, 20, Component.translatable("minesia.create_profile.name"))
        );
        this.nameInput.setHint(Component.translatable("minesia.create_profile.name_hint"));
        this.nameInput.setMaxLength(32);

        LinearLayout footer = this.layout.addToFooter(LinearLayout.horizontal().spacing(8));
        footer.defaultCellSetting().alignHorizontallyCenter();

        footer.addChild(
            Button.builder(Component.translatable("minesia.create_profile.create"), button -> this.onCreate())
                .width(100).build()
        );
        footer.addChild(
            Button.builder(Component.translatable("gui.cancel"), button -> this.minecraft.setScreen(this.lastScreen))
                .width(100).build()
        );

        this.layout.visitWidgets(widget -> this.addRenderableWidget(widget));
        this.repositionElements();
        this.setInitialFocus(this.nameInput);
    }

    private void onCreate() {
        String name = this.nameInput.getValue().trim();
        if (!name.isEmpty()) {
            boolean success = CharacterProfileManager.createProfile(name);
            if (success) {
                this.minecraft.setScreen(this.lastScreen);
            }
        }
    }

    @Override
    protected void repositionElements() {
        this.layout.arrangeElements();
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(this.lastScreen);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return true;
    }
}
