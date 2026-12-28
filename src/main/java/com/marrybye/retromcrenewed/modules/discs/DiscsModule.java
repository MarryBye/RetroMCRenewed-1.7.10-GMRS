package com.marrybye.retromcrenewed.modules.discs;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.entity.monster.EntityGhast;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityLargeFireball;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraftforge.common.ChestGenHooks;
import net.minecraftforge.event.entity.living.LivingDropsEvent;

import com.marrybye.retromcrenewed.api.info.MobDrop;
import com.marrybye.retromcrenewed.api.info.MobDrops;
import com.marrybye.retromcrenewed.core.Module;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.registry.GameRegistry;

/** The music discs that came after 1.7.10. Those of structures that do not exist here are in others. */
public class DiscsModule extends Module {

    private static final Map<String, Item> DISCS = new HashMap<>();

    public DiscsModule() {
        super("discs");
    }

    /** By the name of the song, such as {@code pigstep}. */
    public static Item get(String song) {
        return DISCS.get(song);
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        // The songs of 26.4 with the comparator_output of their files.
        add("otherside", 14);
        add("pigstep", 13);
        add("relic", 14);
        add("creator", 12);
        add("creator_music_box", 11);
        add("precipice", 13);
        add("tears", 10);
        add("lava_chicken", 9);
        add("bounce", 8);
        add("flurry", 7);
        addDrops();
    }

    private static void add(String song, int signal) {
        ItemDisc disc = new ItemDisc(song, signal);
        GameRegistry.registerItem(disc, "music_disc_" + song);
        DISCS.put(song, disc);
    }

    @Override
    public void init(FMLInitializationEvent event) {
        // The weights of 26.4, made to fit the sums of 1.7.10.
        addLoot(ChestGenHooks.DUNGEON_CHEST, "otherside", 1);
        addLoot(ChestGenHooks.STRONGHOLD_CORRIDOR, "otherside", 1);
        addLoot(ChestGenHooks.MINESHAFT_CORRIDOR, "bounce", 3);
        // From trail ruins, trial chambers, and igloos.
        addLoot(ChestGenHooks.PYRAMID_DESERT_CHEST, "relic", 1);
        addLoot(ChestGenHooks.PYRAMID_JUNGLE_CHEST, "precipice", 1);
        addLoot(ChestGenHooks.STRONGHOLD_CROSSING, "creator", 1);
        addLoot(ChestGenHooks.STRONGHOLD_LIBRARY, "creator_music_box", 1);
        addLoot(ChestGenHooks.DUNGEON_CHEST, "flurry", 1);
    }

    private static void addLoot(String chest, String song, int weight) {
        ChestGenHooks.addItem(chest, new WeightedRandomChestContent(new ItemStack(get(song)), 1, 1, weight));
    }

    /** loot_table/entities/ghast and zombie of 26.4: a ghast killed with its own fireball, a chicken jockey. */
    private static void addDrops() {
        MobDrops.add(
            EntityGhast.class,
            MobDrop.of(new ItemStack(get("tears")))
                .when(
                    "drop.retromcrenewed.own_fireball",
                    event -> isByPlayer(event) && event.source.getSourceOfDamage() instanceof EntityLargeFireball));
        MobDrops.add(
            EntityZombie.class,
            MobDrop.of(new ItemStack(get("lava_chicken")))
                .when(
                    "drop.retromcrenewed.chicken_jockey",
                    event -> isByPlayer(event) && event.entityLiving.isChild()
                        && event.entity.ridingEntity instanceof EntityChicken));
    }

    private static boolean isByPlayer(LivingDropsEvent event) {
        return event.source.getEntity() instanceof EntityPlayer;
    }
}
