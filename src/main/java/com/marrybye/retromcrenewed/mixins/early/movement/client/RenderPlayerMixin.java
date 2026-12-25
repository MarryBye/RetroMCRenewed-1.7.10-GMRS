package com.marrybye.retromcrenewed.mixins.early.movement.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;

import org.lwjgl.opengl.GL11;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.common.util.MathHelperNew;
import com.marrybye.retromcrenewed.modules.movement.IPlayerResizeable;
import com.marrybye.retromcrenewed.modules.movement.Pose;
import com.marrybye.retromcrenewed.modules.movement.client.model.IModelBipedSwimming;
import com.marrybye.retromcrenewed.modules.movement.client.model.ModelSpinAttack;

@SuppressWarnings("unused")
@Mixin(RenderPlayer.class)
public abstract class RenderPlayerMixin extends RendererLivingEntity {

    @Unique
    private static final ResourceLocation aqua$riptideTexture = new ResourceLocation(
        "retromcrenewed:textures/entity/trident/trident_riptide.png");
    @Unique
    private final ModelSpinAttack aqua$spinAttackModel = new ModelSpinAttack();

    public RenderPlayerMixin(ModelBase modelBaseIn, float shadowSizeIn) {

        super(modelBaseIn, shadowSizeIn);
    }

    @Inject(method = "renderFirstPersonArm", at = @At("HEAD"))
    public void renderRightArm(EntityPlayer clientPlayer, CallbackInfo callbackInfo) {

        ModelBiped modelplayer = (ModelBiped) this.mainModel;
        ((IModelBipedSwimming) modelplayer).setSwimAnimation(0.0F);
    }

    /**
     * Minecraft 26.4 extracts {@code HumanoidRenderState.isCrouching} from {@code Entity#isCrouching()}, which is the
     * CROUCHING pose, not the sneak key state. Remote forced crouching under a low ceiling only has the synced pose,
     * so the old {@code isSneaking()} check left their model standing while the hitbox was already crouched.
     */
    @Redirect(
        method = "doRender",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/entity/AbstractClientPlayer;isSneaking()Z",
            ordinal = 0))
    private boolean aqua$isModelCrouching(AbstractClientPlayer player) {
        return ((IPlayerResizeable) player).getPose() == Pose.CROUCHING;
    }

    @Redirect(
        method = "doRender",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/entity/AbstractClientPlayer;isSneaking()Z",
            ordinal = 1))
    private boolean aqua$isCrouchingRenderOffset(AbstractClientPlayer player) {
        return ((IPlayerResizeable) player).getPose() == Pose.CROUCHING;
    }

    /**
     * Minecraft 26.4 AvatarRenderer#getRenderOffset lowers every crouching player model by {@code 2/16} of a block.
     * 1.7.10 only subtracts that offset for non-EntityPlayerSP players in RenderPlayer#doRender; add it to the local
     * player's yOffset read as well, so third person does not draw the crouched head inside the ceiling.
     */
    @Redirect(
        method = "doRender",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/client/entity/AbstractClientPlayer;yOffset:F",
            opcode = Opcodes.GETFIELD))
    private float aqua$crouchRenderYOffset(AbstractClientPlayer player) {
        float offset = player.yOffset;
        if (player instanceof EntityPlayerSP && ((IPlayerResizeable) player).getPose() == Pose.CROUCHING) {
            offset += 0.125F;
        }
        return offset;
    }

    @SuppressWarnings("ConstantConditions")
    @Inject(method = "rotateCorpse(Lnet/minecraft/client/entity/AbstractClientPlayer;FFF)V", at = @At("TAIL"))
    protected void applyRotations(AbstractClientPlayer entityLiving, float p_77043_2_, float rotationYaw,
        float partialTicks, CallbackInfo callbackInfo) {

        IPlayerResizeable resizeable = (IPlayerResizeable) entityLiving;
        float pitch = entityLiving.prevRotationPitch
            + (entityLiving.rotationPitch - entityLiving.prevRotationPitch) * partialTicks;
        if (resizeable.isSpinAttacking()) {
            // Exact Minecraft 26.4 AvatarRenderer.setupRotations for Riptide auto-spin attack:
            GL11.glRotatef(-90.0F - pitch, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef((entityLiving.ticksExisted + partialTicks) * -75.0F, 0.0F, 1.0F, 0.0F);
            return;
        }

        if (resizeable.isGliding()) {
            float ticks = resizeable.getGlidingTicks() + partialTicks;
            GL11.glRotatef(Math.min(ticks * ticks / 100, 1) * (-90 - pitch), 1, 0, 0);
            GL11.glRotatef(aqua$getGlidingTurn(entityLiving, partialTicks), 0, 1, 0);
            return;
        }

        float f = resizeable.getSwimAnimation(partialTicks);
        float f3 = entityLiving.isInWater() ? -90.0F - pitch : -90.0F;
        float f4 = MathHelperNew.lerp(f, 0.0F, f3);
        GL11.glRotatef(f4, 1.0F, 0.0F, 0.0F);

        if (f > 0.0F) {
            GL11.glTranslatef(0.0F, -1.0F * f, 0.3F * f);
        }
    }

    /** How far the look has turned away from the flight, in degrees. */
    @Unique
    private static float aqua$getGlidingTurn(AbstractClientPlayer player, float partialTicks) {
        Vec3 look = player.getLook(partialTicks);
        double x = player.posX - player.prevPosX;
        double z = player.posZ - player.prevPosZ;
        double lengths = Math.sqrt((x * x + z * z) * (look.xCoord * look.xCoord + look.zCoord * look.zCoord));
        if (lengths < 1.0E-5D) return 0;
        double dot = Math.min(1, Math.abs(x * look.xCoord + z * look.zCoord) / lengths);
        return (float) Math.toDegrees(Math.signum(x * look.zCoord - z * look.xCoord) * Math.acos(dot));
    }

    @Inject(method = "renderEquippedItems(Lnet/minecraft/client/entity/AbstractClientPlayer;F)V", at = @At("TAIL"))
    protected void aqua$renderRiptideVortex(AbstractClientPlayer player, float partialTicks, CallbackInfo ci) {
        if (!((IPlayerResizeable) player).isSpinAttacking()) return;
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(aqua$riptideTexture);
        GL11.glPushAttrib(
            GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT
                | GL11.GL_CURRENT_BIT
                | GL11.GL_DEPTH_BUFFER_BIT
                | GL11.GL_TEXTURE_BIT);
        GL11.glPushMatrix();
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.aqua$spinAttackModel.renderVortex(player.ticksExisted + partialTicks, 0.0625F);
        GL11.glPopMatrix();
        GL11.glPopAttrib();
        // Restore the player's skin texture for the layers rendered after renderEquippedItems.
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(player.getLocationSkin());
    }

}
