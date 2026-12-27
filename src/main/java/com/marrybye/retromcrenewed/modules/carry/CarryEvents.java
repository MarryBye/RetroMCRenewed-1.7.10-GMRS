package com.marrybye.retromcrenewed.modules.carry;

import java.util.UUID;

import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.EntityInteractEvent;
import net.minecraftforge.event.entity.player.PlayerDropsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerUseItemEvent;
import net.minecraftforge.event.world.BlockEvent;

import com.marrybye.retromcrenewed.modules.carry.network.CarriedLook;
import com.marrybye.retromcrenewed.modules.carry.network.RulesMessage;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerChangedDimensionEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerRespawnEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/** Keeps the block with its player, and the hands of the player away from everything else. */
public final class CarryEvents {

    private static final UUID SLOWNESS = UUID.fromString("1f7d3c52-6d0b-4c61-9b0e-0a5a4d0c7e11");
    private static final int MULTIPLY_TOTAL = 2;
    private static final int PICKUP_DELAY = 40;

    @SubscribeEvent
    public void onConstruct(EntityEvent.EntityConstructing event) {
        if (event.entity instanceof EntityPlayer)
            event.entity.registerExtendedProperties(Carrier.IDENTIFIER, new Carrier());
    }

    @SubscribeEvent
    public void onTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof EntityPlayerMP player)) return;
        Carrier carrier = Carrier.get(player);
        slowDown(player, carrier.getBlock() != null);
        if (carrier.updateLook()) CarryModule.CHANNEL.sendToWatchers(new CarriedLook(player), player);
    }

    private static void slowDown(EntityPlayer player, boolean isSlow) {
        IAttributeInstance speed = player.getEntityAttribute(SharedMonsterAttributes.movementSpeed);
        AttributeModifier modifier = speed.getModifier(SLOWNESS);
        if (isSlow == (modifier != null)) return;
        if (isSlow) speed.applyModifier(
            new AttributeModifier(SLOWNESS, "Carrying a block", CarryConfig.speed - 1, MULTIPLY_TOTAL).setSaved(false));
        else speed.removeModifier(modifier);
    }

    @SubscribeEvent
    public void onLogin(PlayerLoggedInEvent event) {
        if (event.player instanceof EntityPlayerMP player)
            CarryModule.CHANNEL.sendTo(new RulesMessage(CarryRules.own()), player);
        sendOwn(event.player);
    }

    @SubscribeEvent
    public void onRespawn(PlayerRespawnEvent event) {
        sendOwn(event.player);
    }

    @SubscribeEvent
    public void onDimension(PlayerChangedDimensionEvent event) {
        sendOwn(event.player);
    }

    private static void sendOwn(EntityPlayer player) {
        Carrier.get(player)
            .updateLook();
        if (player instanceof EntityPlayerMP user) CarryModule.CHANNEL.sendTo(new CarriedLook(player), user);
    }

    @SubscribeEvent
    public void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.target instanceof EntityPlayer target && Carrier.isCarrying(target)
            && event.entityPlayer instanceof EntityPlayerMP user)
            CarryModule.CHANNEL.sendTo(new CarriedLook(target), user);
    }

    /** The way back from the End, and death with the rule keepInventory. */
    @SubscribeEvent
    public void onClone(PlayerEvent.Clone event) {
        Carrier.get(event.entityPlayer)
            .setBlock(
                Carrier.get(event.original)
                    .getBlock());
    }

    /**
     * The block breaks with everything else that the player loses. Before the mods that make graves of the drops. The
     * game does not ask with the rule keepInventory.
     */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onDrops(PlayerDropsEvent event) {
        EntityPlayer player = event.entityPlayer;
        Carrier carrier = Carrier.get(player);
        CarriedBlock block = carrier.getBlock();
        if (block == null) return;
        carrier.setBlock(null);
        for (ItemStack stack : block.getDrops()) {
            EntityItem item = new EntityItem(player.worldObj, player.posX, player.posY + 0.5D, player.posZ, stack);
            item.delayBeforeCanPickup = PICKUP_DELAY;
            event.drops.add(item);
        }
    }

    // The packets of the game do not come so far, see NetHandlerPlayServerMixin. These are for other mods, and for the
    // client.

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onAttack(AttackEntityEvent event) {
        if (Carrier.isCarrying(event.entityPlayer)) event.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onInteract(EntityInteractEvent event) {
        if (Carrier.isCarrying(event.entityPlayer)) event.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onUse(PlayerUseItemEvent.Start event) {
        if (Carrier.isCarrying(event.entityPlayer)) event.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onBreak(BlockEvent.BreakEvent event) {
        if (Carrier.isCarrying(event.getPlayer())) event.setCanceled(true);
    }
}
