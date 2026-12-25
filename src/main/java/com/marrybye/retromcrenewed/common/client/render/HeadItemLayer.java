package com.marrybye.retromcrenewed.common.client.render;

import java.util.UUID;

import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.tileentity.TileEntitySkullRenderer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Items;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTUtil;

import org.lwjgl.opengl.GL11;

import com.mojang.authlib.GameProfile;

/** A block or a skull on a head as RenderBiped draws it, starting from the frame of the head. */
public final class HeadItemLayer {

    private HeadItemLayer() {}

    public static void draw(EntityLivingBase entity, ItemStack stack) {
        if (stack.getItem() instanceof ItemBlock) {
            if (HeldItemLayer.isBlock(stack)) {
                GL11.glTranslatef(0, -0.25F, 0);
                GL11.glRotatef(90, 0, 1, 0);
                GL11.glScalef(0.625F, -0.625F, -0.625F);
            }
            RenderManager.instance.itemRenderer.renderItem(entity, stack, 0);
        } else if (stack.getItem() == Items.skull) {
            GL11.glScalef(1.0625F, -1.0625F, -1.0625F);
            drawSkull(stack, -0.5F, 0, -0.5F, 180);
        }
    }

    public static void drawSkull(ItemStack stack, float x, float y, float z, float yaw) {
        // Nothing sets it before the first head of a world is drawn.
        if (TileEntitySkullRenderer.field_147536_b == null) return;
        TileEntitySkullRenderer.field_147536_b
            .func_152674_a(x, y, z, 1, yaw, stack.getItemDamage(), getOwner(stack.getTagCompound()));
    }

    private static GameProfile getOwner(NBTTagCompound tag) {
        if (tag == null) return null;
        if (tag.hasKey("SkullOwner", 10)) return NBTUtil.func_152459_a(tag.getCompoundTag("SkullOwner"));
        String name = tag.getString("SkullOwner");
        return name.isEmpty() ? null : new GameProfile((UUID) null, name);
    }
}
