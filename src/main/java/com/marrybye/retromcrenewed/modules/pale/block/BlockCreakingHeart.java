package com.marrybye.retromcrenewed.modules.pale.block;

import java.util.ArrayList;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockRotatedPillar;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.IIcon;
import net.minecraft.world.Explosion;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.block.ModernSound;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks;
import com.marrybye.retromcrenewed.modules.pale.PaleBlocks;
import com.marrybye.retromcrenewed.modules.pale.PaleModule;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** CreakingHeartBlock of 26.4. The lower two bits of the metadata are the state, the others the axis as in logs. */
public class BlockCreakingHeart extends BlockRotatedPillar implements ITileEntityProvider {

    public static final int UPROOTED = 0;
    public static final int DORMANT = 1;
    public static final int AWAKE = 2;
    static final int STATE = 3;
    private static final int AXIS = 12;
    private static final int AXIS_X = 4;
    private static final int AXIS_Z = 8;

    private static final int SOUND_CHANCE = 16;
    private static final int MIN_EXPERIENCE = 20;
    private static final int MAX_CLUMPS = 9;
    private static final String[] SUFFIXES = { "", "_dormant", "_awake" };

    @SideOnly(Side.CLIENT)
    private IIcon[] sides;
    @SideOnly(Side.CLIENT)
    private IIcon[] ends;

    public BlockCreakingHeart() {
        super(Material.wood);
        this.setHardness(10);
        this.setResistance(10 * 5 / 3F);
        this.setHarvestLevel("axe", 0);
        this.setStepSound(new ModernSound("creaking_heart"));
        ModernBlocks.setup(this, "creaking_heart", CreativeTabs.tabDecorations);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEntityCreakingHeart();
    }

    static TileEntityCreakingHeart getTile(IBlockAccess world, int x, int y, int z) {
        return world.getTileEntity(x, y, z) instanceof TileEntityCreakingHeart heart ? heart : null;
    }

    /** Pale logs at both ends that lie in the same direction. */
    static boolean hasRequiredLogs(IBlockAccess world, int x, int y, int z, int meta) {
        int axis = meta & AXIS;
        int dx = axis == AXIS_X ? 1 : 0;
        int dy = axis == 0 ? 1 : 0;
        int dz = axis == AXIS_Z ? 1 : 0;
        for (int end = -1; end <= 1; end += 2) {
            if (world.getBlock(x + end * dx, y + end * dy, z + end * dz) != PaleBlocks.log
                || (world.getBlockMetadata(x + end * dx, y + end * dy, z + end * dz) & AXIS) != axis) return false;
        }
        return true;
    }

    static int getActiveState(World world) {
        return PaleModule.isNight(world) ? AWAKE : DORMANT;
    }

    private static int getRooted(World world, int x, int y, int z, int meta) {
        return (meta & STATE) == UPROOTED && hasRequiredLogs(world, x, y, z, meta) ? meta | getActiveState(world)
            : meta;
    }

    @Override
    public void onBlockAdded(World world, int x, int y, int z) {
        super.onBlockAdded(world, x, y, z);
        world.scheduleBlockUpdate(x, y, z, this, 1);
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        world.scheduleBlockUpdate(x, y, z, this, 1);
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random random) {
        int meta = world.getBlockMetadata(x, y, z);
        int rooted = getRooted(world, x, y, z, meta);
        if (rooted != meta) world.setBlockMetadataWithNotify(x, y, z, rooted, 3);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void randomDisplayTick(World world, int x, int y, int z, Random random) {
        if ((world.getBlockMetadata(x, y, z) & STATE) == UPROOTED || !PaleModule.isNight(world)
            || random.nextInt(SOUND_CHANCE) != 0) return;
        for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS)
            if (world.getBlock(x + side.offsetX, y + side.offsetY, z + side.offsetZ) != PaleBlocks.log) return;
        world.playSound(x + 0.5D, y + 0.5D, z + 0.5D, RetroMCRenewed.MODID + ":block.creaking_heart.idle", 1, 1, false);
    }

    @Override
    public void onBlockHarvested(World world, int x, int y, int z, int meta, EntityPlayer player) {
        TileEntityCreakingHeart heart = getTile(world, x, y, z);
        if (world.isRemote || heart == null) return;
        heart.removeProtector(DamageSource.causePlayerDamage(player));
        if (!player.capabilities.isCreativeMode) this.dropExperience(world, x, y, z, heart);
    }

    @Override
    public void onBlockExploded(World world, int x, int y, int z, Explosion explosion) {
        TileEntityCreakingHeart heart = getTile(world, x, y, z);
        if (!world.isRemote && heart != null) {
            heart.removeProtector(DamageSource.setExplosionSource(explosion));
            if (explosion.getExplosivePlacedBy() instanceof EntityPlayer) this.dropExperience(world, x, y, z, heart);
        }
        super.onBlockExploded(world, x, y, z, explosion);
    }

    private void dropExperience(World world, int x, int y, int z, TileEntityCreakingHeart heart) {
        if (heart.isNatural()) this.dropXpOnBlockBreak(world, x, y, z, MIN_EXPERIENCE + world.rand.nextInt(5));
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        TileEntityCreakingHeart heart = getTile(world, x, y, z);
        if (!world.isRemote && heart != null) heart.removeProtector(null);
        super.breakBlock(world, x, y, z, block, meta);
        world.removeTileEntity(x, y, z);
    }

    @Override
    public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int meta, int fortune) {
        ArrayList<ItemStack> drops = new ArrayList<>();
        int count = 1 + world.rand.nextInt(3) + world.rand.nextInt(fortune + 1);
        drops.add(new ItemStack(PaleBlocks.resinClump, Math.min(count, MAX_CLUMPS)));
        return drops;
    }

    @Override
    protected boolean canSilkHarvest() {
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
    public Item getItem(World world, int x, int y, int z) {
        return Item.getItemFromBlock(this);
    }

    @Override
    public boolean hasComparatorInputOverride() {
        return true;
    }

    @Override
    public int getComparatorInputOverride(World world, int x, int y, int z, int side) {
        TileEntityCreakingHeart heart = getTile(world, x, y, z);
        return heart == null || (world.getBlockMetadata(x, y, z) & STATE) == UPROOTED ? 0 : heart.getSignal();
    }

    @Override
    @SideOnly(Side.CLIENT)
    protected IIcon getSideIcon(int meta) {
        return this.sides[Math.min(meta & STATE, AWAKE)];
    }

    @Override
    @SideOnly(Side.CLIENT)
    protected IIcon getTopIcon(int meta) {
        return this.ends[Math.min(meta & STATE, AWAKE)];
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        this.sides = new IIcon[SUFFIXES.length];
        this.ends = new IIcon[SUFFIXES.length];
        for (int state = 0; state < SUFFIXES.length; state++) {
            this.sides[state] = register.registerIcon(RetroMCRenewed.MODID + ":creaking_heart" + SUFFIXES[state]);
            this.ends[state] = register.registerIcon(RetroMCRenewed.MODID + ":creaking_heart_top" + SUFFIXES[state]);
        }
        this.blockIcon = this.sides[0];
    }
}
