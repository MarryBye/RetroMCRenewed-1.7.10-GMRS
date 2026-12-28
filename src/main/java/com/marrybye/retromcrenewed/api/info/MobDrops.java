package com.marrybye.retromcrenewed.api.info;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingDropsEvent;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * More drops for mobs that are not ours to change. What is added here falls in the game and is shown by recipe viewers;
 * a mob class that drops things by itself does not need it.
 */
public final class MobDrops {

    private static final Map<Class<? extends EntityLivingBase>, List<MobDrop>> DROPS = new LinkedHashMap<>();
    private static final Map<Class<? extends EntityLivingBase>, List<MobDrop>> DESCRIBED = new LinkedHashMap<>();

    private MobDrops() {}

    /** Also for all mobs that extend this class. */
    public static void add(Class<? extends EntityLivingBase> mob, MobDrop drop) {
        if (DROPS.isEmpty()) MinecraftForge.EVENT_BUS.register(new MobDrops());
        DROPS.computeIfAbsent(mob, key -> new ArrayList<>())
            .add(drop);
    }

    /** The same for what already drops in another way, only to tell of it. */
    public static void describe(Class<? extends EntityLivingBase> mob, MobDrop drop) {
        DESCRIBED.computeIfAbsent(mob, key -> new ArrayList<>())
            .add(drop);
    }

    /** What has been added or described for this mob. */
    public static List<MobDrop> of(EntityLivingBase mob) {
        List<MobDrop> found = find(DROPS, mob);
        found.addAll(find(DESCRIBED, mob));
        return found;
    }

    private static List<MobDrop> find(Map<Class<? extends EntityLivingBase>, List<MobDrop>> drops,
        EntityLivingBase mob) {
        List<MobDrop> found = new ArrayList<>();
        for (Map.Entry<Class<? extends EntityLivingBase>, List<MobDrop>> entry : drops.entrySet()) {
            if (!entry.getKey()
                .isInstance(mob)) continue;
            for (MobDrop drop : entry.getValue()) if (drop.isFor(mob)) found.add(drop);
        }
        return found;
    }

    @SubscribeEvent
    public void onDrops(LivingDropsEvent event) {
        EntityLivingBase mob = event.entityLiving;
        for (MobDrop drop : find(DROPS, mob)) {
            ItemStack stack = drop.roll(event, mob.getRNG());
            if (stack != null) event.drops.add(new EntityItem(mob.worldObj, mob.posX, mob.posY, mob.posZ, stack));
        }
    }
}
