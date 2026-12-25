package com.marrybye.retromcrenewed.migrator;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipException;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

import com.marrybye.retromcrenewed.migrator.WorldMigrator.Log;

/** A folder or a zip file with one or more worlds. The original is only read; the result lies next to it. */
final class Archive {

    private static final String SUFFIX = " (RetroMC Renewed)";
    private static final int DEEPEST = 5;

    private final Table table;
    private final Log log;

    Archive(Table table, Log log) {
        this.table = table;
        this.log = log;
    }

    /** The new folder or file, or null if there was nothing to convert. */
    Path convert(Path given) throws IOException {
        Path source = given.toAbsolutePath()
            .normalize();
        if (source.endsWith("level.dat")) source = source.getParent();
        String name = source.getFileName()
            .toString();
        if (Files.isDirectory(source)) {
            // Without a copy of it if nothing has to be done.
            if (this.findOld(source)
                .isEmpty()) return null;
            Path copy = getFree(source, name + SUFFIX, "");
            try {
                copy(source, copy);
                this.convertAll(this.findOld(copy));
            } catch (IOException | RuntimeException e) {
                delete(copy);
                throw e;
            }
            return copy;
        }
        if (!name.toLowerCase()
            .endsWith(".zip")) throw new IOException(Messages.get("wrongFile"));
        name = name.substring(0, name.length() - 4);
        Path unpacked = Files.createTempDirectory(source.getParent(), "retromc-");
        try {
            this.log.print("unpack");
            unzip(source, unpacked);
            List<WorldMigrator> worlds = this.findOld(unpacked);
            if (worlds.isEmpty()) return null;
            this.convertAll(worlds);
            this.log.print("pack");
            Path result = getFree(source, name + SUFFIX, ".zip");
            try {
                zip(unpacked, result);
            } catch (IOException | RuntimeException e) {
                Files.deleteIfExists(result);
                throw e;
            }
            return result;
        } finally {
            delete(unpacked);
        }
    }

    private List<WorldMigrator> findOld(Path folder) throws IOException {
        List<Path> found;
        try (Stream<Path> files = Files.walk(folder, DEEPEST)) {
            found = files.filter(file -> file.endsWith("level.dat"))
                .map(Path::getParent)
                .collect(Collectors.toList());
        }
        if (found.isEmpty()) throw new IOException(Messages.get("noWorld"));
        List<WorldMigrator> worlds = new ArrayList<>();
        for (Path world : found) {
            WorldMigrator migrator = new WorldMigrator(this.table, world, this.log);
            if (migrator.prepare()) worlds.add(migrator);
        }
        return worlds;
    }

    private void convertAll(List<WorldMigrator> worlds) throws IOException {
        for (WorldMigrator world : worlds) world.run();
    }

    private static Path getFree(Path source, String name, String end) {
        Path free = source.resolveSibling(name + end);
        for (int i = 2; Files.exists(free); i++) free = source.resolveSibling(name + " " + i + end);
        return free;
    }

    private static List<Path> list(Path folder) throws IOException {
        try (Stream<Path> files = Files.walk(folder)) {
            return files.collect(Collectors.toList());
        }
    }

    private static void copy(Path from, Path to) throws IOException {
        for (Path file : list(from)) {
            Path target = to.resolve(
                from.relativize(file)
                    .toString());
            if (Files.isDirectory(file)) Files.createDirectories(target);
            else Files.copy(file, target);
        }
    }

    /** Only what this program has made. */
    private static void delete(Path folder) throws IOException {
        if (!Files.exists(folder)) return;
        List<Path> files = list(folder);
        files.sort(Comparator.reverseOrder());
        for (Path file : files) Files.deleteIfExists(file);
    }

    private static void unzip(Path archive, Path to) throws IOException {
        try {
            unzip(archive, to, StandardCharsets.UTF_8);
        } catch (ZipException | IllegalArgumentException e) {
            // Names from programs that do not know Unicode.
            unzip(archive, to, Charset.forName("IBM437"));
        }
    }

    private static void unzip(Path archive, Path to, Charset names) throws IOException {
        try (ZipFile zip = new ZipFile(archive.toFile(), names)) {
            for (ZipEntry entry : Collections.list(zip.entries())) {
                Path file = to.resolve(
                    entry.getName()
                        .replace('\\', '/'))
                    .normalize();
                if (!file.startsWith(to)) throw new IOException("Path outside of the archive: " + entry.getName());
                if (entry.isDirectory()) {
                    Files.createDirectories(file);
                    continue;
                }
                Files.createDirectories(file.getParent());
                try (InputStream in = zip.getInputStream(entry)) {
                    Files.copy(in, file, StandardCopyOption.REPLACE_EXISTING);
                }
            }
        }
    }

    private static void zip(Path folder, Path archive) throws IOException {
        try (OutputStream out = Files.newOutputStream(archive); ZipOutputStream zip = new ZipOutputStream(out)) {
            for (Path file : list(folder)) {
                if (file.equals(folder)) continue;
                String name = folder.relativize(file)
                    .toString()
                    .replace('\\', '/');
                boolean isFolder = Files.isDirectory(file);
                zip.putNextEntry(new ZipEntry(isFolder ? name + "/" : name));
                if (!isFolder) Files.copy(file, zip);
                zip.closeEntry();
            }
        }
    }
}
