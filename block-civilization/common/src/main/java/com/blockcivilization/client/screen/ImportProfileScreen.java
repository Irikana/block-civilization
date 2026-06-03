package com.blockcivilization.client.screen;

import com.blockcivilization.globaldata.CharacterProfileManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class ImportProfileScreen extends Screen {
    private static final int LIST_WIDTH = 200;
    private static final int ITEM_HEIGHT = 24;

    private final Screen lastScreen;
    private @Nullable FileList fileList;
    private @Nullable Button importButton;
    private @Nullable EditBox profileNameInput;
    private List<String> datFiles;

    public ImportProfileScreen(Screen lastScreen) {
        super(Component.translatable("minesia.import_profile.title"));
        this.lastScreen = lastScreen;
        this.datFiles = listDatFiles();
    }

    private static List<String> listDatFiles() {
        List<String> files = new ArrayList<>();
        Path dir = Path.of("block_civilization", "imports");
        if (!Files.exists(dir)) return files;
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(dir, "*.dat")) {
            for (Path entry : stream) {
                files.add(entry.getFileName().toString());
            }
        } catch (IOException ignored) {}
        return files;
    }

    @Override
    protected void init() {
        this.datFiles = listDatFiles();

        int centerX = this.width / 2;

        this.profileNameInput = new EditBox(this.font, centerX - 80, 28, 160, 20, Component.translatable("minesia.import_profile.profile_name"));
        this.profileNameInput.setHint(Component.translatable("minesia.import_profile.profile_name_hint"));
        this.profileNameInput.setMaxLength(32);
        this.addRenderableWidget(this.profileNameInput);

        int listTop = 56;
        int listBottom = this.height - 68;
        int listLeft = centerX - LIST_WIDTH / 2;

        this.fileList = new FileList(this.minecraft, listLeft, listTop, listBottom);
        for (String file : this.datFiles) {
            this.fileList.addFileEntry(new FileEntry(file, this.fileList));
        }
        this.addRenderableWidget(this.fileList);

        int btnY = this.height - 60;
        this.importButton = this.addRenderableWidget(
            Button.builder(Component.translatable("minesia.import_profile.import"), b -> this.onImport())
                .bounds(centerX - 170, btnY, 100, 20).build()
        );
        this.addRenderableWidget(
            Button.builder(Component.translatable("minesia.import_profile.open_folder"), b -> openDirectory(Path.of("block_civilization", "imports")))
                .bounds(centerX - 64, btnY, 100, 20).build()
        );
        this.addRenderableWidget(
            Button.builder(Component.translatable("gui.cancel"), b -> this.minecraft.setScreen(this.lastScreen))
                .bounds(centerX + 42, btnY, 80, 20).build()
        );

        this.updateButtonStatus();
    }

    private void onImport() {
        if (this.fileList == null) return;
        FileEntry selected = this.fileList.getSelected();
        if (selected == null) return;

        String profileName = this.profileNameInput.getValue().trim();
        if (profileName.isEmpty()) {
            profileName = selected.fileName.replace(".dat", "");
        }

        Path importFile = Path.of("block_civilization", "imports", selected.fileName);
        boolean success = CharacterProfileManager.importProfileFromFile(profileName, importFile);
        if (success) {
            this.minecraft.setScreen(this.lastScreen);
        }
    }

    private void updateButtonStatus() {
        boolean hasSelection = this.fileList != null && this.fileList.getSelected() != null;
        if (this.importButton != null) this.importButton.active = hasSelection;
    }

    private static void openDirectory(Path dir) {
        try { Files.createDirectories(dir); } catch (IOException ignored) {}
        try { new ProcessBuilder("explorer", dir.toAbsolutePath().toString()).start(); } catch (Exception ignored) {}
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(this.lastScreen);
    }

    class FileList extends ObjectSelectionList<FileEntry> {
        public FileList(Minecraft minecraft, int left, int top, int bottom) {
            super(minecraft, LIST_WIDTH, bottom - top, top, ITEM_HEIGHT);
            this.setX(left);
        }

        public void addFileEntry(FileEntry entry) {
            this.addEntry(entry);
        }

        @Override
        public int getRowWidth() {
            return LIST_WIDTH;
        }

        @Override
        public void setSelected(@Nullable FileEntry entry) {
            super.setSelected(entry);
            ImportProfileScreen.this.updateButtonStatus();
            if (entry != null && profileNameInput != null) {
                profileNameInput.setValue(entry.fileName.replace(".dat", ""));
            }
        }
    }

    class FileEntry extends ObjectSelectionList.Entry<FileEntry> {
        final String fileName;

        FileEntry(String fileName, FileList list) {
            this.fileName = fileName;
        }

        @Override
        public Component getNarration() {
            return Component.literal(this.fileName);
        }

        @Override
        public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float partialTick) {
            int x = this.getX();
            int y = this.getY();

            if (hovered) {
                graphics.fill(x, y, x + this.getWidth(), y + ITEM_HEIGHT, 0x40FFFFFF);
            }

            graphics.text(ImportProfileScreen.this.font, this.fileName, x + 4, y + 4, 0xFFFFFFFF, false);
        }
    }
}
