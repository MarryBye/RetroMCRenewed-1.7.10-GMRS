package com.marrybye.retromcrenewed.modules.banners;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.oredict.RecipeSorter;
import net.minecraftforge.oredict.ShapedOreRecipe;

import cpw.mods.fml.common.registry.GameRegistry;

/** Banner block and item. */
public final class Banners {

    private static Block block;
    private static Item item;

    private Banners() {}

    public static void init() {
        block = new BlockBanner();
        GameRegistry.registerBlock(block, ItemBanner.class, "banner");
        GameRegistry.registerTileEntity(TileEntityBanner.class, "vtb_banner");
        for (int color = 0; color < 16; ++color) {
            GameRegistry.addRecipe(
                new ShapedOreRecipe(
                    new ItemStack(block, 1, color),
                    "###",
                    "###",
                    " | ",
                    '#',
                    new ItemStack(Blocks.wool, 1, color),
                    '|',
                    "stickWood"));
        }
        RecipeSorter.register(
            "retromcrenewed:banner_duplicate",
            RecipeBannerDuplicate.class,
            RecipeSorter.Category.SHAPELESS,
            "after:minecraft:shapeless");
        GameRegistry.addRecipe(new RecipeBannerDuplicate());
        item = Item.getItemFromBlock(block);
    }

    public static Block getBlock() {
        return block;
    }

    public static Item getItem() {
        return item;
    }

    /**
     * Places a banner. The metadata is the rotation 0-15 of a standing one and the facing 2-5 on a wall.
     */
    public static void place(World world, int x, int y, int z, boolean standing, int meta, int baseColor,
        List<BannerData.Layer> layers) {
        world.setBlock(x, y, z, block, meta, 2);
        TileEntity tile = world.getTileEntity(x, y, z);
        if (tile == null) {
            return;
        }
        NBTTagCompound tag = new NBTTagCompound();
        tile.writeToNBT(tag);
        tag.setInteger("Base", baseColor);
        tag.setBoolean("IsStanding", standing);
        tag.setTag("Patterns", BannerData.writeLayers(layers));
        tile.readFromNBT(tag);
        tile.markDirty();
        world.markBlockForUpdate(x, y, z);
    }
}
