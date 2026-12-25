package com.marrybye.retromcrenewed.modules.copper.block;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.marrybye.retromcrenewed.common.block.ModernSound;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks;
import com.marrybye.retromcrenewed.modules.building.block.BlockRod;
import com.marrybye.retromcrenewed.modules.copper.CopperFamily;
import com.marrybye.retromcrenewed.modules.copper.CopperModule;

/** LightningRodBlock of 26.4: 8 in the metadata while it gives the signal of a strike. */
public class BlockLightningRod extends BlockRod {

    public static final String KIND = "lightning_rod";
    private static final int POWERED = 8;
    private static final int SIGNAL_TICKS = 8;
    private static final int SPARK_CYCLE = 200;

    private final String model;

    public BlockLightningRod(int state) {
        super(Material.iron, CopperFamily.getTexture(KIND, state));
        this.model = CopperFamily.getTexture(KIND, state);
        this.setHardness(3);
        this.setResistance(10);
        this.setHarvestLevel("pickaxe", 1);
        this.setStepSound(new ModernSound("copper"));
        this.setTickRandomly(state < CopperFamily.OXIDIZED);
        ModernBlocks.setup(this, CopperFamily.getName(KIND, state), CreativeTabs.tabRedstone);
    }

    @Override
    public String getModel(IBlockAccess world, int x, int y, int z, int meta) {
        return (meta & POWERED) != 0 ? "lightning_rod_on" : this.model;
    }

    @Override
    public int onBlockPlaced(World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int meta) {
        return side;
    }

    /** The place is kept in the chunk like this, so that lightning finds it. */
    @Override
    public boolean hasTileEntity(int metadata) {
        return true;
    }

    @Override
    public TileEntity createTileEntity(World world, int metadata) {
        return new TileEntityLightningRod();
    }

    public void onStrike(World world, int x, int y, int z) {
        int meta = world.getBlockMetadata(x, y, z);
        world.setBlockMetadataWithNotify(x, y, z, meta | POWERED, 3);
        this.updateBehind(world, x, y, z, meta);
        world.scheduleBlockUpdate(x, y, z, this, SIGNAL_TICKS);
    }

    /** Lightning also cleans the rod, and the tick of the old block does not reach the new one. */
    @Override
    public void onBlockAdded(World world, int x, int y, int z) {
        super.onBlockAdded(world, x, y, z);
        if ((world.getBlockMetadata(x, y, z) & POWERED) != 0) world.scheduleBlockUpdate(x, y, z, this, SIGNAL_TICKS);
    }

    private void updateBehind(World world, int x, int y, int z, int meta) {
        ForgeDirection behind = getFacing(meta).getOpposite();
        world.notifyBlocksOfNeighborChange(x + behind.offsetX, y + behind.offsetY, z + behind.offsetZ, this);
    }

    /** Both the scheduled and the random ticks of 1.7.10 end up here. */
    @Override
    public void updateTick(World world, int x, int y, int z, Random random) {
        int meta = world.getBlockMetadata(x, y, z);
        if ((meta & POWERED) != 0) {
            world.setBlockMetadataWithNotify(x, y, z, meta & ~POWERED, 3);
            this.updateBehind(world, x, y, z, meta);
        } else CopperFamily.age(world, x, y, z);
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        super.breakBlock(world, x, y, z, block, meta);
        if ((meta & POWERED) != 0) this.updateBehind(world, x, y, z, meta);
    }

    @Override
    public boolean canProvidePower() {
        return true;
    }

    @Override
    public int isProvidingWeakPower(IBlockAccess world, int x, int y, int z, int side) {
        return (world.getBlockMetadata(x, y, z) & POWERED) != 0 ? 15 : 0;
    }

    @Override
    public int isProvidingStrongPower(IBlockAccess world, int x, int y, int z, int side) {
        int meta = world.getBlockMetadata(x, y, z);
        return (meta & POWERED) != 0 && getFacing(meta).ordinal() == side ? 15 : 0;
    }

    @Override
    public void randomDisplayTick(World world, int x, int y, int z, Random random) {
        if (world.isThundering() && random.nextInt(SPARK_CYCLE) <= world.getTotalWorldTime() % SPARK_CYCLE
            && world.getHeightValue(x, z) <= y + 1
            && world.canBlockSeeTheSky(x, y + 1, z)) showSparks(world, x, y, z, 1 + random.nextInt(2));
    }

    public static void showSparks(World world, int x, int y, int z, int count) {
        ForgeDirection facing = getFacing(world.getBlockMetadata(x, y, z));
        CopperModule.get()
            .showSparks(world, x, y, z, facing, count);
    }
}
