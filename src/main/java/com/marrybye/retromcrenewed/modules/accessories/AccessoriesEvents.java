package com.marrybye.retromcrenewed.modules.accessories;

import java.io.File;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.event.entity.player.PlayerDropsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;

import com.marrybye.retromcrenewed.common.slots.HeldSlots;
import com.marrybye.retromcrenewed.common.slots.IItemWithSlots;
import com.marrybye.retromcrenewed.common.slots.StorageSpec;
import com.marrybye.retromcrenewed.common.slots.StorageTrinkets;
import com.marrybye.retromcrenewed.modules.accessories.baubles.Baubles;

import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerChangedDimensionEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerRespawnEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/** Keeps the worn things through deaths, worlds and the network. */
public class AccessoriesEvents {

    private static final int PICKUP_DELAY = 40;
    private static final int MONSTER_LIGHT = 8;

    @SubscribeEvent
    public void onConstruct(EntityEvent.EntityConstructing event) {
        if (event.entity instanceof EntityPlayer)
            event.entity.registerExtendedProperties(PlayerAccessories.IDENTIFIER, new PlayerAccessories());
    }

    @SubscribeEvent
    public void onTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        EntityPlayer player = event.player;
        Baubles.tick(player);
        if (!(player instanceof EntityPlayerMP user)) return;
        PlayerAccessories accessories = PlayerAccessories.get(player);
        if (player.isEntityAlive() && accessories.hasDropped()
            && player.openContainer == player.inventoryContainer
            && accessories.restoreFromInventory(player)) {
            player.inventoryContainer.detectAndSendChanges();
        }
        accessories.sendChanges(user);
    }

    @SubscribeEvent
    public void onLogin(PlayerLoggedInEvent event) {
        PlayerAccessories.get(event.player)
            .moveLeft();
        sendAll(event.player, event.player);
        Baubles.onLogin(event.player);
    }

    /** EntityMob.isValidLightLevel of 1.7.10, as if the lanterns were blocks. The Nether does not ask for light. */
    @SubscribeEvent
    public void onSpawn(LivingSpawnEvent.CheckSpawn event) {
        if (!AccessoriesConfig.lanternStopsMonsters || event.world.isRemote
            || event.world.provider.isHellWorld
            || !(event.entityLiving instanceof EntityMob)) return;
        int light = CarriedLight.getLight(
            event.world,
            MathHelper.floor_float(event.x),
            MathHelper.floor_float(event.y),
            MathHelper.floor_float(event.z));
        if (light > event.world.rand.nextInt(MONSTER_LIGHT)) event.setResult(Event.Result.DENY);
    }

    @SubscribeEvent
    public void onRespawn(PlayerRespawnEvent event) {
        sendAll(event.player, event.player);
    }

    @SubscribeEvent
    public void onDimension(PlayerChangedDimensionEvent event) {
        sendAll(event.player, event.player);
    }

    @SubscribeEvent
    public void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.target instanceof EntityPlayer target) sendAll(target, event.entityPlayer);
    }

    private static void sendAll(EntityPlayer of, EntityPlayer to) {
        if (to instanceof EntityPlayerMP user) PlayerAccessories.get(of)
            .sendAll(user);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onDeath(LivingDeathEvent event) {
        if (event.entityLiving.worldObj.isRemote || !(event.entityLiving instanceof EntityPlayer player)) return;
        int realArmor = 0;
        for (BodyPart part : BodyPart.values()) {
            if (player.inventory.armorInventory[part.getArmorIndex()] != null) realArmor |= 1 << part.ordinal();
        }
        PlayerAccessories.get(player)
            .recordRealArmor(realArmor);
    }

    /** The game asks only when the rule keepInventory is off. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onDrops(PlayerDropsEvent event) {
        EntityPlayer player = event.entityPlayer;
        PlayerAccessories accessories = PlayerAccessories.get(player);
        for (int place = 0; place < PlayerAccessories.SIZE; place++) {
            ItemStack stack = accessories.getOwn(place);
            if (stack == null) continue;
            accessories.rememberDrop(place, stack);
            accessories.setOwn(place, null);
            EntityItem item = new EntityItem(
                player.worldObj,
                player.posX,
                player.posY - 0.3D + player.getEyeHeight(),
                player.posZ,
                stack);
            item.delayBeforeCanPickup = PICKUP_DELAY;
            // As EntityPlayer throws the rest of the inventory.
            float speed = player.worldObj.rand.nextFloat() * 0.5F;
            double angle = player.worldObj.rand.nextFloat() * Math.PI * 2;
            item.motionX = -Math.sin(angle) * speed;
            item.motionZ = Math.cos(angle) * speed;
            item.motionY = 0.2D;
            event.drops.add(item);
        }
    }

    /**
     * Re-equips dropped cosmetic armour and accessories, and automatically routes picked-up items into worn pouches and
     * satchels when they already hold a matching partial stack or when the player's main inventory is full.
     */
    @SubscribeEvent
    public void onPickup(EntityItemPickupEvent event) {
        EntityPlayer player = event.entityPlayer;
        if (player.worldObj.isRemote || !player.isEntityAlive() || event.item == null) return;
        ItemStack stack = event.item.getEntityItem();
        if (stack == null || stack.stackSize <= 0) return;

        PlayerAccessories accessories = PlayerAccessories.get(player);
        if (accessories.hasDropped() && accessories.tryRestorePickup(player, stack)) {
            finishPickup(player, event, stack);
            return;
        }

        boolean moved = routePickupIntoWornBags(player, accessories, stack);
        if (moved) {
            finishPickup(player, event, stack);
        }
    }

    /**
     * Pass 1: top up any matching non-full stacks already inside worn storage trinkets with {@code autoPickupPartial}.
     * Pass 2: if the player's main inventory cannot hold the remainder, store overflow into worn storage trinkets with
     * {@code autoPickupOverflow}.
     */
    static boolean routePickupIntoWornBags(EntityPlayer player, PlayerAccessories accessories, ItemStack stack) {
        if (stack == null || stack.stackSize <= 0 || accessories == null) return false;
        boolean moved = false;

        // Pass 1: top up existing partial stacks inside eligible worn storage trinkets first.
        for (WornSlot slot : WornSlot.values()) {
            if (stack.stackSize <= 0) break;
            ItemStack holder = accessories.get(slot);
            if (holder == null || !(holder.getItem() instanceof IItemWithSlots)) continue;
            StorageSpec spec = StorageTrinkets.findFor(holder);
            if (spec == null || !spec.autoPickupPartial()) continue;
            if (HeldSlots.insertPartialOnly(holder, stack)) {
                accessories.set(slot, holder);
                moved = true;
            }
        }
        if (stack.stackSize <= 0) return moved;

        // Pass 2: if main inventory is full (cannot accept this stack), route overflow into empty storage slots.
        if (!hasInventoryRoom(player, stack)) {
            for (WornSlot slot : WornSlot.values()) {
                if (stack.stackSize <= 0) break;
                ItemStack holder = accessories.get(slot);
                if (holder == null || !(holder.getItem() instanceof IItemWithSlots)) continue;
                StorageSpec spec = StorageTrinkets.findFor(holder);
                if (spec == null || !spec.autoPickupOverflow()) continue;
                if (HeldSlots.insertAll(holder, stack)) {
                    accessories.set(slot, holder);
                    moved = true;
                }
            }
        }
        return moved;
    }

    private static boolean hasInventoryRoom(EntityPlayer player, ItemStack stack) {
        ItemStack[] main = player.inventory.mainInventory;
        int limit = Math.min(stack.getMaxStackSize(), player.inventory.getInventoryStackLimit());
        for (ItemStack slot : main) {
            if (slot == null) return true;
            if (stack.isStackable() && slot.isItemEqual(stack)
                && ItemStack.areItemStackTagsEqual(slot, stack)
                && slot.stackSize < limit) {
                return true;
            }
        }
        return false;
    }

    private static void finishPickup(EntityPlayer player, EntityItemPickupEvent event, ItemStack stack) {
        player.worldObj.playSoundAtEntity(
            player,
            "random.pop",
            0.2F,
            ((player.getRNG()
                .nextFloat()
                - player.getRNG()
                    .nextFloat())
                * 0.7F + 1.0F) * 2.0F);
        if (stack.stackSize <= 0) {
            event.item.setDead();
            event.setCanceled(true);
        }
        player.inventoryContainer.detectAndSendChanges();
    }

    @SubscribeEvent
    public void onClone(PlayerEvent.Clone event) {
        PlayerAccessories.get(event.entityPlayer)
            .copyFrom(PlayerAccessories.get(event.original));
    }

    /** Worlds that were played with Baubles have a file of it. */
    @SubscribeEvent
    public void onLoad(PlayerEvent.LoadFromFile event) {
        if (Baubles.INSTALLED || !PlayerAccessories.get(event.entityPlayer)
            .startImport()) return;
        String name = event.entityPlayer.getCommandSenderName();
        Baubles.importFile(
            event.entityPlayer,
            new File(event.playerDirectory, name + ".baub"),
            new File(event.playerDirectory, name + ".baubback"));
    }
}
