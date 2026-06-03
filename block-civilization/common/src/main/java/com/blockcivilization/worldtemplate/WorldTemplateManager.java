package com.blockcivilization.worldtemplate;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class WorldTemplateManager {
    private static final Logger LOGGER = LoggerFactory.getLogger("BlockCivilization/WorldTemplate");

    public static Path getTemplatesDir() {
        return Path.of("block_civilization", "world_templates");
    }

    public static Path getTemplatePath(String templateName) {
        return getTemplatesDir().resolve(sanitizeName(templateName));
    }

    private static String sanitizeName(String name) {
        return name.toLowerCase().replaceAll("[^a-z0-9_-]", "_");
    }

    public static List<String> listTemplates() {
        List<String> templates = new ArrayList<>();
        extractBundledTemplates();
        Path dir = getTemplatesDir();
        if (!Files.exists(dir)) return templates;
        try (Stream<Path> paths = Files.list(dir)) {
            paths.filter(Files::isDirectory)
                .forEach(p -> {
                    Path levelDat = p.resolve("level.dat");
                    if (Files.exists(levelDat)) {
                        templates.add(p.getFileName().toString());
                    }
                });
        } catch (IOException e) {
            LOGGER.error("Failed to list world templates", e);
        }
        return templates;
    }

    private static void extractBundledTemplates() {
        Path markerPath = getTemplatesDir().resolve(".extracted");
        try {
            Files.createDirectories(getTemplatesDir());
        } catch (Exception ignored) {
            return;
        }

        var resource = WorldTemplateManager.class.getResourceAsStream("/data/block_civilization/world_templates/index.txt");
        if (resource == null) return;

        try (var reader = new java.io.BufferedReader(new java.io.InputStreamReader(resource))) {
            String templateName;
            while ((templateName = reader.readLine()) != null) {
                templateName = templateName.trim();
                if (templateName.isEmpty() || templateName.startsWith("#")) continue;

                Path templateDir = getTemplatePath(templateName);
                if (Files.exists(templateDir.resolve("level.dat"))) continue;

                try {
                    Files.createDirectories(templateDir);
                    extractBundledTemplate(templateName, templateDir);
                    LOGGER.info("Extracted bundled template: {}", templateName);
                } catch (Exception e) {
                    LOGGER.error("Failed to extract bundled template {}", templateName, e);
                }
            }
        } catch (Exception e) {
            LOGGER.error("Failed to read bundled template index", e);
        }
    }

    private static void extractBundledTemplate(String templateName, Path targetDir) throws IOException {
        String basePath = "/data/block_civilization/world_templates/" + templateName + "/";
        var indexResource = WorldTemplateManager.class.getResourceAsStream(basePath + "index.txt");
        if (indexResource == null) return;

        try (var reader = new java.io.BufferedReader(new java.io.InputStreamReader(indexResource))) {
            String fileName;
            while ((fileName = reader.readLine()) != null) {
                fileName = fileName.trim();
                if (fileName.isEmpty()) continue;

                var fileResource = WorldTemplateManager.class.getResourceAsStream(basePath + fileName);
                if (fileResource == null) continue;

                Path targetFile = targetDir.resolve(fileName);
                Files.createDirectories(targetFile.getParent());
                Files.copy(fileResource, targetFile, StandardCopyOption.REPLACE_EXISTING);
            }
        }
    }

    public static boolean templateExists(String templateName) {
        return Files.exists(getTemplatePath(templateName).resolve("level.dat"));
    }

    public static boolean exportCurrentWorldAsTemplate(String templateName, Path worldDir) {
        Path templateDir = getTemplatePath(templateName);
        try {
            Files.createDirectories(templateDir);
            copyDirectory(worldDir, templateDir);
            CompoundTag metaTag = new CompoundTag();
            metaTag.putString("TemplateName", templateName);
            metaTag.putLong("CreateTime", System.currentTimeMillis());
            NbtIo.write(metaTag, templateDir.resolve("template_meta.dat"));
            LOGGER.info("Exported world template: {}", templateName);
            return true;
        } catch (IOException e) {
            LOGGER.error("Failed to export world template {}", templateName, e);
            return false;
        }
    }

    public static boolean createWorldFromTemplate(String templateName, String worldName, Path savesDir) {
        Path templateDir = getTemplatePath(templateName);
        if (!Files.exists(templateDir.resolve("level.dat"))) {
            LOGGER.error("Template {} does not exist or is invalid", templateName);
            return false;
        }

        String safeName = worldName.replaceAll("[^a-zA-Z0-9_-]", "_").trim();
        if (safeName.isEmpty()) safeName = "World";

        Path worldDir = savesDir.resolve(safeName);
        int counter = 1;
        while (Files.exists(worldDir)) {
            worldDir = savesDir.resolve(safeName + "_" + counter);
            counter++;
        }

        try {
            Files.createDirectories(worldDir);
            copyDirectory(templateDir, worldDir);

            Path levelDatPath = worldDir.resolve("level.dat");
            if (Files.exists(levelDatPath)) {
                try {
                    CompoundTag levelTag = NbtIo.read(levelDatPath);
                    if (levelTag != null) {
                        CompoundTag dataTag = levelTag.getCompound("Data").orElse(new CompoundTag());
                        dataTag.putString("LevelName", worldName);
                        levelTag.put("Data", dataTag);
                        NbtIo.write(levelTag, levelDatPath);
                    }
                } catch (Exception e) {
                    LOGGER.warn("Failed to update level.dat for world from template", e);
                }
            }

            LOGGER.info("Created world '{}' from template '{}'", worldName, templateName);
            return true;
        } catch (IOException e) {
            LOGGER.error("Failed to create world from template {}", templateName, e);
            return false;
        }
    }

    public static boolean deleteTemplate(String templateName) {
        Path templateDir = getTemplatePath(templateName);
        if (!Files.exists(templateDir)) return false;
        try {
            deleteDirectory(templateDir);
            LOGGER.info("Deleted world template: {}", templateName);
            return true;
        } catch (IOException e) {
            LOGGER.error("Failed to delete world template {}", templateName, e);
            return false;
        }
    }

    public static TemplateInfo getTemplateInfo(String templateName) {
        Path templateDir = getTemplatePath(templateName);
        Path metaPath = templateDir.resolve("template_meta.dat");
        TemplateInfo info = new TemplateInfo(templateName);
        if (Files.exists(metaPath)) {
            try {
                CompoundTag tag = NbtIo.read(metaPath);
                if (tag != null) {
                    info.createTime = tag.getLong("CreateTime").orElse(0L);
                }
            } catch (Exception ignored) {
            }
        }
        return info;
    }

    private static void copyDirectory(Path source, Path target) throws IOException {
        Files.walkFileTree(source, new SimpleFileVisitor<>() {
            @Override
            public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) throws IOException {
                String dirName = dir.getFileName().toString();
                if (dirName.equals("session.lock") || dirName.equals("stats") || dirName.equals("advancements") || dirName.equals("playerdata")) {
                    return FileVisitResult.SKIP_SUBTREE;
                }
                Path targetDir = target.resolve(source.relativize(dir).toString());
                Files.createDirectories(targetDir);
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                String fileName = file.getFileName().toString();
                if (fileName.equals("session.lock") || fileName.endsWith(".tmp") || fileName.startsWith("uid")) {
                    return FileVisitResult.CONTINUE;
                }
                Path targetFile = target.resolve(source.relativize(file).toString());
                try {
                    Files.copy(file, targetFile, StandardCopyOption.REPLACE_EXISTING);
                } catch (IOException e) {
                    LOGGER.warn("Skipped file during copy: {} ({})", fileName, e.getMessage());
                }
                return FileVisitResult.CONTINUE;
            }
        });
    }

    private static void deleteDirectory(Path dir) throws IOException {
        Files.walkFileTree(dir, new SimpleFileVisitor<>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                Files.delete(file);
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult postVisitDirectory(Path d, IOException exc) throws IOException {
                Files.delete(d);
                return FileVisitResult.CONTINUE;
            }
        });
    }

    public static class TemplateInfo {
        public final String name;
        public long createTime;

        public TemplateInfo(String name) {
            this.name = name;
            this.createTime = 0;
        }
    }
}
