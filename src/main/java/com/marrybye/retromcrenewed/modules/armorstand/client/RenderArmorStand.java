package com.marrybye.retromcrenewed.modules.armorstand.client;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.entity.RenderBiped;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.ForgeHooksClient;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.client.render.HandMirror;
import com.marrybye.retromcrenewed.common.client.render.HeadItemLayer;
import com.marrybye.retromcrenewed.common.client.render.HeldItemLayer;
import com.marrybye.retromcrenewed.modules.armorstand.EntityArmorStand;

/** ArmorStandRenderer of 26.4 with the armour of RenderBiped, which 1.7.10 has only for mobs with an AI. */
public class RenderArmorStand extends RendererLivingEntity {

    private static final ResourceLocation TEXTURE = new ResourceLocation(
        RetroMCRenewed.MODID,
        "textures/entity/armorstand/armorstand.png");
    private static final int LEGGINGS = 2;
    private static final float WOBBLE_TICKS = 5;

    private final ModelBiped stand = (ModelBiped) this.mainModel;
    private final ModelBiped armor = new ModelStandArmor(1);
    private final ModelBiped leggings = new ModelStandArmor(0.5F);

    public RenderArmorStand() {
        super(new ModelArmorStand(), 0);
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return TEXTURE;
    }

    @Override
    protected void rotateCorpse(EntityLivingBase entity, float age, float yaw, float partialTicks) {
        GL11.glRotatef(180 - yaw, 0, 1, 0);
        float wobble = entity.worldObj.getTotalWorldTime() - ((EntityArmorStand) entity).lastHit + partialTicks;
        if (wobble < WOBBLE_TICKS) GL11.glRotatef(MathHelper.sin(wobble / 1.5F * (float) Math.PI) * 3, 0, 1, 0);
    }

    @Override
    protected boolean func_110813_b(EntityLivingBase entity) {
        return ((EntityArmorStand) entity).isCustomNameVisible();
    }

    @Override
    protected int shouldRenderPass(EntityLivingBase entity, int pass, float partialTicks) {
        ItemStack stack = pass < 4 ? entity.getEquipmentInSlot(4 - pass) : null;
        if (stack == null || !(stack.getItem() instanceof ItemArmor item)) return -1;
        this.bindTexture(RenderBiped.getArmorResource(entity, stack, pass, null));
        ModelBiped model = ForgeHooksClient
            .getArmorModel(entity, stack, pass, show(pass == LEGGINGS ? this.leggings : this.armor, pass));
        this.setRenderPassModel(model);
        model.isChild = entity.isChild();
        int color = item.getColor(stack);
        if (color == -1) {
            GL11.glColor3f(1, 1, 1);
            return stack.isItemEnchanted() ? 15 : 1;
        }
        GL11.glColor3f((color >> 16 & 255) / 255F, (color >> 8 & 255) / 255F, (color & 255) / 255F);
        return stack.isItemEnchanted() ? 31 : 16;
    }

    private static ModelBiped show(ModelBiped model, int pass) {
        model.bipedHead.showModel = pass == 0;
        model.bipedHeadwear.showModel = pass == 0;
        model.bipedBody.showModel = pass == 1 || pass == LEGGINGS;
        model.bipedRightArm.showModel = pass == 1;
        model.bipedLeftArm.showModel = pass == 1;
        model.bipedRightLeg.showModel = pass >= LEGGINGS;
        model.bipedLeftLeg.showModel = pass >= LEGGINGS;
        return model;
    }

    /** The second layer of dyed armour. */
    @Override
    protected void func_82408_c(EntityLivingBase entity, int pass, float partialTicks) {
        ItemStack stack = entity.getEquipmentInSlot(4 - pass);
        if (stack != null) this.bindTexture(RenderBiped.getArmorResource(entity, stack, pass, "overlay"));
        GL11.glColor3f(1, 1, 1);
    }

    @Override
    protected void renderEquippedItems(EntityLivingBase entity, float partialTicks) {
        GL11.glColor3f(1, 1, 1);
        super.renderEquippedItems(entity, partialTicks);
        ItemStack head = entity.getEquipmentInSlot(4);
        if (head != null) {
            GL11.glPushMatrix();
            if (this.stand.isChild) {
                GL11.glScalef(0.75F, 0.75F, 0.75F);
                GL11.glTranslatef(0, 1, 0);
            }
            this.stand.bipedHead.postRender(0.0625F);
            HeadItemLayer.draw(entity, head);
            GL11.glPopMatrix();
        }
        this.drawHand(entity, entity.getHeldItem(), this.stand.bipedRightArm, false);
        this.drawHand(entity, ((EntityArmorStand) entity).getOffhandItem(), this.stand.bipedLeftArm, true);
    }

    private void drawHand(EntityLivingBase entity, ItemStack stack, ModelRenderer arm, boolean left) {
        if (stack == null) return;
        GL11.glPushMatrix();
        if (this.stand.isChild) {
            GL11.glScalef(0.5F, 0.5F, 0.5F);
            GL11.glTranslatef(0, 1.5F, 0);
        }
        boolean visible = arm.showModel;
        // Nothing is moved for a hidden arm.
        arm.showModel = true;
        arm.postRender(0.0625F);
        arm.showModel = visible;
        if (left) HandMirror.begin();
        HeldItemLayer.draw(entity, stack, false);
        if (left) HandMirror.end();
        GL11.glPopMatrix();
    }
}
