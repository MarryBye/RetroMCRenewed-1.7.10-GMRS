package com.marrybye.retromcrenewed.modules.emisupport.client.info;

import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.TreeSet;

import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.entity.boss.EntityWither;
import net.minecraft.entity.monster.EntityCaveSpider;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.monster.EntitySilverfish;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.monster.EntitySnowman;
import net.minecraft.entity.monster.EntityWitch;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.BiomeGenHills;
import net.minecraft.world.gen.structure.MapGenNetherBridge;
import net.minecraftforge.common.DungeonHooks;

import com.marrybye.retromcrenewed.api.info.MobDrop;
import com.marrybye.retromcrenewed.api.info.MobDrops;
import com.marrybye.retromcrenewed.api.info.MobKinds;
import com.marrybye.retromcrenewed.api.info.MobSpawn;
import com.marrybye.retromcrenewed.api.info.MobSpawns;
import com.marrybye.retromcrenewed.api.info.OreDeposit;
import com.marrybye.retromcrenewed.api.info.OreDeposits;

/** What the game itself does and cannot be asked for: its ores, and the mobs of its structures. */
public final class VanillaInfo {

    private static final int WITHER_SKELETON = 1;
    private static final int DISCS = 12;
    private static final int DUNGEONS = 2000;

    private VanillaInfo() {}

    public static void describe() {
        addOres();
        VanillaStructures.describe();
        MobKinds.add(
            EntitySkeleton.class,
            "wither",
            "mob.retromcrenewed.wither_skeleton",
            mob -> ((EntitySkeleton) mob).setSkeletonType(WITHER_SKELETON));
        addFortress();
        // EntityCreeper.onDeath: any of the discs from 13 to wait.
        for (int id = Item.getIdFromItem(Items.record_13); id <= Item.getIdFromItem(Items.record_wait); id++)
            MobDrops.describe(
                EntityCreeper.class,
                MobDrop.of(new ItemStack(Item.getItemById(id)))
                    .chance(1.0F / DISCS)
                    .when("drop.retromcrenewed.by_skeleton", event -> true));
        add(EntityCaveSpider.class, 0, "mineshaft");
        add(EntitySilverfish.class, 0, "stronghold");
        add(EntityWitch.class, 0, "witch_hut");
        add(EntityVillager.class, 0, "village");
        add(EntityIronGolem.class, 0, "golem");
        add(EntitySnowman.class, 0, "built");
        add(EntityWither.class, 0, "built");
        add(EntityDragon.class, Places.END, "dragon");
    }

    private static void add(Class<? extends EntityLivingBase> mob, int dimension, String place) {
        MobSpawns.add(
            MobSpawn.of(mob)
                .dimension(dimension)
                .place("spawn.retromcrenewed." + place));
    }

    /** Also mobs that other mods put into the spawners. */
    public static void describeDungeons() {
        Random random = new Random(0);
        Set<String> mobs = new TreeSet<>();
        for (int i = 0; i < DUNGEONS; i++) mobs.add(DungeonHooks.getRandomDungeonMob(random));
        for (String mob : mobs) {
            Class<?> type = (Class<?>) EntityList.stringToClassMapping.get(mob);
            if (type != null && EntityLivingBase.class.isAssignableFrom(type))
                add(type.asSubclass(EntityLivingBase.class), 0, "dungeon");
        }
    }

    private static void addFortress() {
        List<?> spawns = new MapGenNetherBridge().getSpawnList();
        for (Object entry : spawns) {
            BiomeGenBase.SpawnListEntry spawn = (BiomeGenBase.SpawnListEntry) entry;
            @SuppressWarnings("unchecked")
            Class<? extends EntityLivingBase> type = spawn.entityClass;
            MobSpawn place = MobSpawn.of(type)
                .dimension(Places.NETHER)
                .group(spawn.minGroupCount, spawn.maxGroupCount)
                .place("spawn.retromcrenewed.fortress");
            // Only one of five skeletons there is an ordinary one.
            if (type == EntitySkeleton.class)
                place.only(mob -> ((EntitySkeleton) mob).getSkeletonType() == WITHER_SKELETON);
            MobSpawns.add(place);
        }
    }

    /** {@code BiomeDecorator.generateOres}, {@code BiomeGenHills} and {@code ChunkProviderHell}. */
    private static void addOres() {
        OreDeposits.add(
            OreDeposit.of(Blocks.coal_ore, 0, 127)
                .veins(20, 16));
        OreDeposits.add(
            OreDeposit.of(Blocks.iron_ore, 0, 63)
                .veins(20, 8));
        OreDeposits.add(
            OreDeposit.of(Blocks.gold_ore, 0, 31)
                .veins(2, 8));
        OreDeposits.add(
            OreDeposit.of(Blocks.redstone_ore, 0, 15)
                .veins(8, 7));
        OreDeposits.add(
            OreDeposit.of(Blocks.diamond_ore, 0, 15)
                .veins(1, 7));
        OreDeposits.add(
            OreDeposit.of(Blocks.lapis_ore, 0, 30)
                .shape(OreDeposit.Shape.PEAK)
                .veins(1, 6));
        OreDeposits.add(
            OreDeposit.of(Blocks.emerald_ore, 4, 31)
                .veins(5.5D, 1)
                .biomes(BiomeGenHills.class::isInstance));
        OreDeposits.add(
            OreDeposit.of(Blocks.monster_egg, 0, 63)
                .veins(7, 8)
                .biomes(BiomeGenHills.class::isInstance));
        OreDeposits.add(
            OreDeposit.of(Blocks.dirt, 0, 255)
                .veins(20, 32));
        OreDeposits.add(
            OreDeposit.of(Blocks.gravel, 0, 255)
                .veins(10, 32));
        OreDeposits.add(
            OreDeposit.of(Blocks.quartz_ore, 10, 117)
                .veins(16, 13)
                .dimensions(Places.NETHER));
    }
}
