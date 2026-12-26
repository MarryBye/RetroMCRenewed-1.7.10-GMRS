package com.marrybye.retromcrenewed.modules.offhand.client;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.common.entity.Offhand;
import com.marrybye.retromcrenewed.common.item.ILoadedWeapon;
import com.marrybye.retromcrenewed.mixins.early.offhand.client.PlayerUseAccessor;

/** What the two hands of a player look like. */
public final class Hands {

    private static boolean onlyArm;

    private Hands() {}

    /** The bare arm of the first person has no pose. */
    public static void drawArm(Runnable drawing) {
        onlyArm = true;
        try {
            drawing.run();
        } finally {
            onlyArm = false;
        }
    }

    /** Draws one hand: its item is the held one, and what the other hand does is hidden. */
    public static void draw(EntityPlayer player, boolean offhand, Runnable drawing) {
        PlayerUseAccessor use = (PlayerUseAccessor) player;
        ItemStack item = use.offhand$getItemInUse();
        int count = use.offhand$getItemInUseCount();
        float swing = player.swingProgress;
        float previousSwing = player.prevSwingProgress;
        if (Offhand.isUsing(player) != offhand) {
            use.offhand$setItemInUse(null);
            use.offhand$setItemInUseCount(0);
        }
        if (Offhand.isSwinging(player) != offhand) player.swingProgress = player.prevSwingProgress = 0.0F;
        try {
            Offhand.run(player, offhand, drawing);
        } finally {
            use.offhand$setItemInUse(item);
            use.offhand$setItemInUseCount(count);
            player.swingProgress = swing;
            player.prevSwingProgress = previousSwing;
        }
    }

    /** Whether the pose of the player is that of the second hand, which does something or holds a loaded crossbow. */
    public static boolean isOffhandPose(EntityPlayer player) {
        if (onlyArm) return false;
        if (isBlocked(player, false)) return true;
        if (player.getItemInUseCount() > 0) return Offhand.isUsing(player);
        return player.swingProgress > 0.0F && Offhand.isSwinging(player);
    }

    /** ItemInHandRenderer.evaluateWhichHandsToRender: a weapon that needs both hands is the only one to be seen. */
    public static boolean isShown(EntityPlayer player, boolean offhand) {
        if (player.getItemInUseCount() > 0) {
            ItemStack used = Offhand.getUsedItem(player);
            Item item = used == null ? null : used.getItem();
            if (item instanceof ItemBow || item instanceof ILoadedWeapon) return Offhand.isUsing(player) == offhand;
            return true;
        }
        return !isBlocked(player, offhand);
    }

    /**
     * Whether the other hand holds a loaded crossbow, which needs both. In 26.4 one in the second hand leaves the main
     * hand free.
     */
    public static boolean isBlocked(EntityPlayer player, boolean offhand) {
        if (player.getItemInUseCount() > 0) return false;
        boolean isMainLoaded = isLoaded(Offhand.getMainItem(player));
        return offhand ? isMainLoaded : !isMainLoaded && isLoaded(Offhand.getItem(player));
    }

    private static boolean isLoaded(ItemStack stack) {
        return stack != null && stack.getItem() instanceof ILoadedWeapon weapon && weapon.isLoaded(stack);
    }
}
