package com.marrybye.retromcrenewed.modules.village;

import java.util.UUID;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.entity.monster.EntityWitch;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.event.world.WorldEvent;

import com.marrybye.retromcrenewed.api.village.GossipType;
import com.marrybye.retromcrenewed.modules.village.ai.EntityAIWitchHeal;
import com.marrybye.retromcrenewed.modules.village.entity.EntityIllager;
import com.marrybye.retromcrenewed.modules.village.entity.EntityRaider;
import com.marrybye.retromcrenewed.modules.village.entity.EntityWanderingTrader;
import com.marrybye.retromcrenewed.modules.village.entity.RaiderAbilities;
import com.marrybye.retromcrenewed.modules.village.entity.RaiderData;
import com.marrybye.retromcrenewed.modules.village.poi.PoiEntry;
import com.marrybye.retromcrenewed.modules.village.poi.WorkstationPoiData;
import com.marrybye.retromcrenewed.modules.village.potion.VillagePotions;
import com.marrybye.retromcrenewed.modules.village.raid.RaidManager;
import com.marrybye.retromcrenewed.modules.village.raid.VillageRaids;
import com.marrybye.retromcrenewed.modules.village.trade.VillagerDataIEEP;
import com.marrybye.retromcrenewed.modules.village.trade.VillagerTradeManager;
import com.marrybye.retromcrenewed.modules.village.trade.WorkstationRegistry;
import com.marrybye.retromcrenewed.modules.village.trade.ZombieVillagers;
import com.marrybye.retromcrenewed.modules.village.world.IllagerStructures;
import com.marrybye.retromcrenewed.modules.village.world.WanderingTraderSpawner;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

public class VillagerEventHandler {

    @SubscribeEvent
    public void onEntityConstructing(EntityEvent.EntityConstructing event) {
        if (event.entity instanceof EntityVillager) {
            EntityVillager villager = (EntityVillager) event.entity;
            if (villager.getExtendedProperties(VillagerDataIEEP.IDENTIFIER) == null) {
                villager.registerExtendedProperties(VillagerDataIEEP.IDENTIFIER, new VillagerDataIEEP());
            }
            VillagerDataIEEP.get(villager)
                .init(villager, villager.worldObj);
        }
    }

    @SubscribeEvent
    public void onEntityJoinWorld(EntityJoinWorldEvent event) {
        if (!event.world.isRemote && event.entity instanceof EntityVillager) {
            EntityVillager villager = (EntityVillager) event.entity;
            VillagerTradeManager.ensureInitialized(villager);
            VillagerTradeManager.ensureAiTasks(villager);
        } else if (!event.world.isRemote && event.entity instanceof EntityWitch) {
            EntityWitch witch = (EntityWitch) event.entity;
            EntityRaider.addRaidTasks(witch, 1);
            witch.tasks.addTask(1, new EntityAIWitchHeal(witch));
        } else if (!event.world.isRemote && (event.entity instanceof EntityRaider
            || event.entity instanceof EntityZombie && !(event.entity instanceof EntityPigZombie))) {
                // In 26.4 they hunt every AbstractVillager.
                EntityCreature hunter = (EntityCreature) event.entity;
                hunter.targetTasks
                    .addTask(3, new EntityAINearestAttackableTarget(hunter, EntityWanderingTrader.class, 0, false));
            }
    }

    @SubscribeEvent
    public void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.target instanceof EntityZombie zombie && zombie.isVillager()
            && event.entityPlayer instanceof EntityPlayerMP player) {
            ZombieVillagers.sendTo(zombie, player);
        }
        if (event.target instanceof EntityVillager && event.entityPlayer instanceof EntityPlayerMP
            && !event.target.worldObj.isRemote) {
            EntityVillager villager = (EntityVillager) event.target;
            VillagerTradeManager.ensureInitialized(villager);
            VillagerTradeManager.ensureAiTasks(villager);
            VillagerTradeManager.sendDataTo(villager, (EntityPlayerMP) event.entityPlayer);
        }
    }

    @SubscribeEvent
    public void onBlockPlace(BlockEvent.PlaceEvent event) {
        if (event.world == null || event.world.isRemote) {
            return;
        }
        WorkstationPoiData poi = WorkstationPoiData.get(event.world);
        if (poi == null) {
            return;
        }
        net.minecraft.block.Block placed = event.world.getBlock(event.x, event.y, event.z);
        if ((event.block != null && WorkstationRegistry.isAnyWorkstation(event.block))
            || (event.placedBlock != null && WorkstationRegistry.isAnyWorkstation(event.placedBlock))
            || (placed != null && WorkstationRegistry.isAnyWorkstation(placed))) {
            poi.queueBlockCheck(event.x, event.y, event.z);
        }
    }

    @SubscribeEvent
    public void onBlockBreak(BlockEvent.BreakEvent event) {
        if (event.world == null || event.world.isRemote) {
            return;
        }
        WorkstationPoiData poi = WorkstationPoiData.get(event.world);
        if (poi == null) {
            return;
        }
        PoiEntry removed = poi.removePoi(event.x, event.y, event.z);
        UUID owner = removed != null ? removed.ownerVillagerId : null;
        boolean wasWorkstation = removed != null
            || (event.block != null && WorkstationRegistry.isAnyWorkstation(event.block));
        if (!wasWorkstation) {
            return;
        }
        EntityVillager affected = this.findLoadedVillager(event.world, owner, event.x, event.y, event.z);
        if (affected != null) {
            VillagerDataIEEP data = VillagerTradeManager.getData(affected);
            if (data.hasJobSite() && data.getJobSiteX() == event.x
                && data.getJobSiteY() == event.y
                && data.getJobSiteZ() == event.z) {
                VillagerTradeManager.handleJobSiteLost(affected);
            }
        }
    }

    private EntityVillager findLoadedVillager(net.minecraft.world.World world, UUID owner, int x, int y, int z) {
        if (owner != null) {
            for (Object obj : world.loadedEntityList) {
                if (obj instanceof EntityVillager && owner.equals(((EntityVillager) obj).getUniqueID())) {
                    return (EntityVillager) obj;
                }
            }
            return null;
        }
        for (Object obj : world.loadedEntityList) {
            if (obj instanceof EntityVillager) {
                EntityVillager villager = (EntityVillager) obj;
                VillagerDataIEEP data = VillagerTradeManager.getData(villager);
                if (data.hasJobSite() && data.getJobSiteX() == x
                    && data.getJobSiteY() == y
                    && data.getJobSiteZ() == z) {
                    return villager;
                }
            }
        }
        return null;
    }

    @SubscribeEvent
    public void onLivingHurt(net.minecraftforge.event.entity.living.LivingHurtEvent event) {
        if (event.entityLiving.worldObj.isRemote || !(event.entityLiving instanceof EntityVillager)) {
            return;
        }
        if (!(event.source != null && event.source.getEntity() instanceof EntityPlayer)) {
            return;
        }
        if (!VillageConfig.enableReputation) {
            return;
        }
        EntityPlayer attacker = (EntityPlayer) event.source.getEntity();
        EntityVillager villager = (EntityVillager) event.entityLiving;
        if (VillagerTradeManager.isCustomizableVillager(villager)) {
            VillagerTradeManager.getData(villager)
                .getGossip()
                .add(attacker.getUniqueID(), GossipType.MINOR_NEGATIVE, GossipType.REPUTATION_CHANGE_PER_EVENT);
        }
    }

    @SubscribeEvent
    public void onVillagerDeath(LivingDeathEvent event) {
        if (event.entityLiving.worldObj == null || event.entityLiving.worldObj.isRemote) {
            return;
        }
        if (event.entityLiving instanceof EntityVillager) {
            EntityVillager villager = (EntityVillager) event.entityLiving;
            VillagerTradeManager.onVillagerDeath(villager);
            if (event.source != null && event.source.getEntity() instanceof EntityPlayer
                && VillageConfig.enableReputation) {
                EntityPlayer killer = (EntityPlayer) event.source.getEntity();
                VillagerTradeManager.addGossipToNearbyVillagers(
                    villager,
                    killer,
                    GossipType.MAJOR_NEGATIVE,
                    GossipType.REPUTATION_CHANGE_PER_EVENT,
                    16.0D);
            }
            return;
        }
        if (!VillageConfig.enableRaids) {
            return;
        }
        RaidManager raids = RaidManager.get(event.entityLiving.worldObj);
        if (raids == null || raids.onRaiderDied(event.entityLiving, event.source)) {
            return;
        }
        if (event.source == null || !(event.source.getEntity() instanceof EntityPlayer)) {
            return;
        }
        if (this.givesBadOmen(event.entityLiving, raids)) {
            VillagePotions.applyBadOmen((EntityPlayer) event.source.getEntity());
        }
    }

    /** Captains always curse their killer and ordinary illagers sometimes do, but never next to a running raid. */
    private boolean givesBadOmen(EntityLivingBase dead, RaidManager raids) {
        if (raids.getRaidAt(dead.posX, dead.posZ) != null) {
            return false;
        }
        if (RaiderData.isCaptain(dead)) {
            return true;
        }
        if (dead instanceof EntityIllager && dead.getRNG()
            .nextInt(100) < VillageConfig.illagerBadOmenChance) {
            return true;
        }
        return this.matchesEntityKey(dead, VillageConfig.badOmenSourceEntities);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onRaiderHit(LivingHurtEvent event) {
        if (event.source.getEntity() instanceof EntityRaider) {
            RaiderAbilities.onHit((EntityRaider) event.source.getEntity(), event.entityLiving);
        }
    }

    private boolean matchesEntityKey(net.minecraft.entity.Entity entity, String[] keys) {
        if (entity == null || keys == null) {
            return false;
        }
        String raw = net.minecraft.entity.EntityList.getEntityString(entity);
        if (raw == null) {
            return false;
        }
        String lower = raw.toLowerCase();
        boolean vanillaClass = entity.getClass()
            .getName()
            .startsWith("net.minecraft.");
        for (String key : keys) {
            if (key == null) {
                continue;
            }
            String candidate = key.trim()
                .toLowerCase();
            if (candidate.isEmpty()) {
                continue;
            }
            if (candidate.equals(lower)) {
                return true;
            }
            if (vanillaClass && candidate.equals("minecraft:" + lower)) {
                return true;
            }
            int colon = candidate.indexOf(':');
            if (colon >= 0 && colon < candidate.length() - 1) {
                String shortName = candidate.substring(colon + 1);
                if (shortName.equals(lower) || lower.endsWith("." + shortName) || lower.endsWith(":" + shortName)) {
                    return true;
                }
            }
        }
        return false;
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player == null
            || event.player.worldObj == null
            || event.player.worldObj.isRemote) {
            return;
        }
        if (!VillageConfig.enableRaids || !(event.player instanceof EntityPlayerMP)) {
            return;
        }
        if (event.player.ticksExisted % 20 != 0) {
            return;
        }
        if (VillagePotions.getBadOmenLevel(event.player) <= 0) {
            return;
        }
        RaidManager manager = RaidManager.get(event.player.worldObj);
        if (manager != null) {
            manager.tryTriggerRaid((EntityPlayerMP) event.player);
        }
    }

    @SubscribeEvent
    public void onWorldTick(TickEvent.WorldTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.world == null || event.world.isRemote) {
            return;
        }
        WorkstationPoiData poi = WorkstationPoiData.get(event.world);
        if (poi != null) {
            poi.tick(event.world);
        }
        RaidManager raids = RaidManager.get(event.world);
        if (raids != null) {
            raids.tick(event.world);
        }
        VillageRaids.tick(event.world);
        IllagerStructures.tick(event.world);
        WanderingTraderSpawner.tick(event.world);
    }

    @SubscribeEvent
    public void onWorldUnload(WorldEvent.Unload event) {
        VillageRaids.onWorldUnload(event.world);
    }
}
