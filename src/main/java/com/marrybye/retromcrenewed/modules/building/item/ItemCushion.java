package com.marrybye.retromcrenewed.modules.building.item;

import java.util.List;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks;
import com.marrybye.retromcrenewed.modules.building.entity.EntityCushion;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Cushions of all colours. The damage is that of the wool. */
public class ItemCushion extends Item {

    private static final int UP = 1;

    @SideOnly(Side.CLIENT)
    private IIcon[] icons;

    public ItemCushion() {
        this.setMaxStackSize(16);
        this.setHasSubtypes(true);
        this.setUnlocalizedName(RetroMCRenewed.MODID + ".cushion");
        this.setCreativeTab(CreativeTabs.tabDecorations);
    }

    private static String getName(int color) {
        return ModernBlocks.COLORS[color & 15] + "_cushion";
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        return "item." + RetroMCRenewed.MODID + "." + getName(stack.getItemDamage());
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public void getSubItems(Item item, CreativeTabs tab, List list) {
        for (int color = 0; color < ModernBlocks.COLORS.length; color++) list.add(new ItemStack(item, 1, color));
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
        float hitX, float hitY, float hitZ) {
        if (side != UP || !player.canPlayerEdit(x, y, z, side, stack)) return false;
        double height = y + hitY;
        if (!EntityCushion.canStay(world, x + 0.5D, height, z + 0.5D)) return false;
        EntityCushion cushion = new EntityCushion(
            world,
            x + 0.5D,
            height,
            z + 0.5D,
            player.rotationYaw,
            stack.getItemDamage());
        AxisAlignedBB box = cushion.boundingBox;
        if (!world.getEntitiesWithinAABB(EntityCushion.class, box)
            .isEmpty()) return false;
        if (world.isRemote) return true;
        world.spawnEntityInWorld(cushion);
        world.playSoundAtEntity(cushion, RetroMCRenewed.MODID + ":entity.cushion.place", 0.75F, 0.8F);
        if (!player.capabilities.isCreativeMode) stack.stackSize--;
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        this.icons = new IIcon[ModernBlocks.COLORS.length];
        for (int color = 0; color < this.icons.length; color++)
            this.icons[color] = register.registerIcon(RetroMCRenewed.MODID + ":" + getName(color));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int damage) {
        return this.icons[damage & 15];
    }
}
