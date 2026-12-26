package com.marrybye.retromcrenewed.mixins.early.animals.client;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiScreenHorseInventory;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.marrybye.retromcrenewed.common.client.gui.Clip;
import com.marrybye.retromcrenewed.common.client.gui.slots.SlotOutline;
import com.marrybye.retromcrenewed.common.mount.MountChest;
import com.marrybye.retromcrenewed.modules.animals.AnimalItems;
import com.marrybye.retromcrenewed.modules.animals.entity.IBaggedHorse;

/** The slots of saddlebags, in the place that chests have on donkeys. */
@Mixin(GuiScreenHorseInventory.class)
public abstract class GuiScreenHorseInventoryMixin extends GuiContainer {

    @Shadow
    @Final
    private static ResourceLocation horseGuiTextures;
    @Shadow
    private EntityHorse field_147034_x;

    private GuiScreenHorseInventoryMixin(Container container) {
        super(container);
    }

    @Inject(
        method = "drawGuiContainerBackgroundLayer",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/inventory/GuiInventory;func_147046_a(IIIFFLnet/minecraft/entity/EntityLivingBase;)V"))
    private void animals$drawBags(float partialTicks, int mouseX, int mouseY, CallbackInfo ci) {
        MountChest bags = ((IBaggedHorse) this.field_147034_x).animals$getBags();
        if (bags == null) return;
        int x = (this.width - this.xSize) / 2;
        int y = (this.height - this.ySize) / 2;
        this.mc.getTextureManager()
            .bindTexture(horseGuiTextures);
        this.drawTexturedModalRect(x + 7, y + 53, 0, this.ySize + 54, 18, 18);
        if (bags.getSlots() > 0) this.drawTexturedModalRect(x + 79, y + 17, 0, this.ySize, 54, 54);
        else SlotOutline.draw(new ItemStack(AnimalItems.saddlebags), x + 8, y + 54);
    }

    /** InventoryScreen.extractEntityInInventoryFollowsMouse of 26.4 keeps the model inside of its frame. */
    @WrapOperation(
        method = "drawGuiContainerBackgroundLayer",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/inventory/GuiInventory;func_147046_a(IIIFFLnet/minecraft/entity/EntityLivingBase;)V"))
    private void animals$clipModel(int x, int y, int scale, float mouseX, float mouseY, EntityLivingBase entity,
        Operation<Void> original) {
        Clip.draw(
            this.guiLeft + 26,
            this.guiTop + 18,
            52,
            52,
            () -> original.call(x, y, scale, mouseX, mouseY, entity));
    }
}
