package com.marrybye.retromcrenewed.mixins.early.combat.client;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.multiplayer.PlayerControllerMP;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.api.combat.ICombatPlayer;
import com.marrybye.retromcrenewed.modules.combat.CombatConfig;
import com.marrybye.retromcrenewed.modules.combat.IPiercingWeapon;
import com.marrybye.retromcrenewed.modules.combat.SwingThroughGrassHelper;
import com.marrybye.retromcrenewed.modules.combat.client.ClientMiningHandler;
import com.marrybye.retromcrenewed.modules.combat.network.CombatNetwork;
import com.marrybye.retromcrenewed.modules.combat.network.PacketResetCooldown;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
@Mixin(Minecraft.class)
public abstract class MixinMinecraft {

    @Shadow
    public EntityClientPlayerMP thePlayer;

    @Shadow
    public MovingObjectPosition objectMouseOver;

    @Shadow
    public WorldClient theWorld;

    @Shadow
    public PlayerControllerMP playerController;

    @Shadow
    private int leftClickCounter;

    @Shadow
    public net.minecraft.util.Timer timer;

    /** Piercing weapons do not mine. */
    @ModifyVariable(method = "func_147115_a", at = @At("HEAD"), argsOnly = true)
    private boolean combat$mine(boolean leftClick) {
        ItemStack held = this.thePlayer == null ? null : this.thePlayer.getHeldItem();
        return leftClick && !(held != null && held.getItem() instanceof IPiercingWeapon);
    }

    @Inject(method = "func_147116_af", at = @At("HEAD"), cancellable = true)
    private void combat$onLeftClick(CallbackInfo ci) {
        ItemStack held = this.thePlayer == null ? null : this.thePlayer.getHeldItem();
        if (held != null && held.getItem() instanceof IPiercingWeapon weapon) {
            weapon.onLeftClick(this.thePlayer);
            ci.cancel();
            return;
        }
        if (CombatConfig.enableSwingThroughGrass && this.leftClickCounter <= 0
            && this.thePlayer != null
            && this.theWorld != null
            && this.playerController != null
            && this.objectMouseOver != null
            && this.objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
            MovingObjectPosition mop = this.objectMouseOver;
            Block block = this.theWorld.getBlock(mop.blockX, mop.blockY, mop.blockZ);
            if (SwingThroughGrassHelper.isPassableForSwing(this.theWorld, mop.blockX, mop.blockY, mop.blockZ, block)) {
                double reach = this.playerController.extendedReach() ? 6.0D : 3.0D;
                float partialTicks = this.timer != null ? this.timer.renderPartialTicks : 1.0F;
                Entity target = SwingThroughGrassHelper.findEntityThroughGrass(this.thePlayer, reach, partialTicks);
                if (target != null) {
                    this.thePlayer.swingItem();
                    this.playerController.attackEntity(this.thePlayer, target);
                    ci.cancel();
                    return;
                }
            }
        }

        if (!CombatConfig.enableAttackCooldown || this.thePlayer == null
            || !(this.thePlayer instanceof ICombatPlayer)) {
            return;
        }

        if (this.objectMouseOver != null
            && this.objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.ENTITY) {
            // Cooldown is evaluated during attackTargetEntityWithCurrentItem and reset after the hit.
            return;
        }

        if (this.objectMouseOver != null
            && this.objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
            ClientMiningHandler.onBlockInteracted();
            return;
        }

        // Only reset cooldown on missed swing (air) if air swing cooldown is enabled,
        // and only if the player didn't recently interact with or destroy a block (e.g. clearing foliage/grass).
        if (this.objectMouseOver == null
            || this.objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.MISS) {
            if (CombatConfig.enableAirSwingCooldown && !ClientMiningHandler.isRecentlyInteractedWithBlock()) {
                ((ICombatPlayer) this.thePlayer).resetAttackCooldown();
                CombatNetwork.INSTANCE.sendToServer(new PacketResetCooldown());
            }
        }
    }
}
