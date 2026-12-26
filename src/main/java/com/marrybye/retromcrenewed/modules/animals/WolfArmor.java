package com.marrybye.retromcrenewed.modules.animals;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.EntityInteractEvent;

import com.marrybye.retromcrenewed.modules.animals.entity.IArmoredWolf;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** The armor of wolves of 26.4: it takes all damage until it breaks. */
public final class WolfArmor {

    /** Crackiness.WOLF_ARMOR */
    private static final float[] CRACKS = { 0.95F, 0.69F, 0.32F };
    private static final int REPAIRS = 8;
    /** The tag bypasses_wolf_armor by the names of 1.7.10. */
    private static final Set<String> BYPASSING = new HashSet<>(
        Arrays.asList(
            "drown",
            "inWall",
            "starve",
            "magic",
            "indirectMagic",
            "wither",
            "outOfWorld",
            "thorns",
            "retromcrenewed.freeze"));

    /** The armor of a wolf, or null. */
    public static ItemStack get(EntityWolf wolf) {
        IArmoredWolf armored = (IArmoredWolf) wolf;
        return armored.animals$canWearArmor() ? armored.animals$getArmor() : null;
    }

    private static void set(EntityWolf wolf, ItemStack armor) {
        ((IArmoredWolf) wolf).animals$setArmor(armor);
    }

    /** 0 for whole armor to 3. */
    public static int getCracks(ItemStack armor) {
        float left = (float) (armor.getMaxDamage() - armor.getItemDamage()) / armor.getMaxDamage();
        int cracks = 0;
        for (float limit : CRACKS) if (left < limit) cracks++;
        return cracks;
    }

    @SubscribeEvent
    public void onInteract(EntityInteractEvent event) {
        EntityPlayer player = event.entityPlayer;
        ItemStack held = player.getHeldItem();
        if (held == null || !(event.target instanceof EntityWolf wolf)
            || !((IArmoredWolf) wolf).animals$canWearArmor()
            || !wolf.isTamed()
            || !wolf.func_152114_e(player)) return;
        ItemStack armor = get(wolf);
        if (armor == null ? this.equip(player, held, wolf) : this.change(player, held, wolf, armor))
            event.setCanceled(true);
    }

    private boolean equip(EntityPlayer player, ItemStack held, EntityWolf wolf) {
        if (held.getItem() != AnimalItems.wolfArmor || wolf.isChild()) return false;
        if (wolf.worldObj.isRemote) return true;
        ItemStack armor = held.copy();
        armor.stackSize = 1;
        set(wolf, armor);
        wolf.playSound("retromcrenewed:item.armor.equip_wolf", 1, 1);
        use(player, held);
        return true;
    }

    /** Shears take it off, scutes repair it while the wolf sits. */
    private boolean change(EntityPlayer player, ItemStack held, EntityWolf wolf, ItemStack armor) {
        if (held.getItem() == Items.shears && !player.isSneaking()) {
            if (wolf.worldObj.isRemote) return true;
            set(wolf, null);
            wolf.entityDropItem(armor, wolf.height / 2);
            wolf.playSound("retromcrenewed:item.armor.unequip_wolf", 1, 1);
            held.damageItem(1, player);
            return true;
        }
        if (held.getItem() != AnimalItems.armadilloScute || !wolf.isSitting() || !armor.isItemDamaged()) return false;
        if (wolf.worldObj.isRemote) return true;
        ItemStack repaired = armor.copy();
        repaired.setItemDamage(Math.max(0, armor.getItemDamage() - armor.getMaxDamage() / REPAIRS));
        set(wolf, repaired);
        wolf.playSound("retromcrenewed:item.wolf_armor.repair", 1, 1);
        use(player, held);
        return true;
    }

    private static void use(EntityPlayer player, ItemStack held) {
        if (!player.capabilities.isCreativeMode && --held.stackSize <= 0) player.destroyCurrentEquippedItem();
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onHurt(LivingHurtEvent event) {
        if (!(event.entityLiving instanceof EntityWolf wolf) || wolf.worldObj.isRemote || !absorbs(event.source))
            return;
        ItemStack armor = get(wolf);
        if (armor == null || event.ammount <= 0) return;
        event.setCanceled(true);
        ((IArmoredWolf) wolf).animals$setAbsorbed();
        // A copy, as the wolf only tells the clients about another stack.
        ItemStack hurt = armor.copy();
        boolean isBroken = hurt.attemptDamageItem(MathHelper.ceiling_float_int(event.ammount), wolf.getRNG());
        set(wolf, isBroken ? null : hurt);
        if (isBroken) {
            wolf.playSound(
                "retromcrenewed:item.wolf_armor.break",
                0.8F,
                0.8F + wolf.getRNG()
                    .nextFloat() * 0.4F);
            showPieces(wolf, AnimalItems.wolfArmor, 5);
        } else if (getCracks(hurt) != getCracks(armor)) {
            wolf.playSound("retromcrenewed:item.wolf_armor.crack", 1, 1);
            showPieces(wolf, AnimalItems.armadilloScute, 20);
        }
    }

    private static boolean absorbs(DamageSource source) {
        return !BYPASSING.contains(source.damageType);
    }

    private static void showPieces(EntityWolf wolf, Item item, int count) {
        ((WorldServer) wolf.worldObj).func_147487_a(
            "iconcrack_" + Item.getIdFromItem(item),
            wolf.posX,
            wolf.posY + 1,
            wolf.posZ,
            count,
            0.2D,
            0.1D,
            0.2D,
            0.1D);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onDeath(LivingDeathEvent event) {
        if (!(event.entityLiving instanceof EntityWolf wolf) || wolf.worldObj.isRemote) return;
        ItemStack armor = get(wolf);
        if (armor == null) return;
        set(wolf, null);
        wolf.entityDropItem(armor, 0);
    }
}
