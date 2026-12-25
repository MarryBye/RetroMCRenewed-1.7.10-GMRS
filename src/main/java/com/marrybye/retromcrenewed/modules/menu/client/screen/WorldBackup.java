package com.marrybye.retromcrenewed.modules.menu.client.screen;

import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import net.minecraft.client.Minecraft;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** LevelStorageAccess.makeWorldBackup: a zip file in the folder "backups" beside "saves". */
final class WorldBackup {

    private static final Logger LOG = LogManager.getLogger("WorldBackup");

    private WorldBackup() {}

    static File saves() {
        return new File(Minecraft.getMinecraft().mcDataDir, "saves");
    }

    static File folder() {
        File folder = new File(Minecraft.getMinecraft().mcDataDir, "backups");
        folder.mkdirs();
        return folder;
    }

    /** Returns null if it did not work. */
    static File create(String world) {
        String name = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss").format(new Date()) + "_" + world;
        File file = new File(folder(), name + ".zip");
        for (int number = 1; file.exists(); number++) file = new File(folder(), name + "_" + number + ".zip");
        Path root = new File(saves(), world).toPath();
        try (ZipOutputStream zip = new ZipOutputStream(new BufferedOutputStream(new FileOutputStream(file)))) {
            Files.walkFileTree(root, new SimpleFileVisitor<Path>() {

                @Override
                public FileVisitResult visitFile(Path path, BasicFileAttributes attributes) throws IOException {
                    if (path.endsWith("session.lock")) return FileVisitResult.CONTINUE;
                    String entry = world + "/"
                        + root.relativize(path)
                            .toString()
                            .replace('\\', '/');
                    zip.putNextEntry(new ZipEntry(entry));
                    Files.copy(path, zip);
                    zip.closeEntry();
                    return FileVisitResult.CONTINUE;
                }
            });
            return file;
        } catch (IOException e) {
            LOG.error("Could not make a backup of the world {}", world, e);
        }
        file.delete();
        return null;
    }
}
