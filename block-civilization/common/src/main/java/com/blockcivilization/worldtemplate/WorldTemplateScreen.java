package com.blockcivilization.worldtemplate;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class WorldTemplateScreen extends Screen {
    private static final int LIST_WIDTH = 200;
    private static final int ITEM_HEIGHT = 24;

    private @Nullable TemplateList templateList;
    private @Nullable Button createButton;
    private @Nullable Button deleteButton;
    private List<String> templates;

    public WorldTemplateScreen(@Nullable Screen lastScreen) {
        super(Component.translatable("minesia.world_template.title"));
        this.templates = WorldTemplateManager.listTemplates();
    }

    @Override
    protected void init() {
        this.templates = WorldTemplateManager.listTemplates();

        int listTop = 40;
        int listBottom = this.height - 68;
        int listLeft = this.width / 2 - LIST_WIDTH / 2;

        this.templateList = new TemplateList(this.minecraft, listLeft, listTop, listBottom);
        for (String template : this.templates) {
            this.templateList.addTemplateEntry(new TemplateEntry(template, this.templateList));
        }
        this.addRenderableWidget(this.templateList);

        int btnY = this.height - 60;
        int centerX = this.width / 2;

        this.createButton = this.addRenderableWidget(
            Button.builder(Component.translatable("minesia.world_template.create_world"), b -> this.onCreateWorld())
                .bounds(centerX - 194, btnY, 120, 20).build()
        );
        this.deleteButton = this.addRenderableWidget(
            Button.builder(Component.translatable("minesia.world_template.delete"), b -> this.onDeleteTemplate())
                .bounds(centerX - 70, btnY, 80, 20).build()
        );
        this.addRenderableWidget(
            Button.builder(Component.translatable("minesia.world_template.open_folder"), b -> openDirectory(WorldTemplateManager.getTemplatesDir()))
                .bounds(centerX + 14, btnY, 80, 20).build()
        );
        this.addRenderableWidget(
            Button.builder(Component.translatable("gui.back"), b -> this.minecraft.setScreen(new TitleScreen()))
                .bounds(centerX + 98, btnY, 80, 20).build()
        );

        this.updateButtonStatus();
    }

    private void onCreateWorld() {
        if (this.templateList == null) return;
        TemplateEntry selected = this.templateList.getSelected();
        if (selected == null) return;
        this.minecraft.setScreen(new CreateWorldFromTemplateScreen(selected.templateName, null));
    }

    private void onDeleteTemplate() {
        if (this.templateList == null) return;
        TemplateEntry selected = this.templateList.getSelected();
        if (selected == null) return;
        WorldTemplateManager.deleteTemplate(selected.templateName);
        this.templates = WorldTemplateManager.listTemplates();
        this.rebuildWidgets();
    }

    private void updateButtonStatus() {
        boolean hasSelection = this.templateList != null && this.templateList.getSelected() != null;
        if (this.createButton != null) this.createButton.active = hasSelection;
        if (this.deleteButton != null) this.deleteButton.active = hasSelection;
    }

    private static void openDirectory(Path dir) {
        try { Files.createDirectories(dir); } catch (IOException ignored) {}
        try { new ProcessBuilder("explorer", dir.toAbsolutePath().toString()).start(); } catch (Exception ignored) {}
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(new TitleScreen());
    }

    class TemplateList extends ObjectSelectionList<TemplateEntry> {
        public TemplateList(Minecraft minecraft, int left, int top, int bottom) {
            super(minecraft, LIST_WIDTH, bottom - top, top, ITEM_HEIGHT);
            this.setX(left);
        }

        public void addTemplateEntry(TemplateEntry entry) {
            this.addEntry(entry);
        }

        @Override
        public int getRowWidth() {
            return LIST_WIDTH;
        }

        @Override
        public void setSelected(@Nullable TemplateEntry entry) {
            super.setSelected(entry);
            WorldTemplateScreen.this.updateButtonStatus();
        }
    }

    class TemplateEntry extends ObjectSelectionList.Entry<TemplateEntry> {
        final String templateName;

        TemplateEntry(String templateName, TemplateList list) {
            this.templateName = templateName;
        }

        @Override
        public Component getNarration() {
            return Component.literal(this.templateName);
        }

        @Override
        public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float partialTick) {
            int x = this.getX();
            int y = this.getY();
            int w = this.getWidth();

            if (hovered) {
                graphics.fill(x, y, x + w, y + ITEM_HEIGHT, 0x40FFFFFF);
            }

            graphics.text(WorldTemplateScreen.this.font, this.templateName, x + 4, y + 4, 0xFFFFFFFF, false);

            WorldTemplateManager.TemplateInfo info = WorldTemplateManager.getTemplateInfo(this.templateName);
            String infoText = "Template";
            if (info.createTime > 0) {
                infoText = new java.text.SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date(info.createTime));
            }
            int infoX = x + w - WorldTemplateScreen.this.font.width(infoText) - 4;
            graphics.text(WorldTemplateScreen.this.font, infoText, infoX, y + 4, 0xFFAAAAAA, false);
        }
    }
}
