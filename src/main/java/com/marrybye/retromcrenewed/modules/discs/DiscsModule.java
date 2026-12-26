package com.marrybye.retromcrenewed.modules.discs;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.monster.EntityGhast;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityLargeFireball;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraftforge.common.ChestGenHooks;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingDropsEvent;

import com.marrybye.retromcrenewed.common.item.ItemSimple;
import com.marrybye.retromcrenewed.core.Module;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** The music discs that came after 1.7.10. Those of structures that do not exist here are in others. */
public class DiscsModule extends Module {

    private static final Map<String, Item> DISCS = new HashMap<>();
    private static Item fragment;

    public DiscsModule() {
        super("discs");
    }

    /** By the name of the song, such as {@code pigstep}. */
    public static Item get(String song) {
        return DISCS.get(song);
    }

    /** Nine of them make the disc 5. */
    public static Item getFragment() {
        return fragment;
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        // The songs of 26.4 with the comparator_output of their files.
        add("otherside", 14);
        add("5", 15);
        add("pigstep", 13);
        add("relic", 14);
        add("creator", 12);
        add("creator_music_box", 11);
        add("precipice", 13);
        add("tears", 10);
        add("lava_chicken", 9);
        add("bounce", 8);
        add("flurry", 7);
        fragment = new ItemSimple("disc_fragment_5", CreativeTabs.tabMisc) {

            @Override
            @SideOnly(Side.CLIENT)
            public void addInformation(ItemStack stack, EntityPlayer player, List<String> lines, boolean advanced) {
                lines.add(StatCollector.translateToLocal("item.retromcrenewed.disc_fragment_5.desc"));
            }
        };
        GameRegistry.registerItem(fragment, "disc_fragment_5");
        MinecraftForge.EVENT_BUS.register(this);
    }

    private static void add(String song, int signal) {
        ItemDisc disc = new ItemDisc(song, signal);
        GameRegistry.registerItem(disc, "music_disc_" + song);
        DISCS.put(song, disc);
    }

    @Override
    public void init(FMLInitializationEvent event) {
        GameRegistry.addShapelessRecipe(
            new ItemStack(get("5")),
            fragment,
            fragment,
            fragment,
            fragment,
            fragment,
            fragment,
            fragment,
            fragment,
            fragment);
        // The weights of 26.4, made to fit the sums of 1.7.10.
        addLoot(ChestGenHooks.DUNGEON_CHEST, "otherside", 1);
        addLoot(ChestGenHooks.STRONGHOLD_CORRIDOR, "otherside", 1);
        addLoot(ChestGenHooks.MINESHAFT_CORRIDOR, "bounce", 3);
        // From trail ruins, trial chambers, igloos and the ancient city.
        addLoot(ChestGenHooks.PYRAMID_DESERT_CHEST, "relic", 1);
        addLoot(ChestGenHooks.PYRAMID_JUNGLE_CHEST, "precipice", 1);
        addLoot(ChestGenHooks.STRONGHOLD_CROSSING, "creator", 1);
        addLoot(ChestGenHooks.STRONGHOLD_LIBRARY, "creator_music_box", 1);
        addLoot(ChestGenHooks.DUNGEON_CHEST, "flurry", 1);
        ChestGenHooks.addItem(
            ChestGenHooks.STRONGHOLD_CORRIDOR,
            new WeightedRandomChestContent(new ItemStack(fragment), 1, 3, 4));
    }

    private static void addLoot(String chest, String song, int weight) {
        ChestGenHooks.addItem(chest, new WeightedRandomChestContent(new ItemStack(get(song)), 1, 1, weight));
    }

    /** loot_table/entities/ghast and zombie of 26.4: a ghast killed with its own fireball, a chicken jockey. */
    @SubscribeEvent
    public void onDrops(LivingDropsEvent event) {
        if (!(event.source.getEntity() instanceof EntityPlayer)) return;
        if (event.entity instanceof EntityGhast && event.source.getSourceOfDamage() instanceof EntityLargeFireball)
            event.entity.entityDropItem(new ItemStack(get("tears")), 0);
        if (event.entity instanceof EntityZombie zombie && zombie.isChild()
            && zombie.ridingEntity instanceof EntityChicken)
            event.entity.entityDropItem(new ItemStack(get("lava_chicken")), 0);
    }
}
