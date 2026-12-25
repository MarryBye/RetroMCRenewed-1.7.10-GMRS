package com.marrybye.retromcrenewed.modules.nature.block;

import java.util.ArrayList;

import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.block.ModernSound;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks;
import com.marrybye.retromcrenewed.modules.caves.block.BlockIceCrystal;
import com.marrybye.retromcrenewed.modules.nature.NatureItems;
import com.marrybye.retromcrenewed.modules.waterlogging.IWaterloggable;

/** The buds of amethyst and the cluster. Only the cluster drops shards. */
public class BlockAmethystCrystal extends BlockIceCrystal implements IWaterloggable {

    private static final int SHARDS = 4;
    private static final int SHARDS_WITHOUT_PICKAXE = 2;

    private final boolean isCluster;

    public BlockAmethystCrystal(String name, int light, int height, int width) {
        super(name, light, height, width, Material.glass);
        this.isCluster = name.equals("amethyst_cluster");
        this.setStepSound(new ModernSound(name, CLUSTER_STEP));
        ModernBlocks.setup(this, name, CreativeTabs.tabDecorations);
    }

    private static final SoundType CLUSTER_STEP = new ModernSound("amethyst_cluster");

    @Override
    public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
        BlockAmethyst.chime(world, x, y, z, entity);
    }

    @Override
    public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int meta, int fortune) {
        ArrayList<ItemStack> drops = new ArrayList<>();
        if (!this.isCluster) return drops;
        EntityPlayer player = this.harvesters.get();
        int count = SHARDS_WITHOUT_PICKAXE;
        ItemStack tool = player == null ? null : player.getCurrentEquippedItem();
        if (tool != null && tool.getItem()
            .getToolClasses(tool)
            .contains("pickaxe")) {
            // ApplyBonusCount, ore_drops.
            count = SHARDS * Math.max(1, world.rand.nextInt(fortune + 2));
        }
        drops.add(new ItemStack(NatureItems.amethystShard, count));
        return drops;
    }

    @Override
    public boolean canSilkHarvest(World world, EntityPlayer player, int x, int y, int z, int meta) {
        return true;
    }

    @Override
    protected ItemStack createStackedBlock(int meta) {
        return new ItemStack(this);
    }

    @Override
    public int damageDropped(int meta) {
        return 0;
    }

    @Override
    public int getMobilityFlag() {
        return 1;
    }
}
