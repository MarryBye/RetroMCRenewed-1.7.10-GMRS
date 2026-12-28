package com.marrybye.retromcrenewed.modules.village.item;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.BlockDispenser;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityMobSpawner;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.Facing;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.item.SpawnEggIcons;
import com.marrybye.retromcrenewed.modules.village.entity.VillageEntities;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Spawn eggs that work like the vanilla 1.7.10 egg. Mobs that 26.4 does not have also look like it. The vanilla item
 * can only hold global entity ids, which
 * mod
 * entities no longer have.
 */
public class ItemIllagerEgg extends Item {

    @SideOnly(Side.CLIENT)
    private IIcon overlay;
    @SideOnly(Side.CLIENT)
    private SpawnEggIcons icons;

    public ItemIllagerEgg() {
        this.setHasSubtypes(true);
        this.setMaxDamage(0);
        this.setUnlocalizedName("monsterPlacer");
        this.setCreativeTab(CreativeTabs.tabMisc);
    }

    /** The egg of a mob, for the pick block key. */
    public static ItemStack of(Entity mob) {
        List<VillageEntities.Egg> eggs = VillageEntities.getEggs();
        for (int i = 0; i < eggs.size(); i++) if (eggs.get(i)
            .getEntityId()
            .equals(EntityList.getEntityString(mob))) return new ItemStack(VillageItems.spawnEgg, 1, i);
        return null;
    }

    private static VillageEntities.Egg getEgg(ItemStack stack) {
        return getEgg(stack.getItemDamage());
    }

    private static VillageEntities.Egg getEgg(int index) {
        List<VillageEntities.Egg> eggs = VillageEntities.getEggs();
        return eggs.get(index >= 0 && index < eggs.size() ? index : 0);
    }

    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        return StatCollector.translateToLocal("item.retromcrenewed.spawn_egg." + getEgg(stack).getName() + ".name");
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
        float hitX, float hitY, float hitZ) {
        if (world.isRemote) {
            return true;
        }
        if (!player.canPlayerEdit(x, y, z, side, stack)) {
            return false;
        }
        Block block = world.getBlock(x, y, z);
        if (block == Blocks.mob_spawner) {
            TileEntity tile = world.getTileEntity(x, y, z);
            if (tile instanceof TileEntityMobSpawner) {
                ((TileEntityMobSpawner) tile).func_145881_a()
                    .setEntityName(getEgg(stack).getEntityId());
                tile.markDirty();
                world.markBlockForUpdate(x, y, z);
                this.consume(stack, player);
                return true;
            }
        }
        double offset = side == 1 && block.getRenderType() == 11 ? 0.5D : 0.0D;
        spawn(
            world,
            stack,
            x + Facing.offsetsXForSide[side] + 0.5D,
            y + Facing.offsetsYForSide[side] + offset,
            z + Facing.offsetsZForSide[side] + 0.5D);
        this.consume(stack, player);
        return true;
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (world.isRemote) {
            return stack;
        }
        MovingObjectPosition hit = this.getMovingObjectPositionFromPlayer(world, player, true);
        if (hit == null || hit.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) {
            return stack;
        }
        if (world.canMineBlock(player, hit.blockX, hit.blockY, hit.blockZ)
            && player.canPlayerEdit(hit.blockX, hit.blockY, hit.blockZ, hit.sideHit, stack)
            && world.getBlock(hit.blockX, hit.blockY, hit.blockZ)
                .getMaterial()
                .isLiquid()) {
            spawn(world, stack, hit.blockX + 0.5D, hit.blockY, hit.blockZ + 0.5D);
            this.consume(stack, player);
        }
        return stack;
    }

    private void consume(ItemStack stack, EntityPlayer player) {
        if (!player.capabilities.isCreativeMode) {
            --stack.stackSize;
        }
    }

    static EntityLiving spawn(World world, ItemStack stack, double x, double y, double z) {
        EntityLiving entity = getEgg(stack).create(world);
        entity.setLocationAndAngles(x, y, z, MathHelper.wrapAngleTo180_float(world.rand.nextFloat() * 360.0F), 0.0F);
        entity.rotationYawHead = entity.rotationYaw;
        entity.renderYawOffset = entity.rotationYaw;
        entity.onSpawnWithEgg(null);
        if (stack.hasDisplayName()) {
            entity.setCustomNameTag(stack.getDisplayName());
        }
        world.spawnEntityInWorld(entity);
        entity.playLivingSound();
        return entity;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getColorFromItemStack(ItemStack stack, int pass) {
        VillageEntities.Egg egg = getEgg(stack);
        if (this.icons.get(egg.getName()) != null) return 0xFFFFFF;
        return pass == 0 ? egg.baseColor : egg.spotColor;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean requiresMultipleRenderPasses() {
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamageForRenderPass(int damage, int pass) {
        IIcon own = this.icons.get(getEgg(damage).getName());
        if (own != null) return own;
        return pass > 0 ? this.overlay : this.itemIcon;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        this.itemIcon = register.registerIcon("spawn_egg");
        this.overlay = register.registerIcon("spawn_egg_overlay");
        this.icons = new SpawnEggIcons();
        for (VillageEntities.Egg egg : VillageEntities.getEggs()) this.icons.register(register, egg.getName());
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public void getSubItems(Item item, CreativeTabs tab, List list) {
        for (int i = 0; i < VillageEntities.getEggs()
            .size(); ++i) {
            list.add(new ItemStack(item, 1, i));
        }
    }

    static final class DispenserBehavior extends BehaviorDefaultDispenseItem {

        @Override
        protected ItemStack dispenseStack(IBlockSource source, ItemStack stack) {
            EnumFacing facing = BlockDispenser.func_149937_b(source.getBlockMetadata());
            spawn(
                source.getWorld(),
                stack,
                source.getX() + facing.getFrontOffsetX(),
                source.getYInt() + 0.2D,
                source.getZ() + facing.getFrontOffsetZ());
            stack.splitStack(1);
            return stack;
        }
    }
}
