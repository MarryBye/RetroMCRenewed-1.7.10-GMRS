package com.marrybye.retromcrenewed.modules.spears;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.EnumEnchantmentType;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Vec3;

import com.marrybye.retromcrenewed.common.enchantment.EnchantmentIds;
import com.marrybye.retromcrenewed.modules.movement.IPlayerResizeable;

/** The enchantment lunge of 26.4: every stab pulls the player forwards and makes hungry. */
public final class Lunge extends Enchantment {

    private static final int WEIGHT = 5;
    private static final int MIN_FOOD = 7;
    private static final float EXHAUSTION = 4;
    private static final double IMPULSE = 0.458D;

    /** Null if no id is left. */
    private static Enchantment enchantment;

    private Lunge(int id) {
        super(id, WEIGHT, EnumEnchantmentType.weapon);
        this.setName("retromcrenewed.lunge");
    }

    static void init() {
        int id = EnchantmentIds.allocate(SpearsConfig.lungeId);
        if (id < 0) return;
        SpearsConfig.lungeId = id;
        SpearsConfig.FILE.save();
        enchantment = new Lunge(id);
        addToBookList(enchantment);
    }

    @Override
    public int getMaxLevel() {
        return 3;
    }

    @Override
    public int getMinEnchantability(int level) {
        return 5 + (level - 1) * 8;
    }

    @Override
    public int getMaxEnchantability(int level) {
        return 25 + (level - 1) * 8;
    }

    @Override
    public boolean canApply(ItemStack stack) {
        return ItemSpear.of(stack) != null;
    }

    @Override
    public boolean canApplyAtEnchantingTable(ItemStack stack) {
        return this.canApply(stack);
    }

    /** The level that works now, or 0. */
    private static int getLevel(EntityPlayer player, ItemStack stack) {
        if (enchantment == null || player.ridingEntity != null
            || player.isInWater()
            || player instanceof IPlayerResizeable body && body.isGliding()
            || !player.capabilities.isCreativeMode && player.getFoodStats()
                .getFoodLevel() < MIN_FOOD)
            return 0;
        return EnchantmentHelper.getEnchantmentLevel(enchantment.effectId, stack);
    }

    /** On the client, which moves its player by itself. */
    public static void pull(EntityPlayer player, ItemStack stack) {
        int level = getLevel(player, stack);
        Vec3 look = player.getLook(1);
        player.motionX += look.xCoord * IMPULSE * level;
        player.motionZ += look.zCoord * IMPULSE * level;
    }

    /** On the server. */
    static void pay(EntityPlayer player, ItemStack stack) {
        int level = getLevel(player, stack);
        if (level == 0) return;
        stack.damageItem(1, player);
        player.addExhaustion(EXHAUSTION * level);
        player.worldObj.playSoundAtEntity(player, "retromcrenewed:item.spear.lunge_" + Math.min(level, 3), 1, 1);
    }
}
