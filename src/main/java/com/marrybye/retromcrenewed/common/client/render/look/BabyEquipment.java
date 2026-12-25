package com.marrybye.retromcrenewed.common.client.render.look;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.client.renderer.entity.RenderBiped;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.common.client.model.BabyHumanoidModel;
import com.marrybye.retromcrenewed.common.client.render.HeldItemLayer;
import com.marrybye.retromcrenewed.common.client.render.layer.TextureLayer;

/** Armour and items of children of zombies. 26.4 has own models and textures of armour for them. */
public final class BabyEquipment {

    private static final String[] MODELS = { "helmet", "chestplate", "leggings", "boots" };
    /** The names of the vanilla textures and of ours, with those of 26.4. */
    private static final Map<String, String> MATERIALS = new HashMap<>();
    private static final Map<String, ResourceLocation> TEXTURES = new HashMap<>();
    private static final float PIXEL = 0.0625F;

    static {
        for (String name : new String[] { "leather", "chainmail", "iron", "gold", "diamond" }) {
            MATERIALS.put("minecraft:textures/models/armor/" + name, name);
        }
        for (String name : new String[] { "copper", "netherite", "turtle_scute" }) {
            MATERIALS.put("retromcrenewed:textures/models/armor/" + name, name);
        }
    }

    private BabyEquipment() {}

    /**
     * Whether there is a texture for children of everything that the mob wears. Armour of other mods only fits the old
     * model,
     * so a mob that wears some keeps it.
     */
    public static boolean canShow(EntityLivingBase entity) {
        for (int slot = 0; slot < 4; slot++) {
            ItemStack stack = getArmor(entity, slot);
            if (stack != null && getMaterial(entity, stack, slot) == null) return false;
        }
        return true;
    }

    /** @param models the first part of the names of the armour models, for example {@code zombie_baby} */
    public static <E extends EntityLivingBase> MobLook<E> add(MobLook<E> look, String models) {
        for (int slot : new int[] { 1, 2, 3, 0 }) {
            BabyHumanoidModel model = new BabyHumanoidModel(models + "_" + MODELS[slot]);
            look.add(
                TextureLayer.<E>of(entity -> getTexture(entity, slot, ""))
                    .model(model)
                    .tint(entity -> getColor(entity, slot))
                    .glint(entity -> getArmor(entity, slot).isItemEnchanted()));
            look.add(
                TextureLayer.<E>of(entity -> hasOverlay(entity, slot) ? getTexture(entity, slot, "_overlay") : null)
                    .model(model));
        }
        return look.equipment(entity -> renderHeld(entity, (BabyHumanoidModel) look.getModel()));
    }

    private static ItemStack getArmor(EntityLivingBase entity, int slot) {
        return entity.getEquipmentInSlot(4 - slot);
    }

    /** Only leather has one. */
    private static boolean hasOverlay(EntityLivingBase entity, int slot) {
        return getArmor(entity, slot) != null && getColor(entity, slot) != 0xFFFFFF;
    }

    private static int getColor(EntityLivingBase entity, int slot) {
        ItemStack stack = getArmor(entity, slot);
        int color = ((ItemArmor) stack.getItem()).getColor(stack);
        return color == -1 ? 0xFFFFFF : color;
    }

    private static ResourceLocation getTexture(EntityLivingBase entity, int slot, String suffix) {
        ItemStack stack = getArmor(entity, slot);
        String material = stack == null ? null : getMaterial(entity, stack, slot);
        return material == null ? null
            : TEXTURES.computeIfAbsent(
                material + suffix,
                name -> new ResourceLocation(
                    "retromcrenewed:textures/entity/equipment/humanoid_baby/" + name + ".png"));
    }

    private static String getMaterial(EntityLivingBase entity, ItemStack stack, int slot) {
        if (!(stack.getItem() instanceof ItemArmor)) return null;
        String texture = RenderBiped.getArmorResource(entity, stack, slot, null)
            .toString();
        int layer = texture.lastIndexOf("_layer_");
        return layer < 0 ? null : MATERIALS.get(texture.substring(0, layer));
    }

    /**
     * {@code ItemInHandLayer}: the item of a child lies closer to the hand. The difference to a grown mob is turned
     * into the frame
     * of the arm.
     */
    private static void renderHeld(EntityLivingBase entity, BabyHumanoidModel model) {
        ItemStack stack = entity.getHeldItem();
        if (stack == null) return;
        GL11.glPushMatrix();
        model.rightArm.postRender(PIXEL);
        GL11.glTranslatef(PIXEL, -5.5F * PIXEL, PIXEL);
        HeldItemLayer.draw(entity, stack, false);
        GL11.glPopMatrix();
    }
}
