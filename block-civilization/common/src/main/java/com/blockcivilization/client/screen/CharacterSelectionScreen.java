package com.blockcivilization.client.screen;

import com.blockcivilization.config.MinesiaHUDConfig;
import com.blockcivilization.globaldata.CharacterProfileManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.multiplayer.SafetyScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class CharacterSelectionScreen extends Screen {
    private static final int LIST_WIDTH = 200;
    private static final int ITEM_HEIGHT = 24;

    private final boolean singleplayer;
    private @Nullable ProfileList profileList;
    private @Nullable Button continueButton;
    private @Nullable Button deleteButton;
    private @Nullable Button exportButton;
    private List<String> profiles;

    public CharacterSelectionScreen(@Nullable Screen lastScreen, boolean singleplayer) {
        super(Component.translatable("minesia.character_selection.title"));
        this.singleplayer = singleplayer;
        this.profiles = CharacterProfileManager.listProfiles();
    }

    @Override
    protected void init() {
        this.profiles = CharacterProfileManager.listProfiles();

        int listTop = 40;
        int listBottom = this.height - 68;
        int listLeft = this.width / 2 - LIST_WIDTH / 2;

        this.profileList = new ProfileList(this.minecraft, listLeft, listTop, listBottom);
        for (String profile : this.profiles) {
            this.profileList.addProfileEntry(new ProfileEntry(profile, this.profileList));
        }
        this.addRenderableWidget(this.profileList);

        int btnY = this.height - 60;
        int btnW = 100;
        int centerX = this.width / 2;

        this.continueButton = this.addRenderableWidget(
            Button.builder(Component.translatable("minesia.character_selection.continue"), b -> this.onContinue())
                .bounds(centerX - btnW - 2, btnY, btnW, 20).build()
        );
        this.addRenderableWidget(
            Button.builder(Component.translatable("minesia.character_selection.create"), b -> this.onCreateProfile())
                .bounds(centerX + 2, btnY, btnW, 20).build()
        );

        int btnY2 = btnY + 24;
        int btnW2 = 74;
        this.deleteButton = this.addRenderableWidget(
            Button.builder(Component.translatable("minesia.character_selection.delete"), b -> this.onDeleteProfile())
                .bounds(centerX - btnW2 * 2 - 4, btnY2, btnW2, 20).build()
        );
        this.exportButton = this.addRenderableWidget(
            Button.builder(Component.translatable("minesia.character_selection.export"), b -> this.onExportProfile())
                .bounds(centerX - btnW2 - 2, btnY2, btnW2, 20).build()
        );
        this.addRenderableWidget(
            Button.builder(Component.translatable("minesia.character_selection.import"), b -> this.onImportProfile())
                .bounds(centerX, btnY2, btnW2, 20).build()
        );
        this.addRenderableWidget(
            Button.builder(Component.translatable("minesia.character_selection.skip"), b -> this.onSkip())
                .bounds(centerX + btnW2 + 2, btnY2, btnW2, 20).build()
        );
        this.addRenderableWidget(
            Button.builder(Component.translatable("gui.back"), b -> this.onBack())
                .bounds(centerX + btnW2 * 2 + 4, btnY2, btnW2, 20).build()
        );

        this.updateButtonStatus();
    }

    private void onContinue() {
        if (this.profileList != null) {
            ProfileEntry selected = this.profileList.getSelected();
            if (selected != null) {
                MinesiaHUDConfig.setSelectedProfile(selected.profileName);
                try {
                    var user = Minecraft.getInstance().getUser();
                    CharacterProfileManager.setActiveProfile(user.getProfileId(), selected.profileName);
                } catch (Exception ignored) {
                }
            }
        }
        this.proceedToNextScreen();
    }

    private void onCreateProfile() {
        this.minecraft.setScreen(new CreateProfileScreen(this));
    }

    private void onDeleteProfile() {
        if (this.profileList != null) {
            ProfileEntry selected = this.profileList.getSelected();
            if (selected != null) {
                CharacterProfileManager.deleteProfile(selected.profileName);
                this.profiles = CharacterProfileManager.listProfiles();
                this.rebuildWidgets();
            }
        }
    }

    private void onExportProfile() {
        if (this.profileList == null) return;
        ProfileEntry selected = this.profileList.getSelected();
        if (selected == null) return;
        CharacterProfileManager.exportProfile(selected.profileName, selected.profileName);
        openDirectory(Path.of("block_civilization", "exports"));
    }

    private void onImportProfile() {
        this.minecraft.setScreen(new ImportProfileScreen(this));
    }

    private void onSkip() {
        MinesiaHUDConfig.setSelectedProfile("");
        this.proceedToNextScreen();
    }

    private void onBack() {
        this.minecraft.setScreen(new TitleScreen());
    }

    private static void openDirectory(Path dir) {
        try { Files.createDirectories(dir); } catch (IOException ignored) {}
        try { new ProcessBuilder("explorer", dir.toAbsolutePath().toString()).start(); } catch (Exception ignored) {}
    }

    private void proceedToNextScreen() {
        if (this.singleplayer) {
            this.minecraft.setScreen(new SelectWorldScreen(new TitleScreen()));
        } else {
            Screen screen = this.minecraft.options.skipMultiplayerWarning
                ? new JoinMultiplayerScreen(new TitleScreen())
                : new SafetyScreen(new TitleScreen());
            this.minecraft.setScreen(screen);
        }
    }

    private void updateButtonStatus() {
        boolean hasSelection = this.profileList != null && this.profileList.getSelected() != null;
        if (this.continueButton != null) this.continueButton.active = hasSelection;
        if (this.deleteButton != null) this.deleteButton.active = hasSelection;
        if (this.exportButton != null) this.exportButton.active = hasSelection;
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(new TitleScreen());
    }

    class ProfileList extends ObjectSelectionList<ProfileEntry> {
        public ProfileList(Minecraft minecraft, int left, int top, int bottom) {
            super(minecraft, LIST_WIDTH, bottom - top, top, ITEM_HEIGHT);
            this.setX(left);
        }

        public void addProfileEntry(ProfileEntry entry) {
            this.addEntry(entry);
        }

        @Override
        public int getRowWidth() {
            return LIST_WIDTH;
        }

        @Override
        public void setSelected(@Nullable ProfileEntry entry) {
            super.setSelected(entry);
            CharacterSelectionScreen.this.updateButtonStatus();
        }
    }

    class ProfileEntry extends ObjectSelectionList.Entry<ProfileEntry> {
        final String profileName;

        ProfileEntry(String profileName, ProfileList list) {
            this.profileName = profileName;
        }

        @Override
        public Component getNarration() {
            return Component.literal(this.profileName);
        }

        @Override
        public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float partialTick) {
            int x = this.getX();
            int y = this.getY();
            int w = this.getWidth();

            if (hovered) {
                graphics.fill(x, y, x + w, y + ITEM_HEIGHT, 0x40FFFFFF);
            }

            graphics.text(CharacterSelectionScreen.this.font, this.profileName, x + 4, y + 4, 0xFFFFFFFF, false);

            String infoText = "Lv: --";
            try {
                var data = CharacterProfileManager.loadProfileData(this.profileName);
                if (data != null) {
                    infoText = "Lv:" + data.getMinesiaLevel() + " HP:" + (int) data.getHealth() + " Hunger:" + data.getFoodLevel();
                } else {
                    infoText = "New Profile";
                }
            } catch (Exception ignored) {}
            int infoX = x + w - CharacterSelectionScreen.this.font.width(infoText) - 4;
            graphics.text(CharacterSelectionScreen.this.font, infoText, infoX, y + 4, 0xFFAAAAAA, false);
        }
    }
}
