package com.marrybye.retromcrenewed.modules.village.trade;

import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.world.WorldServer;

import com.marrybye.retromcrenewed.api.village.VillagerBiomeType;
import com.marrybye.retromcrenewed.api.village.VillagerProfession;
import com.marrybye.retromcrenewed.modules.village.network.PacketSyncVillagerData;
import com.marrybye.retromcrenewed.modules.village.network.VillageNetwork;

/**
 * Zombie villagers wear the clothes of the villager they were, or of a random one when they spawned as zombies (26.4
 * {@code ZombieVillager}). Everything about the villager is in the snapshot that a cured one gets back.
 */
public final class ZombieVillagers {

    static final String SNAPSHOT = "VTB_VillagerSnapshot";

    private ZombieVillagers() {}

    /** Chooses the villager that a new zombie villager was. */
    public static void ensureChosen(EntityZombie zombie) {
        if (!zombie.isVillager() || zombie.getEntityData()
            .hasKey(SNAPSHOT, 10)) return;
        VillagerProfession[] professions = VillagerProfession.values();
        VillagerBiomeType biome = VillagerBiomeType.fromBiome(
            zombie.worldObj
                .getBiomeGenForCoords(MathHelper.floor_double(zombie.posX), MathHelper.floor_double(zombie.posZ)));
        set(
            zombie,
            professions[zombie.getRNG()
                .nextInt(professions.length)],
            1,
            biome);
    }

    public static void set(EntityZombie zombie, VillagerProfession profession, int level, VillagerBiomeType biome) {
        VillagerDataIEEP data = new VillagerDataIEEP();
        data.setManaged(true);
        data.setProfession(profession);
        data.setLevel(level);
        data.setBiomeType(biome);
        NBTTagCompound snapshot = new NBTTagCompound();
        snapshot.setTag("Data", data.writeSnapshot());
        zombie.getEntityData()
            .setTag(SNAPSHOT, snapshot);
    }

    private static NBTTagCompound data(EntityZombie zombie) {
        return zombie.getEntityData()
            .getCompoundTag(SNAPSHOT)
            .getCompoundTag("Data")
            .getCompoundTag(VillagerDataIEEP.NBT_KEY);
    }

    public static VillagerProfession getProfession(EntityZombie zombie) {
        return VillagerProfession.fromName(data(zombie).getString("Profession"));
    }

    public static int getLevel(EntityZombie zombie) {
        return Math.max(1, data(zombie).getInteger("Level"));
    }

    public static VillagerBiomeType getBiome(EntityZombie zombie) {
        return VillagerBiomeType.fromName(data(zombie).getString("BiomeType"));
    }

    private static PacketSyncVillagerData message(EntityZombie zombie) {
        return new PacketSyncVillagerData(
            zombie.getEntityId(),
            getProfession(zombie).name(),
            getLevel(zombie),
            getBiome(zombie).ordinal(),
            true,
            false);
    }

    public static void sendTo(EntityZombie zombie, EntityPlayerMP player) {
        ensureChosen(zombie);
        VillageNetwork.sendVillagerData(player, message(zombie));
    }

    /** The spawner makes a zombie a villager when players see it already. */
    public static void sendToTracking(EntityZombie zombie) {
        ensureChosen(zombie);
        ((WorldServer) zombie.worldObj).getEntityTracker()
            .func_151247_a(zombie, VillageNetwork.INSTANCE.getPacketFrom(message(zombie)));
    }
}
