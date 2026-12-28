package com.marrybye.retromcrenewed.modules.emi.client.platform;

import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.launchwrapper.Launch;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.tileentity.TileEntityBrewingStand;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.oredict.OreDictionary;

import org.apache.commons.lang3.text.WordUtils;

import com.google.common.collect.Lists;
import com.marrybye.retromcrenewed.api.emi.EmiEntrypoint;
import com.marrybye.retromcrenewed.api.emi.EmiPlugin;
import com.marrybye.retromcrenewed.api.emi.EmiRegistry;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.tooltip.TooltipComponent;
import com.marrybye.retromcrenewed.api.emi.shim.client.util.ITooltipFlag;
import com.marrybye.retromcrenewed.api.emi.shim.client.util.math.MatrixStack;
import com.marrybye.retromcrenewed.api.emi.shim.item.ItemStacks;
import com.marrybye.retromcrenewed.api.emi.shim.registry.tag.ItemKey;
import com.marrybye.retromcrenewed.api.emi.shim.render.RenderSystem;
import com.marrybye.retromcrenewed.api.emi.shim.text.Text;
import com.marrybye.retromcrenewed.api.emi.shim.util.Formatting;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.api.emi.stack.FluidEmiStack;
import com.marrybye.retromcrenewed.modules.emi.client.EmiPort;
import com.marrybye.retromcrenewed.modules.emi.client.EmiRenderHelper;
import com.marrybye.retromcrenewed.modules.emi.client.EmiUtil;
import com.marrybye.retromcrenewed.modules.emi.client.RetroEMI;
import com.marrybye.retromcrenewed.modules.emi.client.recipe.EmiBrewingRecipe;
import com.marrybye.retromcrenewed.modules.emi.client.registry.EmiPluginContainer;
import com.marrybye.retromcrenewed.modules.emi.client.runtime.EmiLog;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.ModContainer;
import cpw.mods.fml.common.discovery.ASMDataTable;

/** What EMI asks the loader and the game for. */
public final class EmiAgnos {

    public static ASMDataTable asmDataTable;
    private static final List<EmiPluginContainer> BUILT_IN = new ArrayList<>();

    /** A plugin of this mod. Those of other mods have the annotation {@link EmiEntrypoint}. */
    public static void addPlugin(EmiPlugin plugin, String id) {
        BUILT_IN.add(new EmiPluginContainer(plugin, id));
    }

    @SuppressWarnings("deprecation")
    public static String getModName(String namespace) {
        if (namespace.equals("c")) {
            return "Common";
        }
        Optional<? extends ModContainer> container = Optional.ofNullable(
            Loader.instance()
                .getIndexedModList()
                .get(namespace));
        if (container.isPresent()) {
            return container.get()
                .getName();
        }
        container = Optional.ofNullable(
            Loader.instance()
                .getIndexedModList()
                .get(namespace.replace('_', '-')));
        if (container.isPresent()) {
            return container.get()
                .getName();
        }
        return WordUtils.capitalizeFully(namespace.replace('_', ' '));
    }

    public static Path getConfigDirectory() {
        return Loader.instance()
            .getConfigDir()
            .toPath()
            .resolve("retromcrenewed");
    }

    public static boolean isDevelopmentEnvironment() {
        return (Boolean) Launch.blackboard.get("fml.deobfuscatedEnvironment");
    }

    public static boolean isModLoaded(String id) {
        return Loader.isModLoaded(id);
    }

    public static List<String> getAllModNames() {
        return Loader.instance()
            .getActiveModList()
            .stream()
            .map(m -> m.getName())
            .filter(Objects::nonNull)
            .collect(Collectors.toList());
    }

    public static List<String> getModsWithPlugins() {
        List<String> mods = Lists.newArrayList();
        if (asmDataTable != null) {
            for (ASMDataTable.ASMData asm : asmDataTable.getAll(EmiEntrypoint.class.getName())) {
                try {
                    mods.add(
                        asm.getCandidate()
                            .getContainedMods()
                            .get(0)
                            .getModId());
                } catch (Throwable t) {
                    EmiLog.error("Exception constructing entrypoint:", t);
                }
            }
        }
        return mods;
    }

    public static List<EmiPluginContainer> getPlugins() {
        List<EmiPluginContainer> containers = Lists.newArrayList(BUILT_IN);
        if (asmDataTable != null) {
            for (ASMDataTable.ASMData asm : asmDataTable.getAll(EmiEntrypoint.class.getName())) {
                try {
                    Class<?> clazz = Class.forName(asm.getClassName());
                    if (EmiPlugin.class.isAssignableFrom(clazz)) {
                        Class<? extends EmiPlugin> pluginClass = clazz.asSubclass(EmiPlugin.class);
                        EmiPlugin plugin = pluginClass.getConstructor()
                            .newInstance();
                        String id = asm.getCandidate()
                            .getContainedMods()
                            .get(0)
                            .getModId();
                        containers.add(new EmiPluginContainer(plugin, id));
                    } else {
                        EmiLog.error("EmiEntrypoint " + asm.getClassName() + " does not implement EmiPlugin");
                    }
                } catch (Throwable t) {
                    EmiLog.error("Exception constructing entrypoint:", t);
                }
            }
        }
        return containers;
    }

    public static void addBrewingRecipes(EmiRegistry registry) {
        TileEntityBrewingStand tebs = new TileEntityBrewingStand();
        List<Item> ingredients = RetroEMI.getAllItems()
            .stream()
            .filter(i -> i != null && i.isPotionIngredient(new ItemStack(i)))
            .collect(Collectors.toList());
        Set<Integer> seenPotions = new HashSet<>();
        Deque<Integer> queue = new ArrayDeque<>();
        queue.add(0);
        seenPotions.add(0);
        Map<Integer, Map<Item, Integer>> recipes = new HashMap<>();
        while (!queue.isEmpty()) {
            int potion = queue.remove();
            for (Item ing : ingredients) {
                try {
                    int result = tebs.func_145936_c(potion, new ItemStack(ing));
                    if (potion == result) continue;
                    List<PotionEffect> inputEffects = Items.potionitem.getEffects(potion);
                    List<PotionEffect> resultEffects = Items.potionitem.getEffects(result);
                    boolean validBrew = (potion <= 0 || inputEffects != resultEffects)
                        && (inputEffects == null || !inputEffects.equals(resultEffects) && resultEffects != null);
                    boolean becomesSplash = !ItemPotion.isSplash(potion) && ItemPotion.isSplash(result);
                    if (validBrew || becomesSplash) {
                        recipes.computeIfAbsent(potion, k -> new HashMap<>())
                            .put(ing, result);
                        if (seenPotions.add(result)) queue.add(result);
                    }
                } catch (Exception e) {
                    EmiLog.error("Error discovering brewing recipe for potion " + potion, e);
                }
            }
        }
        String tid = EmiUtil.subId(Items.potionitem);
        for (Map.Entry<Integer, Map<Item, Integer>> entry : recipes.entrySet()) {
            int inputMeta = entry.getKey();
            for (Map.Entry<Item, Integer> recipeEntry : entry.getValue()
                .entrySet()) {
                Item ing = recipeEntry.getKey();
                int resultMeta = recipeEntry.getValue();
                try {
                    ResourceLocation id = EmiPort.id(
                        "emi",
                        "/brewing/" + tid
                            + "/"
                            + EmiUtil.subId(ing)
                            + "/"
                            + tid
                            + "_"
                            + inputMeta
                            + "/"
                            + tid
                            + "_"
                            + resultMeta);
                    registry.addRecipe(
                        new EmiBrewingRecipe(
                            EmiStack.of(new ItemStack(Items.potionitem, 1, inputMeta)),
                            EmiStack.of(new ItemStack(ing)),
                            EmiStack.of(new ItemStack(Items.potionitem, 1, resultMeta)),
                            id));
                } catch (Exception e) {
                    EmiLog.error("Error registering brewing recipe", e);
                }
            }
        }
        Set<EmiStack> keptPotions = Collections.newSetFromMap(new IdentityHashMap<>());
        registry.removeEmiStacks(es -> {
            ItemStack is = es.getItemStack();
            if (is == null || is.getItem() != Items.potionitem || is.hasTagCompound()) return false;
            return !keptPotions.contains(es);
        });
        List<EmiStack> sorted = seenPotions.stream()
            .map(m -> EmiStack.of(new ItemStack(Items.potionitem, 1, m)))
            .collect(Collectors.toList());
        for (EmiStack potion : sorted) {
            keptPotions.add(potion);
            registry.addEmiStack(potion);
        }
    }

    @SuppressWarnings("unchecked")
    public static List<String> getAllModAuthors() {
        return Loader.instance()
            .getActiveModList()
            .stream()
            .flatMap(container -> container.getMetadata().authorList.stream())
            .filter(Objects::nonNull)
            .distinct()
            .collect(Collectors.toList());
    }

    public static List<TooltipComponent> getItemTooltip(ItemStack stack) {
        return RetroEMI.getItemToolTip(stack, ITooltipFlag.TooltipFlags.ADVANCED)
            .stream()
            .map(TooltipComponent::of)
            .collect(java.util.stream.Collectors.toList());
    }

    public static Text getFluidName(Fluid fluid, NBTTagCompound nbt) {
        return Text.literal(new FluidStack(fluid, 1000, nbt).getLocalizedName());
    }

    public static List<Text> getFluidTooltip(Fluid fluid, NBTTagCompound componentChanges) {
        List<Text> tooltip = Lists.newArrayList();
        tooltip.add(getFluidName(fluid, componentChanges));
        Minecraft client = Minecraft.getMinecraft();
        if (client.gameSettings.advancedItemTooltips) {
            tooltip.add(
                EmiPort.literal(fluid.getName())
                    .formatted(Formatting.DARK_GRAY));
        }
        return tooltip;
    }

    public static boolean isFloatyFluid(FluidEmiStack stack) {
        FluidStack fs = new FluidStack(stack.getKeyOfType(Fluid.class), 1000, stack.getNbt());
        return fs.getFluid()
            .getDensity() <= 0;
    }

    public static void renderFluid(FluidEmiStack stack, MatrixStack matrices, int x, int y, float delta) {
        renderFluid(stack, matrices, x, y, delta, 0, 0, 16, 16);
    }

    public static void renderFluid(FluidEmiStack stack, MatrixStack matrices, int x, int y, float delta, int xOff,
        int yOff, int width, int height) {
        FluidStack fs = new FluidStack(stack.getKeyOfType(Fluid.class), 1000, stack.getNbt());
        Fluid ext = fs.getFluid();
        ResourceLocation texture = EmiPort.id(
            ext.getStillIcon()
                .getIconName());
        if (texture == null) {
            return;
        }
        int color = ext.getColor(fs);
        RenderSystem.setShaderTexture(0, TextureMap.locationBlocksTexture);
        IIcon sprite = ext.getIcon();
        EmiRenderHelper.drawTintedSprite(matrices, sprite, color, x, y, xOff, yOff, width, height);
    }

    public static EmiStack createFluidStack(Object object) {
        if (object instanceof FluidStack f) {
            return EmiStack.of(f.getFluid(), f.tag, f.amount);
        }
        return EmiStack.EMPTY;
    }

    public static Map<ItemKey, Integer> getFuelMap() {
        Map<ItemKey, Integer> fuelMap = new HashMap<>();
        for (Item item : RetroEMI.getAllItems()) {
            for (ItemStack stack : ItemStacks.expand(new ItemStack(item, 1, OreDictionary.WILDCARD_VALUE))) {
                int time = TileEntityFurnace.getItemBurnTime(stack);
                if (time > 0) {
                    fuelMap.put(ItemKey.of(stack), time);
                }
            }
        }
        return fuelMap;
    }

    public static boolean isEnchantable(ItemStack stack, Enchantment enchantment) {
        ItemStack enchantedBook = new ItemStack(Items.enchanted_book);
        EnchantmentHelper
            .setEnchantments(Collections.singletonMap(enchantment.effectId, enchantment.getMaxLevel()), enchantedBook);
        return stack.getItem()
            .isBookEnchantable(stack, enchantedBook);
    }

}
