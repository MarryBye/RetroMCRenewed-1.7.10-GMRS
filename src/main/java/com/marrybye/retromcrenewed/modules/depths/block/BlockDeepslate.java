package com.marrybye.retromcrenewed.modules.depths.block;

import java.util.ArrayList;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.EntitySilverfish;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.block.ModernSound;
import com.marrybye.retromcrenewed.common.shape.IPlacedSound;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks;
import com.marrybye.retromcrenewed.modules.building.block.BlockPillar;

/** Deepslate, the infested one and the pillar of calcite, which has no id of its own. */
public class BlockDeepslate extends BlockPillar implements IPlacedSound {

    public static final int INFESTED = 1;
    private static final int CALCITE_PILLAR = 2;
    /** Hardness and blast resistance of 26.4; {@code InfestedBlock} halves the hardness of its host. */
    private static final float[] HARDNESS = { 3.0F, 1.5F, 0.75F };
    private static final float[] RESISTANCE = { 6.0F, 0.75F, 0.75F };
    private static final SoundType CALCITE = new ModernSound("calcite");

    public BlockDeepslate() {
        super(
            Material.rock,
            HARDNESS[0],
            RESISTANCE[0],
            "pickaxe",
            new ModernSound("deepslate"),
            new String[] { "deepslate", "deepslate", "deepslate_top" },
            new String[] { "infested_deepslate", "deepslate", "deepslate_top" },
            new String[] { "calcite_pillar", "calcite_pillar_side", "calcite_pillar_top" });
    }

    private static int variant(int meta) {
        return Math.min(meta & 3, CALCITE_PILLAR);
    }

    @Override
    public SoundType getSound(IBlockAccess world, int x, int y, int z) {
        return variant(world.getBlockMetadata(x, y, z)) == CALCITE_PILLAR ? CALCITE : this.stepSound;
    }

    @Override
    public float getBlockHardness(World world, int x, int y, int z) {
        return HARDNESS[variant(world.getBlockMetadata(x, y, z))];
    }

    @Override
    public float getExplosionResistance(Entity entity, World world, int x, int y, int z, double explosionX,
        double explosionY, double explosionZ) {
        return RESISTANCE[variant(world.getBlockMetadata(x, y, z))];
    }

    /** Ores and stones of all mods generate in it. */
    @Override
    public boolean isReplaceableOreGen(World world, int x, int y, int z, Block target) {
        return (target == Blocks.stone || target == this) && variant(world.getBlockMetadata(x, y, z)) == 0;
    }

    @Override
    public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int meta, int fortune) {
        ArrayList<ItemStack> drops = new ArrayList<>();
        int variant = variant(meta);
        if (variant == 0) drops.add(ModernBlocks.getStack("cobbled_deepslate", 1));
        if (variant == CALCITE_PILLAR) drops.add(new ItemStack(this, 1, variant));
        return drops;
    }

    @Override
    protected ItemStack createStackedBlock(int meta) {
        return new ItemStack(this, 1, variant(meta) == INFESTED ? 0 : variant(meta));
    }

    @Override
    public void onBlockHarvested(World world, int x, int y, int z, int meta, EntityPlayer player) {
        super.onBlockHarvested(world, x, y, z, meta, player);
        if (world.isRemote || variant(meta) != INFESTED
            || player.capabilities.isCreativeMode
            || EnchantmentHelper.getSilkTouchModifier(player)) return;
        spawnSilverfish(world, x, y, z);
    }

    @Override
    public void onBlockExploded(World world, int x, int y, int z, net.minecraft.world.Explosion explosion) {
        boolean infested = variant(world.getBlockMetadata(x, y, z)) == INFESTED;
        super.onBlockExploded(world, x, y, z, explosion);
        if (infested && !world.isRemote) spawnSilverfish(world, x, y, z);
    }

    private static void spawnSilverfish(World world, int x, int y, int z) {
        if (!world.getGameRules()
            .getGameRuleBooleanValue("doTileDrops")) return;
        EntitySilverfish silverfish = new EntitySilverfish(world);
        silverfish.setLocationAndAngles(x + 0.5D, y, z + 0.5D, 0.0F, 0.0F);
        world.spawnEntityInWorld(silverfish);
        silverfish.spawnExplosionParticle();
    }
}
