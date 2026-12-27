package com.marrybye.retromcrenewed.common.block;

import java.util.Arrays;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.item.IVariantNames;
import com.marrybye.retromcrenewed.common.item.ItemBlockVariants;
import com.marrybye.retromcrenewed.common.registry.MergedBlocks;
import com.marrybye.retromcrenewed.common.shape.IPlacedSound;
import com.marrybye.retromcrenewed.common.shape.ShapeKind;

import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Decorative stones and planks that do nothing but look different. Sixteen of a kind share a block id; each has its own
 * strength, sound and textures.
 */
public class BlockCubes extends Block implements IVariantNames, IPlacedSound {

    private static final int PER_BLOCK = 16;

    /** 1.7.10 asks the block, not the place, for its material, so every material has blocks of its own. */
    private static final class Family {

        final Material material;
        final String tool;
        final String id;
        final List<String> numbers;
        final BlockCubes[] blocks;

        /** @param names the place is the block and the metadata in saved worlds: new ones go to the end */
        Family(Material material, String tool, String id, String names) {
            this.material = material;
            this.tool = tool;
            this.id = id;
            this.numbers = Arrays.asList(names.split(" "));
            this.blocks = new BlockCubes[(this.numbers.size() + PER_BLOCK - 1) / PER_BLOCK];
        }
    }

    private static final Family[] FAMILIES = { new Family(
        Material.rock,
        "pickaxe",
        "cubes",
        "smooth_stone smooth_sandstone smooth_red_sandstone polished_blackstone polished_blackstone_bricks "
            + "cracked_polished_blackstone_bricks chiseled_polished_blackstone red_nether_bricks chiseled_nether_bricks "
            + "cracked_nether_bricks quartz_bricks smooth_quartz end_stone_bricks purpur_block polished_sulfur "
            + "sulfur_bricks chiseled_sulfur polished_cinnabar cinnabar_bricks chiseled_cinnabar packed_ice_bricks "
            + "chiseled_packed_ice scorched_stone_bricks chiseled_scorched_stone cobbled_deepslate polished_deepslate "
            + "deepslate_bricks cracked_deepslate_bricks deepslate_tiles cracked_deepslate_tiles chiseled_deepslate "
            + "polished_tuff tuff_bricks chiseled_tuff chiseled_tuff_bricks polished_calcite polished_calcite_bricks "
            + "raw_iron_block raw_copper_block raw_gold_block "
            + "resin_block resin_bricks chiseled_resin_bricks"),
        new Family(
            Material.wood,
            "axe",
            "planks",
            "mangrove_planks cherry_planks poplar_planks bamboo_planks bamboo_mosaic pale_oak_planks"),
        new Family(ShapeKind.FIREPROOF_WOOD.material, "axe", "fireproof_planks", "crimson_planks warped_planks") };

    public static boolean has(String name) {
        return Arrays.stream(FAMILIES)
            .anyMatch(family -> family.numbers.contains(name));
    }

    /** One of the variants. */
    private static final class Cube {

        final String name;
        final float hardness;
        final float resistance;
        final SoundType sound;
        final String texture;
        final String end;

        Cube(String name, float hardness, float resistance, SoundType sound, String texture, String end) {
            this.name = name;
            this.hardness = hardness;
            this.resistance = resistance;
            this.sound = sound;
            this.texture = texture;
            this.end = end;
        }
    }

    private final Cube[] cubes = new Cube[PER_BLOCK];
    @SideOnly(Side.CLIENT)
    private IIcon[] icons;
    @SideOnly(Side.CLIENT)
    private IIcon[] ends;

    private BlockCubes(Family family, int index) {
        super(family.material);
        this.setHarvestLevel(family.tool, 0);
        this.setHardness(1.5F);
        this.setBlockName(RetroMCRenewed.MODID + ".cubes");
        this.setCreativeTab(CreativeTabs.tabBlock);
        GameRegistry
            .registerBlock(this, ItemBlockVariants.class, index == 0 ? family.id : family.id + "_" + (index + 1));
    }

    /**
     * Adds a stone or planks under the name of 26.4, which has to be in the list of numbers.
     *
     * @param resistance the blast resistance of 26.4
     * @param end        texture of the top and the bottom
     */
    public static ItemStack add(String name, float hardness, float resistance, SoundType sound, String texture,
        String end) {
        Family family = Arrays.stream(FAMILIES)
            .filter(other -> other.numbers.contains(name))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("No number for the block " + name));
        int number = family.numbers.indexOf(name);
        int index = number / PER_BLOCK;
        BlockCubes block = family.blocks[index];
        if (block == null) block = family.blocks[index] = new BlockCubes(family, index);
        int meta = number % PER_BLOCK;
        block.cubes[meta] = new Cube(name, hardness, resistance, sound, texture, end);
        MergedBlocks.add(name, block, meta, 0);
        return new ItemStack(block, 1, meta);
    }

    /** With one texture on all sides. */
    public static ItemStack add(String name, float hardness, float resistance, SoundType sound, String texture) {
        return add(name, hardness, resistance, sound, texture, texture);
    }

    /** With the texture of its name. */
    public static ItemStack add(String name, float hardness, float resistance, SoundType sound) {
        return add(name, hardness, resistance, sound, RetroMCRenewed.MODID + ":" + name);
    }

    /** The sound of a full block that may be one of these. */
    public static SoundType getSound(Block block, int meta) {
        return block instanceof BlockCubes cubes && cubes.cubes[meta] != null ? cubes.cubes[meta].sound
            : block.stepSound;
    }

    /** What breaks at once, as resin does, needs no tool. */
    @Override
    public boolean canHarvestBlock(EntityPlayer player, int meta) {
        return this.getHardness(meta) == 0 || super.canHarvestBlock(player, meta);
    }

    /** The hardness of one of these. */
    public float getHardness(int meta) {
        return this.cubes[meta] == null ? this.blockHardness : this.cubes[meta].hardness;
    }

    /** The blast resistance of 26.4 of one of these. */
    public float getResistance(int meta) {
        return this.cubes[meta] == null ? super.getExplosionResistance(null) : this.cubes[meta].resistance;
    }

    @Override
    public String getVariantName(int meta) {
        Cube cube = this.cubes[meta & 15];
        return cube == null ? "cubes" : cube.name;
    }

    public boolean hasVariant(int meta) {
        return meta >= 0 && meta < PER_BLOCK && this.cubes[meta] != null;
    }

    @Override
    public SoundType getSound(IBlockAccess world, int x, int y, int z) {
        Cube cube = this.cubes[world.getBlockMetadata(x, y, z)];
        return cube == null ? this.stepSound : cube.sound;
    }

    @Override
    public float getBlockHardness(World world, int x, int y, int z) {
        Cube cube = this.cubes[world.getBlockMetadata(x, y, z)];
        return cube == null ? this.blockHardness : cube.hardness;
    }

    @Override
    public float getExplosionResistance(Entity entity, World world, int x, int y, int z, double explosionX,
        double explosionY, double explosionZ) {
        // Vanilla divides the resistance of 1.7.10 by five, which is that of 26.4 in effect.
        Cube cube = this.cubes[world.getBlockMetadata(x, y, z)];
        return cube == null ? super.getExplosionResistance(entity) : cube.resistance;
    }

    @Override
    public int damageDropped(int meta) {
        return meta;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void getSubBlocks(Item item, CreativeTabs tab, List<ItemStack> list) {
        for (int meta = 0; meta < PER_BLOCK; meta++)
            if (this.cubes[meta] != null) list.add(new ItemStack(item, 1, meta));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        this.blockIcon = register.registerIcon("stone");
        this.icons = new IIcon[PER_BLOCK];
        this.ends = new IIcon[PER_BLOCK];
        for (int meta = 0; meta < PER_BLOCK; meta++) {
            if (this.cubes[meta] == null) continue;
            this.icons[meta] = register.registerIcon(this.cubes[meta].texture);
            this.ends[meta] = register.registerIcon(this.cubes[meta].end);
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        IIcon icon = this.icons == null ? null : (side < 2 ? this.ends : this.icons)[meta & 15];
        return icon == null ? this.blockIcon : icon;
    }
}
