package com.marrybye.retromcrenewed.modules.trims.client;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.common.compat.OtherMod;
import com.marrybye.retromcrenewed.modules.trims.ArmorTrim;

/**
 * Draws trims over worn armour. Every renderer asks for the texture of a piece just before it is drawn, so this also
 * works for those of other mods, and for armour that only looks like something else.
 */
public final class TrimRenderer {

    private static final int LEGGINGS = 2;

    /** Angelica draws enchanted armour later than the game does, which would cover the trim. */
    private static final boolean DRAWN_LATER = OtherMod.ANGELICA.isLoaded();

    /** The trim of the piece that is about to be drawn, or null. */
    private static ResourceLocation next;
    private static boolean enchanted;

    private TrimRenderer() {}

    /** The renderer has asked for the texture of a piece of armour. */
    public static void onArmor(Entity wearer, ItemStack stack, int slot, ResourceLocation armorTexture) {
        next = null;
        ArmorTrim trim = ArmorTrim.of(stack);
        if (trim == null || !(wearer instanceof EntityLivingBase living)) return;
        ItemArmor armor = (ItemArmor) stack.getItem();
        // The patterns only fit the armour of the game.
        if (armor.getArmorModel(living, stack, slot) != null) return;
        enchanted = stack.isItemEnchanted();
        next = TrimTextures
            .get(trim, slot == LEGGINGS, trim.material.isDarkerOn(armor.getArmorMaterial()), armorTexture);
    }

    /** The renderer starts with the next layer. */
    public static void reset() {
        next = null;
    }

    /** @param model draws the armour once more */
    public static void draw(Runnable model) {
        ResourceLocation texture = next;
        next = null;
        if (texture == null) return;
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(texture);
        GL11.glColor4f(1, 1, 1, 1);
        boolean raised = DRAWN_LATER && enchanted;
        if (raised) {
            GL11.glEnable(GL11.GL_POLYGON_OFFSET_FILL);
            GL11.glPolygonOffset(-1, -10);
        }
        model.run();
        if (raised) {
            GL11.glPolygonOffset(0, 0);
            GL11.glDisable(GL11.GL_POLYGON_OFFSET_FILL);
        }
    }
}
