package com.marrybye.retromcrenewed.modules.banners;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

import com.marrybye.retromcrenewed.common.util.DyeColors;

/**
 * Reads and writes the patterns of banners and of the items that show one, such as shields. The base colour of a banner
 * is its item damage, that of other items is {@code BlockEntityTag.Base}. Layers are in {@code BlockEntityTag.Patterns}
 * with the short names of Minecraft 1.8.
 */
public final class BannerData {

    public static final int MAX_LAYERS = 6;
    private static final String TAG = "BlockEntityTag";
    private static final int WHITE = 0;
    private static final int GRAY = 7;
    private static final int LIGHT_GRAY = 8;
    private static final int CYAN = 9;
    private static final int BLACK = 15;

    /** One coloured pattern on a banner. */
    public static final class Layer {

        public final BannerPattern pattern;
        public final int color;

        public Layer(BannerPattern pattern, int color) {
            this.pattern = pattern;
            this.color = color & 15;
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof Layer && ((Layer) other).pattern == this.pattern
                && ((Layer) other).color == this.color;
        }

        @Override
        public int hashCode() {
            return this.pattern.hashCode() * 31 + this.color;
        }
    }

    private static final List<Layer> OMINOUS_LAYERS = createOminousLayers();

    private BannerData() {}

    private static List<Layer> createOminousLayers() {
        List<Layer> layers = new ArrayList<Layer>();
        layers.add(new Layer(BannerPattern.RHOMBUS, CYAN));
        layers.add(new Layer(BannerPattern.STRIPE_BOTTOM, LIGHT_GRAY));
        layers.add(new Layer(BannerPattern.STRIPE_CENTER, GRAY));
        layers.add(new Layer(BannerPattern.BORDER, LIGHT_GRAY));
        layers.add(new Layer(BannerPattern.STRIPE_MIDDLE, BLACK));
        layers.add(new Layer(BannerPattern.HALF_HORIZONTAL, LIGHT_GRAY));
        layers.add(new Layer(BannerPattern.CIRCLE, LIGHT_GRAY));
        layers.add(new Layer(BannerPattern.BORDER, BLACK));
        return Collections.unmodifiableList(layers);
    }

    public static boolean isBanner(ItemStack stack) {
        return stack != null && stack.getItem() == Banners.getItem();
    }

    public static int getBaseColor(ItemStack stack) {
        return stack.getItemDamage() & 15;
    }

    public static List<Layer> getLayers(ItemStack stack) {
        if (!stack.hasTagCompound()) {
            return Collections.emptyList();
        }
        return readLayers(
            stack.getTagCompound()
                .getCompoundTag(TAG)
                .getTagList("Patterns", 10));
    }

    public static List<Layer> readLayers(NBTTagList list) {
        List<Layer> layers = new ArrayList<Layer>();
        for (int i = 0; i < list.tagCount(); ++i) {
            NBTTagCompound tag = list.getCompoundTagAt(i);
            BannerPattern pattern = BannerPattern.byId(tag.getString("Pattern"));
            if (pattern != null) {
                layers.add(new Layer(pattern, tag.getInteger("Color")));
            }
        }
        return layers;
    }

    /** Layers of a banner tile entity from a 26.4 structure file. */
    public static List<Layer> readModernLayers(NBTTagCompound tile) {
        List<Layer> layers = new ArrayList<Layer>();
        if (tile == null) {
            return layers;
        }
        NBTTagList list = tile.getTagList("patterns", 10);
        for (int i = 0; i < list.tagCount(); ++i) {
            NBTTagCompound tag = list.getCompoundTagAt(i);
            String name = tag.getString("pattern");
            String color = tag.getString("color");
            for (BannerPattern pattern : BannerPattern.values()) {
                if (name.equals("minecraft:" + pattern.getAssetName())) {
                    layers.add(new Layer(pattern, DyeColors.byName(color)));
                }
            }
        }
        return layers;
    }

    public static NBTTagList writeLayers(List<Layer> layers) {
        NBTTagList list = new NBTTagList();
        for (Layer layer : layers) {
            NBTTagCompound tag = new NBTTagCompound();
            tag.setString("Pattern", layer.pattern.id);
            tag.setInteger("Color", layer.color);
            list.appendTag(tag);
        }
        return list;
    }

    public static ItemStack create(int count, int baseColor, List<Layer> layers) {
        ItemStack stack = new ItemStack(Banners.getItem(), count, baseColor);
        setLayers(stack, layers);
        return stack;
    }

    /** Replaces the layers and keeps other data such as a custom name. */
    public static void setLayers(ItemStack stack, List<Layer> layers) {
        if (layers.isEmpty()) {
            if (stack.hasTagCompound()) {
                stack.getTagCompound()
                    .removeTag(TAG);
                if (stack.getTagCompound()
                    .hasNoTags()) {
                    stack.setTagCompound(null);
                }
            }
            return;
        }
        if (!stack.hasTagCompound()) {
            stack.setTagCompound(new NBTTagCompound());
        }
        NBTTagCompound blockTag = new NBTTagCompound();
        blockTag.setInteger("Base", getBaseColor(stack));
        blockTag.setTag("Patterns", writeLayers(layers));
        stack.getTagCompound()
            .setTag(TAG, blockTag);
    }

    /** Whether an item that is not a banner shows the pattern of one. */
    public static boolean isDecorated(ItemStack stack) {
        return stack.hasTagCompound() && stack.getTagCompound()
            .hasKey(TAG, 10);
    }

    public static int getDecorationColor(ItemStack stack) {
        return stack.getTagCompound()
            .getCompoundTag(TAG)
            .getInteger("Base") & 15;
    }

    /** Puts the pattern of a banner on another item. */
    public static void decorate(ItemStack stack, ItemStack banner) {
        NBTTagCompound pattern = new NBTTagCompound();
        pattern.setInteger("Base", getBaseColor(banner));
        List<Layer> layers = getLayers(banner);
        if (!layers.isEmpty()) pattern.setTag("Patterns", writeLayers(layers));
        stack.setTagInfo(TAG, pattern);
    }

    public static ItemStack createOminousBanner() {
        return create(1, WHITE, OMINOUS_LAYERS);
    }

    public static boolean isOminousBanner(ItemStack stack) {
        return isBanner(stack) && getBaseColor(stack) == WHITE && getLayers(stack).equals(OMINOUS_LAYERS);
    }

    /** Layers of the ominous banner, for banners that are placed by structures. */
    public static List<Layer> getOminousLayers() {
        return OMINOUS_LAYERS;
    }

}
