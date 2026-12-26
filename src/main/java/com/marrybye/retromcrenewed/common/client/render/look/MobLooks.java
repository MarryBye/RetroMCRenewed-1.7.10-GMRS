package com.marrybye.retromcrenewed.common.client.render.look;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;
import java.util.function.Function;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.client.resources.IReloadableResourceManager;
import net.minecraft.client.resources.IResource;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

import org.apache.commons.io.IOUtils;

import com.marrybye.retromcrenewed.common.client.render.layer.TextureLayers;

/**
 * Finds the {@link MobLook} of a mob. Only the renderers of the game itself are listed, by their exact classes, so
 * other
 * mods that replace or extend them keep what they draw. Our own renderers are a {@link Source}.
 */
public final class MobLooks {

    /** A renderer that knows itself which of its mobs have another look. */
    public interface Source {

        /** @return null for the model of the renderer */
        MobLook<?> getLook(EntityLivingBase entity);
    }

    private static final Map<Class<?>, Function<EntityLivingBase, MobLook<?>>> BY_RENDERER = new HashMap<>();
    private static final Map<ResourceLocation, Boolean> ORIGINAL = new HashMap<>();
    private static final Map<Class<?>, TextureLayers<?>> LAYERS = new HashMap<>();
    private static BooleanSupplier enabled = () -> true;

    private MobLooks() {}

    public static void init(BooleanSupplier condition) {
        enabled = condition;
        ((IReloadableResourceManager) Minecraft.getMinecraft()
            .getResourceManager()).registerReloadListener(manager -> ORIGINAL.clear());
    }

    /** @param look gives null for a mob that is drawn as before */
    public static void add(Class<? extends Render> renderer, Function<EntityLivingBase, MobLook<?>> look) {
        BY_RENDERER.put(renderer, look);
    }

    /** Something over the mobs of a renderer, whatever model they have. */
    public static void addLayers(Class<? extends Render> renderer, TextureLayers<?> layers) {
        LAYERS.put(renderer, layers);
    }

    @SuppressWarnings("unchecked")
    public static void renderLayers(RendererLivingEntity renderer, ModelBase model, EntityLivingBase entity,
        float swing, float amount, float age, float yaw, float pitch, float scale) {
        TextureLayers<EntityLivingBase> layers = (TextureLayers<EntityLivingBase>) LAYERS.get(renderer.getClass());
        if (layers != null) layers.render(model, entity, swing, amount, age, yaw, pitch, scale);
    }

    public static MobLook<?> find(RendererLivingEntity renderer, EntityLivingBase entity) {
        if (!enabled.getAsBoolean()) return null;
        if (renderer instanceof Source source) return source.getLook(entity);
        Function<EntityLivingBase, MobLook<?>> look = BY_RENDERER.get(renderer.getClass());
        return look == null ? null : look.apply(entity);
    }

    /**
     * Whether no resource pack replaces this texture of the game. The textures of packs for 1.7.10 only fit the old
     * models, so a
     * mob whose texture is replaced keeps its model.
     */
    public static boolean isOriginal(ResourceLocation texture) {
        return ORIGINAL.computeIfAbsent(texture, MobLooks::check);
    }

    /**
     * The first pack is that of the game. Others may contain the same file, as Forge does in a development environment.
     */
    private static boolean check(ResourceLocation texture) {
        try {
            List<?> all = Minecraft.getMinecraft()
                .getResourceManager()
                .getAllResources(texture);
            return all.size() == 1 || Arrays.equals(read(all.get(0)), read(all.get(all.size() - 1)));
        } catch (IOException e) {
            return false;
        }
    }

    private static byte[] read(Object resource) throws IOException {
        try (InputStream stream = ((IResource) resource).getInputStream()) {
            return IOUtils.toByteArray(stream);
        }
    }
}
