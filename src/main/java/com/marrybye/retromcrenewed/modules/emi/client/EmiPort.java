package com.marrybye.retromcrenewed.modules.emi.client;

import java.io.InputStream;
import java.util.Collection;
import java.util.Map;
import java.util.function.Predicate;
import java.util.stream.Stream;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.api.emi.shim.client.gui.widget.ButtonWidget;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.widget.TextFieldWidget;
import com.marrybye.retromcrenewed.api.emi.shim.render.RenderSystem;
import com.marrybye.retromcrenewed.api.emi.shim.text.MutableText;
import com.marrybye.retromcrenewed.api.emi.shim.text.OrderedText;
import com.marrybye.retromcrenewed.api.emi.shim.text.Style;
import com.marrybye.retromcrenewed.api.emi.shim.text.Text;
import com.marrybye.retromcrenewed.api.emi.shim.util.Formatting;
import com.marrybye.retromcrenewed.api.emi.stack.Comparison;
import com.marrybye.retromcrenewed.modules.emi.client.screen.EmiResourceManager;

import cpw.mods.fml.common.registry.FMLControlledNamespacedRegistry;
import cpw.mods.fml.common.registry.GameData;

/**
 * Multiversion quarantine, to avoid excessive git pain
 */
public final class EmiPort {

    public static MutableText literal(String s) {
        return Text.literal(s);
    }

    public static MutableText literal(String s, Formatting formatting) {
        return Text.literal(s)
            .formatted(formatting);
    }

    public static MutableText literal(String s, Formatting... formatting) {
        return Text.literal(s)
            .formatted(formatting);
    }

    public static MutableText literal(String s, Style style) {
        return Text.literal(s)
            .setStyle(style);
    }

    public static MutableText translatable(String s) {
        return Text.translatable(s);
    }

    public static MutableText translatable(String s, Formatting formatting) {
        return Text.translatable(s)
            .formatted(formatting);
    }

    public static MutableText translatable(String s, Object... objects) {
        return Text.translatable(s, objects);
    }

    public static MutableText append(MutableText text, Text appended) {
        return text.append(appended);
    }

    public static OrderedText ordered(Text text) {
        return text.asOrderedText();
    }

    public static Collection<ResourceLocation> findResources(IResourceManager manager, String prefix,
        Predicate<String> pred) {
        return EmiResourceManager.instance.findResources(manager, prefix, i -> pred.test(i.toString()));
    }

    public static InputStream getInputStream(IResource resource) {
        try {
            return resource.getInputStream();
        } catch (Exception e) {
            return null;
        }
    }

    public static void draw(Tessellator bufferBuilder) {
        Tessellator.instance.draw();
    }

    public static int getGuiScale(Minecraft client) {
        return new ScaledResolution(client, client.displayWidth, client.displayHeight).getScaleFactor();
    }

    public static void setPositionTexShader() {
        GL11.glEnable(GL11.GL_TEXTURE_2D);
    }

    public static void setPositionColorTexShader() {
        GL11.glEnable(GL11.GL_TEXTURE_2D);
    }

    public static FMLControlledNamespacedRegistry<Item> getItemRegistry() {
        return GameData.getItemRegistry();
    }

    public static FMLControlledNamespacedRegistry<Block> getBlockRegistry() {
        return GameData.getBlockRegistry();
    }

    public static Map<String, Fluid> getFluidRegistry() {
        return FluidRegistry.getRegisteredFluids();
    }

    public static Map<String, Fluid> getPotionRegistry() {
        return FluidRegistry.getRegisteredFluids();
    }

    @SuppressWarnings("unchecked")
    public static Enchantment[] getEnchantmentRegistry() {
        return Enchantment.enchantmentsList;
    }

    public static ButtonWidget newButton(int x, int y, int w, int h, Text name, ButtonWidget.PressAction action) {
        return ButtonWidget.builder(name, action)
            .position(x, y)
            .size(w, h)
            .build();
    }

    public static ItemStack getOutput(IRecipe recipe) {
        return recipe.getRecipeOutput();
    }

    public static void focus(TextFieldWidget widget, boolean focused) {
        widget.setFocused(focused);
    }

    public static Stream<Item> getDisabledItems() {
        return getItemRegistry().getKeys()
            .stream()
            .map(EmiPort.getItemRegistry()::getObject);
    }

    public static Comparison compareStrict() {
        return Comparison.compareComponents();
    }

    public static NBTTagCompound emptyExtraData() {
        return null;
    }

    public static ResourceLocation id(String id) {
        if (id == null) {
            return new ResourceLocation("unknown", "unknown");
        }
        if (id.contains(":")) {
            String[] parts = id.split(":", 2);
            String mod = parts[0];// Avoid mods being forced to lowercase and not being able to get them
            String name = parts[1];
            return new ResourceLocation(mod, name);
        }
        return new ResourceLocation(id);
    }

    public static ResourceLocation id(String namespace, String path) {
        return new ResourceLocation(namespace, path);
    }

    public static void applyModelViewMatrix() {
        RenderSystem.applyModelViewMatrix();
    }

    public static void playClickSound() {
        Minecraft.getMinecraft()
            .getSoundHandler()
            .playSound(PositionedSoundRecord.func_147674_a(EmiPort.id("gui.button.press"), 1.0f));
    }
}
