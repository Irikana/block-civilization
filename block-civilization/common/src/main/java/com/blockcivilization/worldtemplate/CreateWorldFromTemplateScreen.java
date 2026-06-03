package com.blockcivilization.worldtemplate;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.nio.file.Path;

public class CreateWorldFromTemplateScreen extends Screen {
    private final String templateName;
    private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this, 40, 64);
    private @Nullable EditBox nameInput;

    public CreateWorldFromTemplateScreen(String templateName, @Nullable Screen lastScreen) {
        super(Component.translatable("minesia.world_template.create_world_title", templateName));
        this.templateName = templateName;
    }

    @Override
    protected void init() {
        LinearLayout header = this.layout.addToHeader(LinearLayout.vertical().spacing(4));
        header.defaultCellSetting().alignHorizontallyCenter();
        header.addChild(new StringWidget(this.title, this.font));

        LinearLayout content = this.layout.addToContents(LinearLayout.vertical().spacing(8));
        content.defaultCellSetting().alignHorizontallyCenter();

        LinearLayout nameRow = content.addChild(LinearLayout.horizontal().spacing(8));
        nameRow.defaultCellSetting().alignVerticallyMiddle();
        nameRow.addChild(new StringWidget(Component.translatable("minesia.world_template.world_name"), this.font));
        this.nameInput = nameRow.addChild(
            new EditBox(this.font, 160, 20, Component.translatable("minesia.world_template.world_name"))
        );
        this.nameInput.setHint(Component.translatable("minesia.world_template.world_name_hint"));
        this.nameInput.setMaxLength(32);
        this.nameInput.setValue(this.templateName);

        LinearLayout footer = this.layout.addToFooter(LinearLayout.horizontal().spacing(8));
        footer.defaultCellSetting().alignHorizontallyCenter();

        footer.addChild(
            Button.builder(Component.translatable("minesia.world_template.create_world"), button -> this.onCreate())
                .width(100).build()
        );
        footer.addChild(
            Button.builder(Component.translatable("gui.cancel"), button -> this.onCancel())
                .width(100).build()
        );

        this.layout.visitWidgets(widget -> this.addRenderableWidget(widget));
        this.repositionElements();
        this.setInitialFocus(this.nameInput);
    }

    private void onCreate() {
        String worldName = this.nameInput.getValue().trim();
        if (worldName.isEmpty()) worldName = this.templateName;

        Path savesDir = Minecraft.getInstance().getLevelSource().getBaseDir();
        boolean success = WorldTemplateManager.createWorldFromTemplate(
            this.templateName, worldName, savesDir
        );

        if (success) {
            this.minecraft.setScreen(new SelectWorldScreen(new TitleScreen()));
        }
    }

    private void onCancel() {
        this.minecraft.setScreen(new WorldTemplateScreen(new TitleScreen()));
    }

    @Override
    protected void repositionElements() {
        this.layout.arrangeElements();
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(new WorldTemplateScreen(new TitleScreen()));
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return true;
    }
}
