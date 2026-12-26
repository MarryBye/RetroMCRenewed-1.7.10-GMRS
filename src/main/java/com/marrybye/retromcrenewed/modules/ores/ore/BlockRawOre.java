package com.marrybye.retromcrenewed.modules.ores.ore;

import java.util.List;
import java.util.Locale;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

import com.marrybye.retromcrenewed.modules.ores.Ores;
import com.marrybye.retromcrenewed.modules.ores.client.OreSprites;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Raw ore of sixteen ores as blocks, with the strength of the block of raw iron. The metadata is the ore. */
public class BlockRawOre extends Block {

    public static final int PER_BLOCK = 16;

    private final int firstOre;
    @SideOnly(Side.CLIENT)
    private IIcon[] icons;

    public BlockRawOre(int page) {
        super(Material.rock);
        this.firstOre = page * PER_BLOCK;
        setHardness(5.0F);
        setResistance(10.0F);
        setStepSound(soundTypePiston);
        setCreativeTab(CreativeTabs.tabBlock);
        setBlockName("retromcrenewed.raw_ore");
        for (int meta = 0; meta < PER_BLOCK; meta++) {
            Ore ore = oreAt(meta);
            if (ore != null) setHarvestLevel("pickaxe", ore.harvestLevel, meta);
        }
    }

    private Ore oreAt(int meta) {
        int number = firstOre + (meta & 15);
        return number < Ores.oreStorage.size() ? Ores.oreStorage.get(number) : null;
    }

    private boolean has(int meta) {
        Ore ore = oreAt(meta);
        return ore != null && ore.rawBlock() != null
            && ore.rawBlock()
                .getItem() == Item.getItemFromBlock(this);
    }

    String getName(int meta) {
        Ore ore = oreAt(meta);
        return "tile.retromcrenewed.raw_block." + (ore == null ? "mysterious" : ore.name.toLowerCase(Locale.ROOT));
    }

    @Override
    public int damageDropped(int meta) {
        return meta;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void registerBlockIcons(IIconRegister register) {
        blockIcon = register.registerIcon("stone");
        icons = new IIcon[PER_BLOCK];
        for (int meta = 0; meta < PER_BLOCK; meta++)
            if (has(meta)) icons[meta] = OreSprites.registerRawBlock(register, oreAt(meta));
    }

    @SideOnly(Side.CLIENT)
    @Override
    public IIcon getIcon(int side, int meta) {
        return icons == null || icons[meta & 15] == null ? blockIcon : icons[meta & 15];
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    @SideOnly(Side.CLIENT)
    @Override
    public void getSubBlocks(Item item, CreativeTabs tab, List list) {
        for (int meta = 0; meta < PER_BLOCK; meta++) if (has(meta)) list.add(new ItemStack(item, 1, meta));
    }
}
