package com.marrybye.retromcrenewed.modules.nature.client;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.block.BlockOldLeaf;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.resources.IReloadableResourceManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.util.IIcon;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.StatCollector;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.client.MinecraftForgeClient;
import net.minecraftforge.common.MinecraftForge;

import com.marrybye.retromcrenewed.common.client.animation.BipedAnimations;
import com.marrybye.retromcrenewed.common.client.gui.UseHints;
import com.marrybye.retromcrenewed.common.client.model.PlacedModels;
import com.marrybye.retromcrenewed.common.client.particle.FlameParticle;
import com.marrybye.retromcrenewed.common.client.particle.ParticleSprite;
import com.marrybye.retromcrenewed.common.client.particle.ParticleSpriteBatch;
import com.marrybye.retromcrenewed.common.client.particle.ParticleSprites;
import com.marrybye.retromcrenewed.common.entity.Offhand;
import com.marrybye.retromcrenewed.common.ui.config.MbUiRegistry;
import com.marrybye.retromcrenewed.common.ui.config.OptionGroup;
import com.marrybye.retromcrenewed.common.ui.config.OptionScreen;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcons;
import com.marrybye.retromcrenewed.modules.nature.Harvest;
import com.marrybye.retromcrenewed.modules.nature.NatureBlocks;
import com.marrybye.retromcrenewed.modules.nature.NatureConfig;
import com.marrybye.retromcrenewed.modules.nature.NatureItems;
import com.marrybye.retromcrenewed.modules.nature.NatureModule;
import com.marrybye.retromcrenewed.modules.nature.block.BlockCandle;
import com.marrybye.retromcrenewed.modules.nature.block.BlockPoplarLeaves;
import com.marrybye.retromcrenewed.modules.nature.item.ItemSpyglass;
import com.marrybye.retromcrenewed.modules.nature.world.NatureBiomes;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

public class NatureClientModule extends NatureModule {

    private static final float CHERRY_CHANCE = 0.1F;
    private static final float LEAF_CHANCE = 0.01F;
    private static final float OWN_CHANCE = 0.02F;
    private static final int SPRUCE = 1;
    private static final float SMALL_FLAME = 0.5F;
    private static final int NO_TINT = 0xFFFFFF;

    /** Leaves of other modules with pictures of their own. */
    private static final Map<Block, IIcon[][]> OWN_LEAVES = new HashMap<>();

    private final DryFoliage dryFoliage = new DryFoliage();

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        MbUiRegistry.register(
            OptionGroup.WORLD,
            new OptionScreen(NatureConfig.FILE, UiIcons.ECO).onSave(NatureBiomes::updateForgeList));
        ((IReloadableResourceManager) Minecraft.getMinecraft()
            .getResourceManager()).registerReloadListener(this.dryFoliage);
        PlacedModels.add(
            "bamboo_sapling",
            "bamboo_small_leaves",
            "bamboo_large_leaves",
            "bamboo_fence_inventory",
            "bamboo_fence_post",
            "bamboo_fence_side_north",
            "bamboo_fence_side_east",
            "bamboo_fence_side_south",
            "bamboo_fence_side_west",
            "bamboo_fence_gate",
            "bamboo_fence_gate_open",
            "bamboo_fence_gate_wall",
            "bamboo_fence_gate_wall_open",
            "cherry_sapling",
            "poplar_sapling",
            "red_shrub",
            "shelf_mushroom_stage0",
            "shelf_mushroom_stage1",
            "wither_rose",
            "cornflower",
            "lily_of_the_valley",
            "bush",
            "firefly_bush",
            "short_dry_grass",
            "tall_dry_grass",
            "cactus_flower",
            "small_amethyst_bud",
            "medium_amethyst_bud",
            "large_amethyst_bud",
            "amethyst_cluster");
        PlacedModels.add("scaffolding_stable", "scaffolding_unstable");
        for (int color = 0; color < BlockCandle.COLORS; color++) {
            for (String model : new String[] { "_one_candle", "_two_candles", "_three_candles", "_four_candles",
                "_cake" }) {
                String name = BlockCandle.getCandleName(color) + model;
                PlacedModels.add(name, name + "_lit");
            }
        }
        UseHints.add(NatureClientModule::findHarvest);
        MinecraftForge.EVENT_BUS.register(new Scope());
        BipedAnimations.register(BipedAnimations.Order.HOLD_ITEM, new SpyglassAnimation());
        Offhand.addTaken(ItemSpyglass::isWornInHand);
        for (int i = 1; i <= 4; i++) PlacedModels.add(
            "bamboo" + i + "_age0",
            "bamboo" + i + "_age1",
            "pink_petals_" + i,
            "wildflowers_" + i,
            "leaf_litter_" + i);
    }

    public static void addLeaf(Block leaves, IIcon[][] pictures) {
        OWN_LEAVES.put(leaves, pictures);
    }

    private static String findHarvest(Minecraft mc, MovingObjectPosition target) {
        if (target == null || target.entityHit != null) return null;
        // With something in the hand a sneaking player uses that.
        if (mc.thePlayer.isSneaking() && mc.thePlayer.getHeldItem() != null) return null;
        return Harvest.canHarvest(mc.theWorld, target.blockX, target.blockY, target.blockZ, mc.thePlayer)
            ? StatCollector.translateToLocal("retromcrenewed.use.harvest")
            : null;
    }

    @Override
    public void init(FMLInitializationEvent event) {
        super.init(event);
        MinecraftForgeClient.registerItemRenderer(NatureItems.spyglass, new SpyglassRenderer());
    }

    @Override
    public boolean holds(Block block) {
        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        return player != null && player.capabilities.isCreativeMode && this.isHolding(block);
    }

    @Override
    public boolean isDescending(Entity entity) {
        EntityPlayerSP player = Minecraft.getMinecraft().thePlayer;
        return entity == player && player.movementInput != null ? player.movementInput.sneak
            : super.isDescending(entity);
    }

    @Override
    public boolean isHolding(Block block) {
        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        return player != null && player.getHeldItem() != null
            && player.getHeldItem()
                .getItem() == Item.getItemFromBlock(block);
    }

    @Override
    public int getDryFoliageColor(IBlockAccess world, int x, int z) {
        return this.dryFoliage.get(world, x, z);
    }

    private static void show(ParticleSprite particle) {
        ParticleSpriteBatch.add(particle);
    }

    @Override
    public void showMarker(World world, int x, int y, int z, Block block) {
        if (this.holds(block)) show(
            new NatureParticles.Marker(
                world,
                x + 0.5D,
                y + 0.5D,
                z + 0.5D,
                block.getIcon(0, world.getBlockMetadata(x, y, z))));
    }

    @Override
    public void showSmallFlame(World world, double x, double y, double z) {
        if (!ParticleSpriteBatch.isHidden(world))
            show(new FlameParticle(world, x, y, z, ParticleSprites.FLAME, SMALL_FLAME));
    }

    @Override
    public void showFirefly(World world, double x, double y, double z) {
        if (!ParticleSpriteBatch.isHidden(world)) show(new NatureParticles.Firefly(world, x, y, z));
    }

    /** FallingParticlesLeavesBlock. Leaves without a tint would give white ones. */
    @Override
    public void showLeaf(World world, int x, int y, int z, Block leaves) {
        if (!NatureConfig.fallingLeaves) return;
        boolean cherry = leaves == NatureBlocks.cherryLeaves;
        IIcon[][] own = OWN_LEAVES.get(leaves);
        if (world.rand.nextFloat() >= (cherry ? CHERRY_CHANCE : own != null ? OWN_CHANCE : LEAF_CHANCE)
            || leaves instanceof BlockOldLeaf && (world.getBlockMetadata(x, y, z) & 3) == SPRUCE
            || World.doesBlockHaveSolidTopSurface(world, x, y - 1, z)
            || world.getBlock(x, y - 1, z)
                .isLeaves(world, x, y - 1, z)
            || ParticleSpriteBatch.isHidden(world)) return;
        double leafX = x + world.rand.nextDouble();
        double leafZ = z + world.rand.nextDouble();
        int color = leaves.colorMultiplier(world, x, y, z);
        if (cherry) show(NatureParticles.Leaf.cherry(world, leafX, y - 0.05D, leafZ));
        else if (leaves == NatureBlocks.poplarLeaves) show(
            NatureParticles.Leaf
                .poplar(world, leafX, y - 0.05D, leafZ, BlockPoplarLeaves.getColor(world.getBlockMetadata(x, y, z))));
        else if (own != null) show(NatureParticles.Leaf.of(world, leafX, y - 0.05D, leafZ, own));
        else if (color != NO_TINT) show(NatureParticles.Leaf.tinted(world, leafX, y - 0.05D, leafZ, color));
    }
}
