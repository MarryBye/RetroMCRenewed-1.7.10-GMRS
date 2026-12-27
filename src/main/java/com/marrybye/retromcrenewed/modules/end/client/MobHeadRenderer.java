package com.marrybye.retromcrenewed.modules.end.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.common.util.ForgeDirection;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import com.marrybye.retromcrenewed.common.client.render.HeadItemLayer;
import com.marrybye.retromcrenewed.common.client.render.HeldItemTransforms;
import com.marrybye.retromcrenewed.modules.end.block.BlockMobHead;
import com.marrybye.retromcrenewed.modules.end.item.ItemMobHead;
import com.marrybye.retromcrenewed.modules.end.tile.TileEntityMobHead;

/** SkullBlockRenderer of 26.4: the new heads as a block and on a head, and all heads as items. */
public final class MobHeadRenderer extends TileEntitySpecialRenderer implements IItemRenderer {

    public interface IHeadModel {

        void render(float animation, float pixel);
    }

    private static final ResourceLocation DRAGON = new ResourceLocation("textures/entity/enderdragon/dragon.png");
    private static final ResourceLocation PIGLIN = new ResourceLocation(
        "retromcrenewed:textures/entity/piglin/piglin.png");
    private static final float PIXEL = 0.0625F;
    private static final float WORN_SCALE = 1.1875F;
    private static final int HELMET = 4;

    private final ModelDragonHead dragon = new ModelDragonHead();
    private static IHeadModel piglin;

    /** The module of the piglins has their model. */
    public static void setPiglin(IHeadModel model) {
        piglin = model;
    }

    @Override
    public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {
        TileEntityMobHead head = (TileEntityMobHead) tile;
        if (!(head.getBlockType() instanceof BlockMobHead block)) return;
        int meta = head.getBlockMetadata();
        GL11.glPushMatrix();
        GL11.glTranslated(x + 0.5D, y, z + 0.5D);
        if (BlockMobHead.isOnGround(meta)) {
            GL11.glRotatef(-head.getRotation() * 22.5F, 0, 1, 0);
        } else {
            ForgeDirection side = ForgeDirection.getOrientation(meta);
            GL11.glTranslatef(-side.offsetX * 0.25F, 0.25F, -side.offsetZ * 0.25F);
            GL11.glRotatef(getWallAngle(side), 0, 1, 0);
        }
        GL11.glScalef(-1, -1, 1);
        this.draw(block, head.getAnimation(partialTicks));
        GL11.glPopMatrix();
    }

    private static float getWallAngle(ForgeDirection side) {
        return switch (side) {
            case SOUTH -> 180;
            case WEST -> 90;
            case EAST -> -90;
            default -> 0;
        };
    }

    /** As a head on a mob: y points down and the face to -z. */
    private void draw(BlockMobHead block, float animation) {
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(block.piglin ? PIGLIN : DRAGON);
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT);
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glColor4f(1, 1, 1, 1);
        if (block.piglin) piglin.render(animation, PIXEL);
        else this.dragon.render(animation, PIXEL);
        GL11.glPopAttrib();
    }

    @Override
    public boolean handleRenderType(ItemStack item, ItemRenderType type) {
        return type != ItemRenderType.FIRST_PERSON_MAP;
    }

    @Override
    public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
        return type == ItemRenderType.ENTITY
            && (helper == ItemRendererHelper.ENTITY_BOBBING || helper == ItemRendererHelper.ENTITY_ROTATION);
    }

    @Override
    public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
        GL11.glPushMatrix();
        if (!(item.getItem() instanceof ItemMobHead head)) {
            applyDisplay(type, false);
            drawSkull(item);
            GL11.glPopMatrix();
            if (type == ItemRenderType.INVENTORY) GL11.glEnable(GL11.GL_BLEND);
            return;
        }
        BlockMobHead block = (BlockMobHead) head.field_150939_a;
        if (type == ItemRenderType.EQUIPPED && data[1] instanceof EntityLivingBase wearer
            && wearer.getEquipmentInSlot(HELMET) == item) {
            HeldItemTransforms.undoForgePlacement();
            GL11.glScalef(WORN_SCALE, WORN_SCALE, WORN_SCALE);
            this.draw(block, wearer.limbSwing);
        } else {
            applyDisplay(type, !block.piglin);
            GL11.glTranslatef(0, -0.5F, 0);
            GL11.glScalef(1, -1, -1);
            this.draw(block, 0);
        }
        GL11.glPopMatrix();
        if (type == ItemRenderType.INVENTORY) GL11.glEnable(GL11.GL_BLEND);
    }

    /** The five heads that 1.7.10 has. */
    private static void drawSkull(ItemStack item) {
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT);
        GL11.glColor4f(1, 1, 1, 1);
        HeadItemLayer.drawSkull(item, -0.5F, -0.5F, -0.5F, 180);
        GL11.glPopAttrib();
    }

    /** The displays of template_skull and dragon_head. */
    private static void applyDisplay(ItemRenderType type, boolean dragon) {
        switch (type) {
            case INVENTORY:
                GL11.glEnable(GL11.GL_DEPTH_TEST);
                GL11.glTranslatef(8, 8, 16);
                GL11.glScalef(16, -16, 16);
                if (dragon) HeldItemTransforms.applyDisplay(30, 45, 0, -2, 2, 0, 0.6F);
                else HeldItemTransforms.applyDisplay(30, 45, 0, 0, 3, 0, 1);
                break;
            case EQUIPPED:
                HeldItemTransforms.undoThirdPerson();
                HeldItemTransforms.moveToHand();
                if (dragon) HeldItemTransforms.applyDisplay(0, 180, 0, 0, -1, 2, 0.5F);
                else HeldItemTransforms.applyDisplay(45, 45, 0, 0, 3, 0, 0.5F);
                break;
            case EQUIPPED_FIRST_PERSON:
                HeldItemTransforms.undoFirstPerson();
                break;
            default:
                HeldItemTransforms.applyDisplay(0, 0, 0, 0, 3, 0, 0.5F);
                break;
        }
    }
}
