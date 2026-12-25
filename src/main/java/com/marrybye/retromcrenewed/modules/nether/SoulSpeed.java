package com.marrybye.retromcrenewed.modules.nether;

import java.util.UUID;

import net.minecraft.block.Block;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.EnumEnchantmentType;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraftforge.event.entity.living.LivingEvent;

import com.marrybye.retromcrenewed.common.enchantment.EnchantmentIds;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** The enchantment soul_speed of 26.4. Only piglins and bastions have it. */
public final class SoulSpeed {

    private static final UUID MODIFIER = UUID.fromString("87f46a96-686f-4796-b035-22e16ee9e038");
    private static final double BASE = 0.0405D;
    private static final double STEP = 0.0105D;
    private static final float WEAR_CHANCE = 0.04F;
    private static final int BOOTS = 1;

    public static Enchantment enchantment;

    static void init() {
        int id = EnchantmentIds.allocate(NetherConfig.soulSpeedId);
        if (id < 0) return;
        NetherConfig.soulSpeedId = id;
        NetherConfig.FILE.save();
        enchantment = new Enchantment(id, 1, EnumEnchantmentType.armor_feet) {

            @Override
            public int getMaxLevel() {
                return 3;
            }

            /** A treasure: never from the enchanting table. */
            @Override
            public boolean canApplyAtEnchantingTable(ItemStack stack) {
                return false;
            }

            @Override
            public boolean isAllowedOnBooks() {
                return false;
            }
        }.setName("retromcrenewed.soul_speed");
    }

    public static boolean isSoul(Block block) {
        return block == Blocks.soul_sand || block == NetherBlocks.soulSoil;
    }

    public static int getLevel(EntityLivingBase entity) {
        ItemStack boots = entity.getEquipmentInSlot(BOOTS);
        return enchantment == null || boots == null ? 0
            : EnchantmentHelper.getEnchantmentLevel(enchantment.effectId, boots);
    }

    @SubscribeEvent
    public void onUpdate(LivingEvent.LivingUpdateEvent event) {
        EntityLivingBase entity = event.entityLiving;
        IAttributeInstance speed = entity.getEntityAttribute(SharedMonsterAttributes.movementSpeed);
        if (enchantment == null || speed == null) return;
        int level = getLevel(entity);
        AttributeModifier old = speed.getModifier(MODIFIER);
        if (level == 0 && old == null) return;
        boolean flies = entity instanceof EntityPlayer player && player.capabilities.isFlying;
        boolean onSoul = level > 0 && !flies
            && entity.ridingEntity == null
            && isSoul(
                entity.worldObj.getBlock(
                    MathHelper.floor_double(entity.posX),
                    MathHelper.floor_double(entity.boundingBox.minY - 0.2D),
                    MathHelper.floor_double(entity.posZ)));
        // In the air it lasts until the next ground.
        if (!onSoul && old != null && !entity.onGround && level > 0) return;
        double amount = BASE + STEP * (level - 1);
        if (onSoul && old != null && old.getAmount() == amount) {
            this.wear(entity);
            return;
        }
        if (old != null) speed.removeModifier(old);
        if (onSoul) speed.applyModifier(new AttributeModifier(MODIFIER, "Soul speed boost", amount, 0).setSaved(false));
    }

    /** Each new block may cost a point of durability. */
    private void wear(EntityLivingBase entity) {
        boolean sameBlock = MathHelper.floor_double(entity.posX) == MathHelper.floor_double(entity.prevPosX)
            && MathHelper.floor_double(entity.posZ) == MathHelper.floor_double(entity.prevPosZ);
        if (entity.worldObj.isRemote || sameBlock
            || entity.getRNG()
                .nextFloat() >= WEAR_CHANCE)
            return;
        ItemStack boots = entity.getEquipmentInSlot(BOOTS);
        boots.damageItem(1, entity);
        if (boots.stackSize <= 0) entity.setCurrentItemOrArmor(entity instanceof EntityPlayer ? 0 : BOOTS, null);
    }
}
