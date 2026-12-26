package com.marrybye.retromcrenewed.mixins.early.offhand.client;

import java.util.List;

import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.client.multiplayer.PlayerControllerMP;
import net.minecraft.client.renderer.InventoryEffectRenderer;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.marrybye.retromcrenewed.common.client.gui.Clip;
import com.marrybye.retromcrenewed.common.entity.Offhand;

/** The inventory of CreativeModeInventoryScreen in 26.4. */
@Mixin(GuiContainerCreative.class)
public abstract class GuiContainerCreativeMixin extends InventoryEffectRenderer {

    @Unique
    private static final ResourceLocation offhand$TEXTURE = new ResourceLocation(
        "retromcrenewed",
        "textures/gui/container/creative_inventory/tab_inventory.png");

    @Shadow
    private static InventoryBasic field_147060_v;
    @Shadow
    private static int selectedTabIndex;

    private GuiContainerCreativeMixin(Container container) {
        super(container);
    }

    @Unique
    private static boolean offhand$isInventory() {
        return selectedTabIndex == CreativeTabs.tabInventory.getTabIndex();
    }

    @ModifyArg(
        method = "drawGuiContainerBackgroundLayer",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/texture/TextureManager;bindTexture(Lnet/minecraft/util/ResourceLocation;)V"))
    private ResourceLocation offhand$getTexture(ResourceLocation texture) {
        return offhand$isInventory() && texture.getResourcePath()
            .endsWith("/tab_inventory.png") ? offhand$TEXTURE : texture;
    }

    @ModifyExpressionValue(
        method = "drawGuiContainerBackgroundLayer",
        at = @At(value = "CONSTANT", args = "intValue=43"))
    private int offhand$movePlayer(int x) {
        return 89;
    }

    @Inject(method = "setCurrentCreativeTab", at = @At("RETURN"))
    private void offhand$placeSlots(CreativeTabs tab, CallbackInfo ci) {
        if (tab != CreativeTabs.tabInventory) return;
        List<Slot> slots = this.inventorySlots.inventorySlots;
        for (int i = 5; i < 9; i++) slots.get(i).xDisplayPosition += 45;
        Slot offhand = slots.get(Offhand.SCREEN_SLOT);
        offhand.xDisplayPosition = 35;
        offhand.yDisplayPosition = 20;
    }

    @Inject(method = "handleMouseClick", at = @At("HEAD"), cancellable = true)
    private void offhand$exchange(Slot slot, int slotId, int button, int type, CallbackInfo ci) {
        if (type != 2 || button != Offhand.EXCHANGE_BUTTON || slot == null || offhand$isInventory()) return;
        ci.cancel();
        PlayerControllerMP controller = this.mc.playerController;
        if (slot.inventory == field_147060_v) {
            if (!slot.getHasStack()) return;
            ItemStack stack = slot.getStack()
                .copy();
            stack.stackSize = stack.getMaxStackSize();
            Offhand.setItem(this.mc.thePlayer, stack);
        } else {
            this.inventorySlots.slotClick(slot.slotNumber, button, type, this.mc.thePlayer);
            controller
                .sendSlotPacket(slot.getStack(), slot.slotNumber - this.inventorySlots.inventorySlots.size() + 45);
        }
        controller.sendSlotPacket(Offhand.getItem(this.mc.thePlayer), Offhand.SCREEN_SLOT);
    }

    /** InventoryScreen.extractEntityInInventoryFollowsMouse of 26.4 keeps the model inside of its frame. */
    @WrapOperation(
        method = "drawGuiContainerBackgroundLayer",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/inventory/GuiInventory;func_147046_a(IIIFFLnet/minecraft/entity/EntityLivingBase;)V"))
    private void offhand$clipModel(int x, int y, int scale, float mouseX, float mouseY, EntityLivingBase entity,
        Operation<Void> original) {
        Clip.draw(this.guiLeft + 73, this.guiTop + 6, 32, 43, () -> original.call(x, y, scale, mouseX, mouseY, entity));
    }
}
