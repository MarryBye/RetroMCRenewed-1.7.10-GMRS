package com.marrybye.retromcrenewed.modules.emi.client.screen;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.AbstractResourcePack;
import net.minecraft.client.resources.FallbackResourceManager;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourceManagerReloadListener;
import net.minecraft.client.resources.IResourcePack;
import net.minecraft.client.resources.SimpleReloadableResourceManager;
import net.minecraft.util.ResourceLocation;

import com.marrybye.retromcrenewed.api.emi.shim.Immutable;
import com.marrybye.retromcrenewed.api.emi.shim.resource.ResourceReloader;
import com.marrybye.retromcrenewed.modules.emi.client.EmiPort;
import com.marrybye.retromcrenewed.modules.emi.client.data.EmiData;
import com.marrybye.retromcrenewed.modules.emi.client.runtime.EmiReloadManager;

public class EmiResourceManager implements IResourceManagerReloadListener {

    public static EmiResourceManager instance = new EmiResourceManager();
    private static final Map<IResourcePack, List<String>> PACK_PATHS = new WeakHashMap<>();

    @Override
    public void onResourceManagerReload(IResourceManager resourceManager) {
        Minecraft client = Minecraft.getMinecraft();
        EmiData.init(ResourceReloader::reload);
        if (client.theWorld != null) {
            EmiReloadManager.reloadTags();
            EmiReloadManager.reloadRecipes();
        }
    }

    public Set<ResourceLocation> findResources(IResourceManager manager, String startingPath,
        Predicate<ResourceLocation> allowedPathPredicate) {
        if (!(manager instanceof SimpleReloadableResourceManager srm)) {
            return Immutable.setOf();
        }
        Set<ResourceLocation> result = new LinkedHashSet<>();
        for (String namespace : manager.getResourceDomains()) {
            FallbackResourceManager frm = srm.domainResourceManagers.get(namespace);
            if (frm == null) {
                continue;
            }
            String assetPrefix = "assets/" + namespace + "/";
            for (IResourcePack pack : frm.resourcePacks) {
                Stream<String> relativePaths = getPackPaths(pack).stream()
                    .filter(p -> p.startsWith(assetPrefix))
                    .map(p -> p.substring(assetPrefix.length()));
                relativePaths.filter(rel -> rel.startsWith(startingPath + "/"))
                    .map(rel -> EmiPort.id(namespace, rel))
                    .filter(allowedPathPredicate)
                    .forEach(result::add);
            }
        }
        return result;
    }

    private static List<String> getPackPaths(IResourcePack key) {
        synchronized (PACK_PATHS) {
            return PACK_PATHS.computeIfAbsent(key, p -> {
                if (p instanceof AbstractResourcePack pack && pack.resourcePackFile.isFile()) {
                    try (ZipFile zip = new ZipFile(pack.resourcePackFile)) {
                        return zip.stream()
                            .filter(ze -> !ze.isDirectory())
                            .map(ZipEntry::getName)
                            .filter(name -> name.startsWith("assets/"))
                            .collect(Collectors.toList());
                    } catch (IOException ignored) {}
                } else if (p instanceof AbstractResourcePack pack) {
                    Path assets = pack.resourcePackFile.toPath()
                        .resolve("assets");
                    if (Files.isDirectory(assets)) {
                        try (Stream<Path> walk = Files.walk(assets)) {
                            return walk.filter(Files::isRegularFile)
                                .map(assets::relativize)
                                .map(Path::toString)
                                .map(s -> s.replace(File.separatorChar, '/'))
                                .map(s -> "assets/" + s)
                                .collect(Collectors.toList());
                        } catch (IOException ignored) {}
                    }
                }
                return Immutable.listOf();
            });
        }
    }
}
