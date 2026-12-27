package com.marrybye.retromcrenewed.modules.textures.client;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.IReloadableResourceManager;
import net.minecraft.client.resources.IResourcePack;
import net.minecraft.init.Items;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.MinecraftForgeClient;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.common.MinecraftForge;

import com.marrybye.retromcrenewed.common.client.model.BlockModels;
import com.marrybye.retromcrenewed.common.ui.config.MbUiRegistry;
import com.marrybye.retromcrenewed.common.ui.config.OptionGroup;
import com.marrybye.retromcrenewed.common.ui.config.OptionScreen;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcons;
import com.marrybye.retromcrenewed.common.util.ModuleLogger;
import com.marrybye.retromcrenewed.core.Module;
import com.marrybye.retromcrenewed.mixins.early.common.client.MinecraftAccessor;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** The blocks, items and screens of 1.7.10 with the textures of 26.4. */
public class TexturesClientModule extends Module {

    static final ModuleLogger LOG = new ModuleLogger("textures", () -> false);

    /** Nothing that a mod would replace. */
    private static final ResourceLocation FILE_OF_THE_GAME = new ResourceLocation("font/glyph_sizes.bin");

    private boolean shown;

    public TexturesClientModule() {
        super("textures");
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        TexturesConfig.FILE.load(event.getModConfigurationDirectory());
        this.shown = TexturesConfig.modernTextures;
        addPack(((MinecraftAccessor) Minecraft.getMinecraft()).retromc$getDefaultResourcePacks());
        ((IReloadableResourceManager) Minecraft.getMinecraft()
            .getResourceManager()).registerReloadListener(new ModernGuiSwitch());
        MinecraftForge.EVENT_BUS.register(this);
        MbUiRegistry.register(
            OptionGroup.INTERFACE,
            new OptionScreen(TexturesConfig.FILE, UiIcons.LAYERS).onSave(this::reload));
    }

    @Override
    public void init(FMLInitializationEvent event) {
        MinecraftForgeClient.registerItemRenderer(Items.bed, new RedBedRenderer());
    }

    /**
     * Right above the game itself, so that mods and the packs of the player win. The game loads all resources again
     * after the mods. In a development environment the pack of Forge contains the files of the game once more.
     */
    private static void addPack(List<IResourcePack> packs) {
        int index = packs.size();
        while (index > 1 && !packs.get(index - 1)
            .resourceExists(FILE_OF_THE_GAME)) index--;
        packs.add(index, new ModernTexturePack());
    }

    private void reload() {
        if (this.shown == TexturesConfig.modernTextures) return;
        this.shown = TexturesConfig.modernTextures;
        Minecraft.getMinecraft()
            .refreshResources();
    }

    @SubscribeEvent
    public void onTextures(TextureStitchEvent.Pre event) {
        if (event.map.getTextureType() != 0) return;
        BlockModels.load(event.map, RedBedRenderer.FOOT);
        BlockModels.load(event.map, RedBedRenderer.HEAD);
    }
}
