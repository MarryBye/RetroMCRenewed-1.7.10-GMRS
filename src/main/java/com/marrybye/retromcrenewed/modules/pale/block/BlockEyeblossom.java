package com.marrybye.retromcrenewed.modules.pale.block;

import java.util.List;
import java.util.Random;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.item.IVariantNames;
import com.marrybye.retromcrenewed.modules.animals.entity.EntityBee;
import com.marrybye.retromcrenewed.modules.nature.block.BlockNaturePlant;
import com.marrybye.retromcrenewed.modules.pale.PaleBlocks;
import com.marrybye.retromcrenewed.modules.pale.PaleModule;
import com.marrybye.retromcrenewed.modules.pale.network.PaleNetwork;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** The closed and the open eyeblossom, two blocks in 26.4. They open at night, one after the other. */
public class BlockEyeblossom extends BlockNaturePlant implements IVariantNames {

    public static final int CLOSED = 0;
    public static final int OPEN = 1;

    private static final int SOUND_CHANCE = 700;
    private static final int RANGE = 3;
    private static final int RANGE_Y = 2;
    private static final int POISON_TICKS = 25;

    public BlockEyeblossom() {
        super("eyeblossom", "closed_eyeblossom", soundTypeGrass, 6, 10, OFFSET);
        this.setTickRandomly(true);
    }

    @Override
    public String getVariantName(int meta) {
        return (meta & 1) == OPEN ? "open_eyeblossom" : "closed_eyeblossom";
    }

    @Override
    public String getModel(IBlockAccess world, int x, int y, int z, int meta) {
        return this.getVariantName(meta);
    }

    @Override
    public int damageDropped(int meta) {
        return meta & 1;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void getSubBlocks(Item item, CreativeTabs tab, List<ItemStack> list) {
        list.add(new ItemStack(item, 1, OPEN));
        list.add(new ItemStack(item, 1, CLOSED));
    }

    @Override
    public void randomDisplayTick(World world, int x, int y, int z, Random random) {
        if (world.getBlockMetadata(x, y, z) == OPEN && random.nextInt(SOUND_CHANCE) == 0
            && world.getBlock(x, y - 1, z) == PaleBlocks.moss)
            world.playSound(x + 0.5D, y + 0.5D, z + 0.5D, RetroMCRenewed.MODID + ":block.eyeblossom.idle", 1, 1, false);
    }

    /** Chance wakes one flower, which then wakes those around it. */
    @Override
    public void updateTick(World world, int x, int y, int z, Random random) {
        if (world.isRemote || !world.provider.isSurfaceWorld()) return;
        int old = world.getBlockMetadata(x, y, z);
        int state = PaleModule.isNight(world) ? OPEN : CLOSED;
        if (state == old) return;
        // 1.7.10 does not tell random ticks from scheduled ones: the first flower of a group has the long sound.
        boolean isFirst = true;
        for (int dx = -RANGE; dx <= RANGE; dx++)
            for (int dy = -RANGE_Y; dy <= RANGE_Y; dy++) for (int dz = -RANGE; dz <= RANGE; dz++) {
                if (dx == 0 && dy == 0 && dz == 0 || world.getBlock(x + dx, y + dy, z + dz) != this) continue;
                if (world.getBlockMetadata(x + dx, y + dy, z + dz) != old) {
                    isFirst = false;
                    continue;
                }
                int distance = (int) (MathHelper.sqrt_float(dx * dx + dy * dy + dz * dz) * 5);
                world.scheduleBlockUpdate(x + dx, y + dy, z + dz, this, distance + random.nextInt(distance + 1));
            }
        world.setBlockMetadataWithNotify(x, y, z, state, 3);
        world.playSoundEffect(
            x + 0.5D,
            y + 0.5D,
            z + 0.5D,
            RetroMCRenewed.MODID + ":block.eyeblossom." + (state == OPEN ? "open" : "close") + (isFirst ? "_long" : ""),
            1,
            1);
        double seconds = 0.5D + random.nextDouble();
        PaleNetwork.showTrail(
            world,
            x + 0.5D,
            y + 0.5D,
            z + 0.5D,
            x + 0.5D + (random.nextDouble() - 0.5D) * seconds,
            y + 0.5D + (random.nextDouble() + 1) * seconds,
            z + 0.5D + (random.nextDouble() - 0.5D) * seconds,
            state == OPEN ? PaleModule.ORANGE : PaleModule.GRAY,
            (int) (20 * seconds));
    }

    /** Bees like the open ones, which are poisonous. */
    @Override
    public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
        if (!world.isRemote && world.difficultySetting != EnumDifficulty.PEACEFUL
            && world.getBlockMetadata(x, y, z) == OPEN
            && entity instanceof EntityBee bee
            && !bee.isPotionActive(Potion.poison))
            bee.addPotionEffect(new PotionEffect(Potion.poison.id, POISON_TICKS));
    }
}
