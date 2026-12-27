package com.marrybye.retromcrenewed.modules.carry.client;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.inventory.IInventory;
import net.minecraft.util.MovingObjectPosition;
import net.minecraftforge.client.event.GuiOpenEvent;

import com.marrybye.retromcrenewed.modules.carry.Carrier;
import com.marrybye.retromcrenewed.modules.carry.CarryModule;
import com.marrybye.retromcrenewed.modules.carry.CarryRules;
import com.marrybye.retromcrenewed.modules.carry.network.CarryRequest;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/** What the player at this computer does with the hands. The gamepad presses the same keys. */
public final class CarryControls {

    private static final int NO_SLOT = -1;

    /** The key that picked something up does nothing else until it is released, or the block would be back at once. */
    private static boolean isWaiting;
    /** The place in the hotbar stays the same while something is carried. */
    private static int slot = NO_SLOT;

    CarryControls() {}

    public static boolean isBusy() {
        return Carrier.isCarrying(Minecraft.getMinecraft().thePlayer);
    }

    /** Whether the click was for this module. */
    public static boolean use() {
        Minecraft mc = Minecraft.getMinecraft();
        if (isWaiting) return true;
        boolean isCarrying = isBusy();
        if (!isCarrying && !canPickUp()) return false;
        MovingObjectPosition target = mc.objectMouseOver;
        if (target != null && target.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
            CarryModule.CHANNEL.sendToServer(
                new CarryRequest(!isCarrying, target.blockX, target.blockY, target.blockZ, target.sideHit));
            mc.thePlayer.swingItem();
        }
        isWaiting = true;
        return true;
    }

    /** Whether sneaking and using would pick up what the player looks at. */
    static boolean canPickUp() {
        Minecraft mc = Minecraft.getMinecraft();
        MovingObjectPosition target = mc.objectMouseOver;
        if (!mc.thePlayer.isSneaking() || mc.thePlayer.inventory.getCurrentItem() != null
            || target == null
            || target.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) return false;
        Block block = mc.theWorld.getBlock(target.blockX, target.blockY, target.blockZ);
        return CarryRules.canAsk(block)
            && mc.theWorld.getTileEntity(target.blockX, target.blockY, target.blockZ) instanceof IInventory;
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (event.phase != TickEvent.Phase.END) return;
        if (isWaiting && !mc.gameSettings.keyBindUseItem.getIsKeyPressed()) isWaiting = false;
        if (!isBusy()) {
            slot = NO_SLOT;
            return;
        }
        if (slot == NO_SLOT) slot = mc.thePlayer.inventory.currentItem;
        mc.thePlayer.inventory.currentItem = slot;
    }

    /** Things in the inventory cannot be moved without a hand. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onScreen(GuiOpenEvent event) {
        if ((event.gui instanceof GuiInventory || event.gui instanceof GuiContainerCreative) && isBusy()) {
            event.setCanceled(true);
            CarryHints.show("hands_full");
        }
    }
}
