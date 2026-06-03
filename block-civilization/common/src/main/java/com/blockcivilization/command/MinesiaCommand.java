package com.blockcivilization.command;

import com.blockcivilization.config.MinesiaHUDConfig;
import com.blockcivilization.globaldata.CharacterProfileManager;
import com.blockcivilization.globaldata.GlobalDataManager;
import com.blockcivilization.globaldata.GlobalPlayerData;
import com.blockcivilization.minesia.MinesiaManager;
import com.blockcivilization.network.HUDConfigSyncPacket;
import com.blockcivilization.worldtemplate.WorldTemplateManager;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;

public class MinesiaCommand {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            Commands.literal("minesia")
                .then(Commands.literal("hud")
                    .then(Commands.literal("on")
                        .executes(MinesiaCommand::enableHud))
                    .then(Commands.literal("off")
                        .executes(MinesiaCommand::disableHud))
                    .then(Commands.literal("toggle")
                        .executes(MinesiaCommand::toggleHud))
                    .then(Commands.literal("opacity")
                        .then(Commands.argument("value", DoubleArgumentType.doubleArg(0.1, 1.0))
                            .executes(MinesiaCommand::setOpacity)))
                    .then(Commands.literal("scale")
                        .then(Commands.argument("value", DoubleArgumentType.doubleArg(0.5, 2.0))
                            .executes(MinesiaCommand::setScale)))
                )
                .then(Commands.literal("level")
                    .executes(MinesiaCommand::showLevel))
                .then(Commands.literal("experience")
                    .executes(MinesiaCommand::showExperience)
                    .then(Commands.literal("set")
                        .then(Commands.argument("amount", FloatArgumentType.floatArg(0))
                            .executes(MinesiaCommand::setExperience)))
                    .then(Commands.literal("add")
                        .then(Commands.argument("amount", FloatArgumentType.floatArg(0))
                            .executes(MinesiaCommand::addExperience)))
                )
                .then(Commands.literal("hotbar")
                    .then(Commands.literal("fixed")
                        .executes(MinesiaCommand::setHotbarFixed))
                    .then(Commands.literal("ondemand")
                        .executes(MinesiaCommand::setHotbarOnDemand))
                )
                .then(Commands.literal("shield")
                    .then(Commands.literal("regendelay")
                        .executes(MinesiaCommand::showShieldRegenDelay)
                        .then(Commands.argument("ticks", IntegerArgumentType.integer(0, 6000))
                            .executes(MinesiaCommand::setShieldRegenDelay)))
                )
                .then(Commands.literal("profile")
                    .then(Commands.literal("list")
                        .executes(MinesiaCommand::listProfiles))
                    .then(Commands.literal("create")
                        .then(Commands.argument("name", StringArgumentType.word())
                            .executes(MinesiaCommand::createProfile)))
                    .then(Commands.literal("select")
                        .then(Commands.argument("name", StringArgumentType.word())
                            .executes(MinesiaCommand::selectProfile)))
                    .then(Commands.literal("current")
                        .executes(MinesiaCommand::currentProfile))
                    .then(Commands.literal("delete")
                        .then(Commands.argument("name", StringArgumentType.word())
                            .executes(MinesiaCommand::deleteProfile)))
                    .then(Commands.literal("export")
                        .then(Commands.argument("name", StringArgumentType.word())
                            .executes(MinesiaCommand::exportProfile)))
                    .then(Commands.literal("import")
                        .then(Commands.argument("filename", StringArgumentType.word())
                            .then(Commands.argument("profilename", StringArgumentType.word())
                                .executes(MinesiaCommand::importProfile))))
                )
                .then(Commands.literal("global")
                    .then(Commands.literal("save")
                        .executes(MinesiaCommand::globalSave))
                    .then(Commands.literal("export")
                        .then(Commands.argument("filename", StringArgumentType.word())
                            .executes(MinesiaCommand::globalExport)))
                    .then(Commands.literal("import")
                        .then(Commands.argument("filename", StringArgumentType.word())
                            .executes(MinesiaCommand::globalImport)))
                )
                .then(Commands.literal("debug")
                    .then(Commands.literal("on")
                        .executes(MinesiaCommand::enableDebug))
                    .then(Commands.literal("off")
                        .executes(MinesiaCommand::disableDebug))
                    .then(Commands.literal("toggle")
                        .executes(MinesiaCommand::toggleDebug))
                )
                .then(Commands.literal("template")
                    .then(Commands.literal("list")
                        .executes(MinesiaCommand::listTemplates))
                    .then(Commands.literal("export")
                        .then(Commands.argument("name", StringArgumentType.word())
                            .executes(MinesiaCommand::exportTemplate)))
                    .then(Commands.literal("delete")
                        .then(Commands.argument("name", StringArgumentType.word())
                            .executes(MinesiaCommand::deleteTemplate)))
                    .then(Commands.literal("create")
                        .then(Commands.argument("template", StringArgumentType.word())
                            .then(Commands.argument("worldname", StringArgumentType.word())
                                .executes(MinesiaCommand::createWorldFromTemplate))))
                )
        );
    }

    private static void syncConfigToPlayer(ServerPlayer player) {
        HUDConfigSyncPacket packet = new HUDConfigSyncPacket(
            MinesiaHUDConfig.isEnabled(),
            MinesiaHUDConfig.isDebugEnabled(),
            MinesiaHUDConfig.getOpacity(),
            MinesiaHUDConfig.getScale(),
            MinesiaHUDConfig.getHotbarMode()
        );
        MinesiaCommandSyncHelper.sendHUDConfigSync(player, packet);
    }

    private static void syncConfigIfPlayer(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = context.getSource().getPlayer();
        if (player != null) {
            syncConfigToPlayer(player);
        }
    }

    private static int enableHud(CommandContext<CommandSourceStack> context) {
        MinesiaHUDConfig.setEnabled(true);
        syncConfigIfPlayer(context);
        context.getSource().sendSuccess(() -> Component.translatable("minesia.command.hud_enabled"), true);
        return 1;
    }

    private static int disableHud(CommandContext<CommandSourceStack> context) {
        MinesiaHUDConfig.setEnabled(false);
        syncConfigIfPlayer(context);
        context.getSource().sendSuccess(() -> Component.translatable("minesia.command.hud_disabled"), true);
        return 1;
    }

    private static int toggleHud(CommandContext<CommandSourceStack> context) {
        MinesiaHUDConfig.setEnabled(!MinesiaHUDConfig.isEnabled());
        syncConfigIfPlayer(context);
        boolean enabled = MinesiaHUDConfig.isEnabled();
        context.getSource().sendSuccess(() -> Component.translatable(
            enabled ? "minesia.command.hud_enabled" : "minesia.command.hud_disabled"
        ), true);
        return 1;
    }

    private static int setOpacity(CommandContext<CommandSourceStack> context) {
        double value = DoubleArgumentType.getDouble(context, "value");
        MinesiaHUDConfig.setOpacity((float) value);
        syncConfigIfPlayer(context);
        context.getSource().sendSuccess(() -> Component.translatable(
            "minesia.command.hud_opacity_set", String.format("%.1f", MinesiaHUDConfig.getOpacity())
        ), true);
        return 1;
    }

    private static int setScale(CommandContext<CommandSourceStack> context) {
        double value = DoubleArgumentType.getDouble(context, "value");
        MinesiaHUDConfig.setScale((float) value);
        syncConfigIfPlayer(context);
        context.getSource().sendSuccess(() -> Component.translatable(
            "minesia.command.hud_scale_set", String.format("%.1f", MinesiaHUDConfig.getScale())
        ), true);
        return 1;
    }

    private static int showLevel(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = context.getSource().getPlayer();
        if (player == null) return 0;
        int level = MinesiaManager.getMinesiaData(player).getLevel();
        context.getSource().sendSuccess(() -> Component.translatable("minesia.command.level", level), false);
        return 1;
    }

    private static int showExperience(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = context.getSource().getPlayer();
        if (player == null) return 0;
        var data = MinesiaManager.getMinesiaData(player);
        context.getSource().sendSuccess(() -> Component.translatable(
            "minesia.command.experience", data.getLevel(), String.format("%.1f", data.getExperience()), String.format("%.1f", data.getExperienceToNextLevel())
        ), false);
        return 1;
    }

    private static int setExperience(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = context.getSource().getPlayer();
        if (player == null) return 0;
        float amount = FloatArgumentType.getFloat(context, "amount");
        MinesiaManager.setExperience(player, amount);
        var data = MinesiaManager.getMinesiaData(player);
        context.getSource().sendSuccess(() -> Component.translatable(
            "minesia.command.experience_set", String.format("%.1f", amount), data.getLevel()
        ), true);
        return 1;
    }

    private static int addExperience(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = context.getSource().getPlayer();
        if (player == null) return 0;
        float amount = FloatArgumentType.getFloat(context, "amount");
        MinesiaManager.addExperience(player, amount);
        var data = MinesiaManager.getMinesiaData(player);
        context.getSource().sendSuccess(() -> Component.translatable(
            "minesia.command.experience_add", String.format("%.1f", amount), data.getLevel(), String.format("%.1f", data.getExperience())
        ), true);
        return 1;
    }

    private static int setHotbarFixed(CommandContext<CommandSourceStack> context) {
        MinesiaHUDConfig.setHotbarMode(MinesiaHUDConfig.HOTBAR_MODE_FIXED);
        syncConfigIfPlayer(context);
        context.getSource().sendSuccess(() -> Component.translatable("minesia.command.hotbar_fixed"), true);
        return 1;
    }

    private static int setHotbarOnDemand(CommandContext<CommandSourceStack> context) {
        MinesiaHUDConfig.setHotbarMode(MinesiaHUDConfig.HOTBAR_MODE_ON_DEMAND);
        syncConfigIfPlayer(context);
        context.getSource().sendSuccess(() -> Component.translatable("minesia.command.hotbar_ondemand"), true);
        return 1;
    }

    private static int showShieldRegenDelay(CommandContext<CommandSourceStack> context) {
        int delay = MinesiaHUDConfig.getShieldRegenDelay();
        context.getSource().sendSuccess(() -> Component.translatable(
            "minesia.command.shield_regen_delay", delay, String.format("%.1f", delay / 20.0F)
        ), false);
        return 1;
    }

    private static int setShieldRegenDelay(CommandContext<CommandSourceStack> context) {
        int ticks = IntegerArgumentType.getInteger(context, "ticks");
        MinesiaHUDConfig.setShieldRegenDelay(ticks);
        context.getSource().sendSuccess(() -> Component.translatable(
            "minesia.command.shield_regen_delay_set", MinesiaHUDConfig.getShieldRegenDelay(), String.format("%.1f", MinesiaHUDConfig.getShieldRegenDelay() / 20.0F)
        ), true);
        return 1;
    }

    private static int listProfiles(CommandContext<CommandSourceStack> context) {
        List<String> profiles = CharacterProfileManager.listProfiles();
        if (profiles.isEmpty()) {
            context.getSource().sendSuccess(() -> Component.translatable("minesia.command.profile_list_empty"), false);
        } else {
            String profileList = String.join(", ", profiles);
            context.getSource().sendSuccess(() -> Component.translatable("minesia.command.profile_list", profileList), false);
        }
        return 1;
    }

    private static int createProfile(CommandContext<CommandSourceStack> context) {
        String name = StringArgumentType.getString(context, "name");
        boolean success = CharacterProfileManager.createProfile(name);
        if (success) {
            context.getSource().sendSuccess(() -> Component.translatable("minesia.command.profile_create_success", name), true);
        } else {
            context.getSource().sendFailure(Component.translatable("minesia.command.profile_create_fail", name));
        }
        return success ? 1 : 0;
    }

    private static int selectProfile(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = context.getSource().getPlayer();
        if (player == null) return 0;
        String name = StringArgumentType.getString(context, "name");
        if (!CharacterProfileManager.profileExists(name)) {
            context.getSource().sendFailure(Component.translatable("minesia.command.profile_not_found", name));
            return 0;
        }
        GlobalDataManager.autoSave(player);
        CharacterProfileManager.setActiveProfile(player.getUUID(), name);
        GlobalPlayerData profileData = CharacterProfileManager.loadProfileData(name);
        if (profileData != null) {
            profileData.applyToPlayer(player);
        }
        context.getSource().sendSuccess(() -> Component.translatable("minesia.command.profile_select", name), true);
        return 1;
    }

    private static int currentProfile(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = context.getSource().getPlayer();
        if (player == null) return 0;
        String current = CharacterProfileManager.getActiveProfile(player.getUUID());
        if (current != null) {
            context.getSource().sendSuccess(() -> Component.translatable("minesia.command.profile_current", current), false);
        } else {
            context.getSource().sendSuccess(() -> Component.translatable("minesia.command.profile_none"), false);
        }
        return 1;
    }

    private static int deleteProfile(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = context.getSource().getPlayer();
        String name = StringArgumentType.getString(context, "name");
        boolean success = CharacterProfileManager.deleteProfile(name);
        if (success) {
            if (player != null && name.equals(CharacterProfileManager.getActiveProfile(player.getUUID()))) {
                CharacterProfileManager.clearActiveProfile(player.getUUID());
            }
            context.getSource().sendSuccess(() -> Component.translatable("minesia.command.profile_delete_success", name), true);
        } else {
            context.getSource().sendFailure(Component.translatable("minesia.command.profile_not_found", name));
        }
        return success ? 1 : 0;
    }

    private static int exportProfile(CommandContext<CommandSourceStack> context) {
        String name = StringArgumentType.getString(context, "name");
        boolean success = CharacterProfileManager.exportProfile(name, name);
        if (success) {
            context.getSource().sendSuccess(() -> Component.translatable("minesia.command.profile_export_success", name), true);
        } else {
            context.getSource().sendFailure(Component.translatable("minesia.command.profile_export_fail", name));
        }
        return success ? 1 : 0;
    }

    private static int importProfile(CommandContext<CommandSourceStack> context) {
        String filename = StringArgumentType.getString(context, "filename");
        String profileName = StringArgumentType.getString(context, "profilename");
        boolean success = CharacterProfileManager.importProfile(filename, profileName);
        if (success) {
            context.getSource().sendSuccess(() -> Component.translatable("minesia.command.profile_import_success", profileName), true);
        } else {
            context.getSource().sendFailure(Component.translatable("minesia.command.profile_import_fail", filename));
        }
        return success ? 1 : 0;
    }

    private static int enableDebug(CommandContext<CommandSourceStack> context) {
        MinesiaHUDConfig.setDebugEnabled(true);
        syncConfigIfPlayer(context);
        context.getSource().sendSuccess(() -> Component.translatable("minesia.command.debug_enabled"), true);
        return 1;
    }

    private static int disableDebug(CommandContext<CommandSourceStack> context) {
        MinesiaHUDConfig.setDebugEnabled(false);
        syncConfigIfPlayer(context);
        context.getSource().sendSuccess(() -> Component.translatable("minesia.command.debug_disabled"), true);
        return 1;
    }

    private static int toggleDebug(CommandContext<CommandSourceStack> context) {
        MinesiaHUDConfig.setDebugEnabled(!MinesiaHUDConfig.isDebugEnabled());
        syncConfigIfPlayer(context);
        boolean enabled = MinesiaHUDConfig.isDebugEnabled();
        context.getSource().sendSuccess(() -> Component.translatable(
            enabled ? "minesia.command.debug_enabled" : "minesia.command.debug_disabled"
        ), true);
        return 1;
    }

    private static int globalSave(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = context.getSource().getPlayer();
        if (player == null) return 0;
        GlobalDataManager.autoSave(player);
        context.getSource().sendSuccess(() -> Component.translatable("minesia.command.global_save"), true);
        return 1;
    }

    private static int globalExport(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = context.getSource().getPlayer();
        if (player == null) return 0;
        String filename = StringArgumentType.getString(context, "filename");
        boolean success = GlobalDataManager.exportPlayerData(player.getUUID(), filename);
        if (success) {
            context.getSource().sendSuccess(() -> Component.translatable("minesia.command.global_export_success", filename), true);
        } else {
            context.getSource().sendFailure(Component.translatable("minesia.command.global_export_fail"));
        }
        return success ? 1 : 0;
    }

    private static int globalImport(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = context.getSource().getPlayer();
        if (player == null) return 0;
        String filename = StringArgumentType.getString(context, "filename");
        boolean success = GlobalDataManager.importPlayerData(player, filename);
        if (success) {
            context.getSource().sendSuccess(() -> Component.translatable("minesia.command.global_import_success", filename), true);
        } else {
            context.getSource().sendFailure(Component.translatable("minesia.command.global_import_fail"));
        }
        return success ? 1 : 0;
    }

    private static int listTemplates(CommandContext<CommandSourceStack> context) {
        java.util.List<String> templates = WorldTemplateManager.listTemplates();
        if (templates.isEmpty()) {
            context.getSource().sendSuccess(() -> Component.translatable("minesia.command.template_list_empty"), false);
        } else {
            String templateList = String.join(", ", templates);
            context.getSource().sendSuccess(() -> Component.translatable("minesia.command.template_list", templateList), false);
        }
        return 1;
    }

    private static int exportTemplate(CommandContext<CommandSourceStack> context) {
        String name = StringArgumentType.getString(context, "name");
        java.nio.file.Path worldDir = context.getSource().getServer()
            .getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT);
        boolean success = WorldTemplateManager.exportCurrentWorldAsTemplate(name, worldDir);
        if (success) {
            context.getSource().sendSuccess(() -> Component.translatable("minesia.command.template_export_success", name), true);
        } else {
            context.getSource().sendFailure(Component.translatable("minesia.command.template_export_fail", name));
        }
        return success ? 1 : 0;
    }

    private static int deleteTemplate(CommandContext<CommandSourceStack> context) {
        String name = StringArgumentType.getString(context, "name");
        boolean success = WorldTemplateManager.deleteTemplate(name);
        if (success) {
            context.getSource().sendSuccess(() -> Component.translatable("minesia.command.template_delete_success", name), true);
        } else {
            context.getSource().sendFailure(Component.translatable("minesia.command.template_not_found", name));
        }
        return success ? 1 : 0;
    }

    private static int createWorldFromTemplate(CommandContext<CommandSourceStack> context) {
        String templateName = StringArgumentType.getString(context, "template");
        String worldName = StringArgumentType.getString(context, "worldname");
        java.nio.file.Path savesDir = context.getSource().getServer()
            .getWorldPath(net.minecraft.world.level.storage.LevelResource.DATA)
            .getParent().getParent();
        boolean success = WorldTemplateManager.createWorldFromTemplate(templateName, worldName, savesDir);
        if (success) {
            context.getSource().sendSuccess(() -> Component.translatable("minesia.command.template_create_success", worldName, templateName), true);
        } else {
            context.getSource().sendFailure(Component.translatable("minesia.command.template_create_fail", templateName));
        }
        return success ? 1 : 0;
    }
}
