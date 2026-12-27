package com.marrybye.retromcrenewed.modules.accessories;

import java.io.File;
import java.util.List;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.event.entity.player.PlayerDestroyItemEvent;
import net.minecraftforge.event.entity.player.PlayerDropsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerUseItemEvent;

import com.marrybye.retromcrenewed.common.entity.Offhand;
import com.marrybye.retromcrenewed.common.slots.HeldSlots;
import com.marrybye.retromcrenewed.common.slots.SlotKinds;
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
    private static final int OWNER_ENDS = 200;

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
        if (player.isEntityAlive() && player.openContainer == player.inventoryContainer && LostItems.putOnAll(player))
            player.inventoryContainer.detectAndSendChanges();
        Supplies usedUp = accessories.usedUp;
        accessories.usedUp = null;
        if (usedUp != null && player.isEntityAlive() && usedUp.refill(player))
            player.inventoryContainer.detectAndSendChanges();
        accessories.sendChanges(user);
    }

    @SubscribeEvent
    public void onUsedUp(PlayerDestroyItemEvent event) {
        Supplies.ask(event.entityPlayer, event.original, Offhand.isActive(event.entityPlayer));
    }

    /** Food does not tell that it was the last. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onEaten(PlayerUseItemEvent.Finish event) {
        EntityPlayer player = event.entityPlayer;
        if (event.result == null || event.result.stackSize <= 0)
            Supplies.ask(player, event.item, Offhand.isActive(player) || Offhand.isUsing(player));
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

    /** The game asks only when the rule keepInventory is off. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onDrops(PlayerDropsEvent event) {
        EntityPlayer player = event.entityPlayer;
        PlayerAccessories accessories = PlayerAccessories.get(player);
        for (int place = 0; place < PlayerAccessories.SIZE; place++) {
            ItemStack stack = accessories.getOwn(place);
            if (stack == null) continue;
            accessories.setOwn(place, null);
            LostItems.mark(stack, player, place);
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
     * What the player has lost goes back to where it was worn, and storages take what belongs to them. The game does
     * the
     * rest, also if nothing is left. Last, so that nothing is taken if another mod forbids it.
     */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onPickup(EntityItemPickupEvent event) {
        EntityPlayer player = event.entityPlayer;
        ItemStack stack = event.item.getEntityItem();
        if (player.worldObj.isRemote || !player.isEntityAlive()
            || event.getResult() == Event.Result.DENY
            || !isAllowed(player, event.item)
            || LostItems.putOn(player, stack)
            // It waits for its belt in the inventory.
            || LostItems.belongsTo(stack, player)) return;
        collect(player, stack);
    }

    /** As EntityItem: what was thrown to somebody belongs to them for a while. */
    private static boolean isAllowed(EntityPlayer player, EntityItem item) {
        String owner = item.func_145798_i();
        return owner == null || owner.equals(player.getCommandSenderName()) || item.lifespan - item.age <= OWNER_ENDS;
    }

    private static void collect(EntityPlayer player, ItemStack stack) {
        List<Slot> worn = HeldSlots.getWorn(player);
        worn.removeIf(slot -> {
            StorageSpec spec = StorageTrinkets.find(slot.getStack());
            return spec == null || !spec.isCollecting();
        });
        worn = StorageTrinkets.rank(worn, stack);
        for (Slot slot : worn) {
            ItemStack storage = slot.getStack();
            if (HeldSlots.insertToSame(storage, stack)) slot.putStack(storage);
        }
        if (stack.stackSize <= 0 || hasRoom(player.inventory, stack)) return;
        for (Slot slot : worn) {
            ItemStack storage = slot.getStack();
            if (HeldSlots.insertAll(storage, stack)) slot.putStack(storage);
        }
    }

    private static boolean hasRoom(InventoryPlayer inventory, ItemStack stack) {
        int most = Math.min(stack.getMaxStackSize(), inventory.getInventoryStackLimit());
        for (ItemStack other : inventory.mainInventory) {
            if (other == null || SlotKinds.isSame(other, stack) && other.stackSize < most) return true;
        }
        return false;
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
