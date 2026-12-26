package com.marrybye.retromcrenewed.modules.camps.item;

import java.util.List;
import java.util.Random;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.modules.camps.world.CampBiome;
import com.marrybye.retromcrenewed.modules.commands.Structures;
import com.marrybye.retromcrenewed.modules.ocean.item.ItemTreasureMap;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * The maps of 26.4 that lead to structures, items of their own there. Here they share one id, and the target is in the
 * NBT. It is looked for when a player gets the map, since a search while a chest is generated would load other chunks.
 */
public class ItemExplorerMap extends ItemTreasureMap {

    private static final String TAG_TARGET = "Target";
    private static final String TAG_BIOME = "Biome";
    private static final int END = 1;
    private static final int NETHER = -1;
    private static final int NETHER_SCALE = 8;
    /** ExplorationMapFunction leaves out structures that exist already; these are the ones around the player. */
    private static final int MIN_DISTANCE = 8;
    /** End cities begin 1000 blocks away from the middle. */
    private static final int END_DISTANCE = 1500;
    /** Zoom of ExplorationMapFunction. */
    private static final int SCALE = 2;

    @SideOnly(Side.CLIENT)
    private IIcon[] icons;

    public ItemExplorerMap() {
        this.setUnlocalizedName(RetroMCRenewed.MODID + ".explorer_map");
    }

    public ItemStack create(ExplorerTarget target) {
        ItemStack stack = new ItemStack(this);
        stack.setTagCompound(new NBTTagCompound());
        stack.getTagCompound()
            .setString(TAG_TARGET, target.name);
        return stack;
    }

    /** @param biome of the camp in 26.4 */
    public ItemStack createForCamp(String biome) {
        ItemStack stack = this.create(ExplorerTarget.CAMP);
        stack.getTagCompound()
            .setString(TAG_BIOME, biome);
        return stack;
    }

    private static String getText(ItemStack stack, String key) {
        return stack.hasTagCompound() ? stack.getTagCompound()
            .getString(key) : "";
    }

    private static ExplorerTarget getTarget(ItemStack stack) {
        return ExplorerTarget.byName(getText(stack, TAG_TARGET));
    }

    @Override
    protected int getMark(ItemStack stack) {
        return getTarget(stack).getMark();
    }

    @Override
    protected void draw(ItemStack stack, World world, Entity holder) {
        ExplorerTarget target = getTarget(stack);
        World targetWorld = target.dimension == world.provider.dimensionId ? world
            : MinecraftServer.getServer()
                .worldServerForDimension(target.dimension);
        int[] from = getStart(target.dimension, world, holder);
        ChunkCoordIntPair chunk = targetWorld == null ? null
            : Structures.find(
                targetWorld,
                target.getStructures(getText(stack, TAG_BIOME)),
                from[0] >> 4,
                from[1] >> 4,
                targetWorld == world ? MIN_DISTANCE : 0);
        if (chunk == null && target.dimension == 0 && targetWorld != null) {
            // 26.4 gives an empty map. The nearest camp of another kind has a map as well, so the journey goes on.
            chunk = Structures.find(
                targetWorld,
                ExplorerTarget.CAMP.getStructures(""),
                from[0] >> 4,
                from[1] >> 4,
                targetWorld == world ? MIN_DISTANCE : 0);
            if (chunk != null) {
                NBTTagCompound tag = stack.getTagCompound();
                tag.setString(TAG_TARGET, ExplorerTarget.CAMP.name);
                tag.setString(TAG_BIOME, CampBiome.getIdAt(targetWorld, chunk.chunkXPos, chunk.chunkZPos));
            }
        }
        if (chunk == null) drawEmpty(stack, world, holder);
        else draw(stack, targetWorld, chunk.chunkXPos * 16 + 8, chunk.chunkZPos * 16 + 8, SCALE);
    }

    /** The place in the other dimension from which the search begins. */
    private static int[] getStart(int dimension, World world, Entity holder) {
        int own = world.provider.dimensionId;
        double x = holder.posX;
        double z = holder.posZ;
        if (dimension == END && own != END) {
            // Not always the same city.
            double angle = new Random().nextDouble() * Math.PI * 2;
            x = Math.cos(angle) * END_DISTANCE;
            z = Math.sin(angle) * END_DISTANCE;
        } else if (dimension == NETHER && own != NETHER) {
            x /= NETHER_SCALE;
            z /= NETHER_SCALE;
        } else if (dimension != NETHER && own == NETHER) {
            x *= NETHER_SCALE;
            z *= NETHER_SCALE;
        }
        return new int[] { MathHelper.floor_double(x), MathHelper.floor_double(z) };
    }

    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        String biome = getText(stack, TAG_BIOME);
        String name = biome.isEmpty() ? getTarget(stack).name : biome + "_camp_map";
        return StatCollector.translateToLocal("item." + RetroMCRenewed.MODID + "." + name + ".name");
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public void getSubItems(Item item, CreativeTabs tab, List list) {
        for (ExplorerTarget target : ExplorerTarget.values()) {
            list.add(this.create(target));
            if (target == ExplorerTarget.CAMP)
                for (String biome : CampBiome.ON_MAPS) list.add(this.createForCamp(biome));
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        ExplorerTarget[] targets = ExplorerTarget.values();
        this.icons = new IIcon[targets.length];
        for (ExplorerTarget target : targets)
            this.icons[target.ordinal()] = register.registerIcon(RetroMCRenewed.MODID + ":" + target.name);
        this.itemIcon = this.icons[0];
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconIndex(ItemStack stack) {
        return this.icons[getTarget(stack).ordinal()];
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(ItemStack stack, int pass) {
        return this.getIconIndex(stack);
    }
}
