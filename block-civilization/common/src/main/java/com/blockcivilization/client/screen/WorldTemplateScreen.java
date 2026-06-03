package com.blockcivilization.client.screen;

import com.blockcivilization.worldtemplate.WorldTemplateManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.awt.Desktop;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class WorldTemplateScreen extends Screen {
    private static final int LIST_WIDTH = 200;
    private static final int ITEM_HEIGHT = 24;

    private final Screen lastScreen;
    private @Nullable TemplateList templateList;
    private @Nullable Button createButton;
    private @Nullable Button deleteButton;
    private @Nullable EditBox worldNameInput;
    private List<String> templates;

    public WorldTemplateScreen(Screen lastScreen) {
        super(Component.translatable("minesia.world_template.title"));
        this.lastScreen = lastScreen;
        this.templates = WorldTemplateManager.listTemplates();
    }

    @Override
    protected void init() {
        this.templates = WorldTemplateManager.listTemplates();

        int centerX = this.width / 2;
        int nameY = 36;
        this.worldNameInput = this.addRenderableWidget(
            new EditBox(this.font, centerX - 80, nameY, 160, 20, Component.translatable("minesia.world_template.world_name"))
        );
        this.worldNameInput.setHint(Component.translatable("minesia.world_template.world_name_hint"));
        this.worldNameInput.setMaxLength(32);
        this.worldNameInput.setValue("New World");

        int listTop = 62;
        int listBottom = this.height - 68;
        int listLeft = centerX - LIST_WIDTH / 2;

        this.templateList = new TemplateList(this.minecraft, listLeft, listTop, listBottom);
        for (String template : this.templates) {
            this.templateList.addTemplateEntry(new TemplateEntry(template, this.templateList));
        }
        this.addRenderableWidget(this.templateList);

        int btnY = this.height - 60;
        int btnW = 100;
        this.createButton = this.addRenderableWidget(
            Button.builder(Component.translatable("minesia.world_template.create_world"), b -> this.onCreateWorld())
                .bounds(centerX - btnW - 2, btnY, btnW, 20).build()
        );
        this.deleteButton = this.addRenderableWidget(
            Button.builder(Component.translatable("minesia.world_template.delete"), b -> this.onDeleteTemplate())
                .bounds(centerX + 2, btnY, btnW, 20).build()
        );

        int btnY2 = btnY + 24;
        int btnW2 = 74;
        this.addRenderableWidget(
            Button.builder(Component.translatable("minesia.world_template.open_folder"), b -> openDirectory(WorldTemplateManager.getTemplatesDir()))
                .bounds(centerX - btnW2 - 2, btnY2, btnW2, 20).build()
        );
        this.addRenderableWidget(
            Button.builder(Component.translatable("gui.back"), b -> this.minecraft.setScreen(this.lastScreen))
                .bounds(centerX + 2, btnY2, btnW2, 20).build()
        );

        this.updateButtonStatus();
    }

    private void onCreateWorld() {
        if (this.templateList == null) return;
        TemplateEntry selected = this.templateList.getSelected();
        if (selected == null) return;

        String worldName = this.worldNameInput != null ? this.worldNameInput.getValue().trim() : "";
        if (worldName.isEmpty()) worldName = selected.templateName;

        Path savesDir = Minecraft.getInstance().getLevelSource().getBaseDir();
        boolean success = WorldTemplateManager.createWorldFromTemplate(
            selected.templateName, worldName, savesDir
        );

        if (success) {
            this.minecraft.setScreen(new SelectWorldScreen(this.lastScreen));
        }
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
        try {
            Files.createDirectories(dir);
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(dir.toFile());
            }
        } catch (Exception e) {
            try {
                String os = System.getProperty("os.name").toLowerCase();
                if (os.contains("win")) {
                    Runtime.getRuntime().exec("explorer " + dir);
                } else if (os.contains("mac")) {
                    Runtime.getRuntime().exec("open " + dir);
                } else {
                    Runtime.getRuntime().exec("xdg-open " + dir);
                }
            } catch (Exception ignored) {
            }
        }
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(this.lastScreen);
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
