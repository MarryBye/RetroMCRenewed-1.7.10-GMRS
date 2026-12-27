package com.marrybye.retromcrenewed.modules.workstations.client.render;

import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.common.client.model.BlockModels;
import com.marrybye.retromcrenewed.modules.workstations.anvil.ItemRepairKit;

/** Repair kits are tool boxes in the hand and on the ground, and icons in slots. */
public class ItemRenderRepairKit implements IItemRenderer {

    @Override
    public boolean handleRenderType(ItemStack stack, ItemRenderType type) {
        return type == ItemRenderType.EQUIPPED || type == ItemRenderType.EQUIPPED_FIRST_PERSON
            || type == ItemRenderType.ENTITY;
    }

    @Override
    public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack stack, ItemRendererHelper helper) {
        // In the first person it is held upright like a block.
        return type == ItemRenderType.ENTITY
            || type == ItemRenderType.EQUIPPED_FIRST_PERSON && helper == ItemRendererHelper.EQUIPPED_BLOCK;
    }

    @Override
    public void renderItem(ItemRenderType type, ItemStack stack, Object... data) {
        GL11.glPushMatrix();
        if (type == ItemRenderType.ENTITY) {
            GL11.glScalef(0.7F, 0.7F, 0.7F);
            GL11.glTranslatef(-0.5F, -0.35F, -0.5F);
        } else if (type == ItemRenderType.EQUIPPED_FIRST_PERSON) {
            GL11.glTranslatef(0.5F, 0.3F, 0.5F);
            GL11.glRotatef(60.0F, 0.0F, 1.0F, 0.0F);
            GL11.glScalef(0.8F, 0.8F, 0.8F);
            GL11.glTranslatef(-0.5F, 0.0F, -0.5F);
        }
        BlockModels.get("repair_kit")
            .render(0, ((ItemRepairKit) stack.getItem()).getSheet(stack));
        GL11.glPopMatrix();
    }
}
