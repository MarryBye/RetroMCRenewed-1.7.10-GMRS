package com.marrybye.retromcrenewed.mixins.early.common.client;

import java.awt.Rectangle;
import java.util.Collections;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import org.lwjgl.input.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.marrybye.retromcrenewed.common.client.gui.DrawnAreas;
import com.marrybye.retromcrenewed.common.client.gui.SelfDrawnScreens;
import com.marrybye.retromcrenewed.common.client.gui.slots.InventoryTabs;
import com.marrybye.retromcrenewed.common.client.gui.slots.SlotDrop;
import com.marrybye.retromcrenewed.common.client.gui.slots.SlotPanels;
import com.marrybye.retromcrenewed.common.client.gui.slots.StowKey;

/** The panels of {@link SlotPanels}. */
@Mixin(GuiContainer.class)
public abstract class GuiContainerMixin extends GuiScreen implements SlotPanels.Screen {

    @Shadow
    protected int guiLeft;
    @Shadow
    protected int guiTop;
    @Shadow
    protected int xSize;
    @Shadow
    protected int ySize;

    /** The panel has done something with the click of this button, so its release does nothing either. */
    @Unique
    private int common$clicked = -1;

    @Shadow
    private void func_146977_a(Slot slot) {}

    @Shadow
    private Slot getSlotAtPosition(int x, int y) {
        throw new AssertionError();
    }

    @Override
    public void common$drawSlot(Slot slot) {
        func_146977_a(slot);
    }

    @Override
    public void common$drawItemTooltip(ItemStack stack, int x, int y) {
        renderToolTip(stack, x, y);
    }

    @Override
    public void common$drawTextTooltip(String text, int x, int y) {
        drawHoveringText(Collections.singletonList(text), x, y, Minecraft.getMinecraft().fontRenderer);
    }

    @Override
    public int common$getLeft() {
        return this.guiLeft;
    }

    @Override
    public int common$getTop() {
        return this.guiTop;
    }

    @Override
    public int common$getWidth() {
        return this.xSize;
    }

    @Unique
    private GuiContainer common$self() {
        return (GuiContainer) (Object) this;
    }

    @Inject(method = "drawScreen", at = @At("HEAD"))
    private void common$updatePanels(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        SelfDrawnScreens.onOrdinaryDrawing();
        InventoryTabs.update(common$self());
        SlotPanels.update(common$self(), mouseX - this.guiLeft, mouseY - this.guiTop);
    }

    /** For everything of the screen that sticks out of its window, see {@link DrawnAreas}. */
    @WrapOperation(
        method = "drawScreen",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/inventory/GuiContainer;drawGuiContainerBackgroundLayer(FII)V"))
    private void common$recordBackground(GuiContainer gui, float partialTicks, int mouseX, int mouseY,
        Operation<Void> original) {
        DrawnAreas.record(gui, common$getWindow(), () -> original.call(gui, partialTicks, mouseX, mouseY));
    }

    @WrapOperation(
        method = "drawScreen",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/inventory/GuiContainer;drawGuiContainerForegroundLayer(II)V"))
    private void common$recordForeground(GuiContainer gui, int mouseX, int mouseY, Operation<Void> original) {
        DrawnAreas.record(gui, common$getWindow(), () -> original.call(gui, mouseX, mouseY));
    }

    @Override
    public Rectangle common$getWindow() {
        return new Rectangle(this.guiLeft, this.guiTop, this.xSize, this.ySize);
    }

    @Inject(method = "isMouseOverSlot", at = @At("HEAD"), cancellable = true)
    private void common$isOver(Slot slot, int mouseX, int mouseY, CallbackInfoReturnable<Boolean> cir) {
        int x = mouseX - this.guiLeft;
        int y = mouseY - this.guiTop;
        if (InventoryTabs.hides(common$self(), slot)) {
            cir.setReturnValue(false);
            return;
        }
        if (SlotPanels.covers(common$self(), x, y)) cir.setReturnValue(SlotPanels.isOver(slot, x, y));
    }

    @Inject(method = "func_146977_a", at = @At("HEAD"), cancellable = true)
    private void common$delay(Slot slot, CallbackInfo ci) {
        if (InventoryTabs.hides(common$self(), slot) || SlotPanels.delays(common$self(), slot)) ci.cancel();
    }

    /** After the lists of Not Enough Items, which it draws right behind the foreground. */
    @Inject(
        method = "drawScreen",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/client/Minecraft;thePlayer:Lnet/minecraft/client/entity/EntityClientPlayerMP;",
            ordinal = 0))
    private void common$drawPanels(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        int x = mouseX - this.guiLeft;
        int y = mouseY - this.guiTop;
        InventoryTabs.draw(common$self(), x, y);
        SlotPanels.draw(common$self(), x, y);
    }

    @ModifyArg(
        method = "drawScreen",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/inventory/GuiContainer;renderToolTip(Lnet/minecraft/item/ItemStack;II)V"),
        index = 2)
    private int common$moveTooltip(int mouseY) {
        return SlotPanels.getTooltipY(common$self(), mouseY);
    }

    @Inject(method = "drawScreen", at = @At("RETURN"))
    private void common$drawPanelTooltip(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        int x = mouseX - this.guiLeft;
        int y = mouseY - this.guiTop;
        SlotPanels.drawTooltip(common$self(), x, y);
        InventoryTabs.drawTooltip(common$self(), x, y);
        DrawnAreas.finish(common$self());
    }

    /** After the text fields of other modules, which take the letters at the beginning. */
    @Inject(
        method = "keyTyped",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/inventory/GuiContainer;checkHotbarKeys(I)Z"),
        cancellable = true)
    private void common$drop(char typed, int key, CallbackInfo ci) {
        if (SlotDrop.onKey(common$self(), key)) ci.cancel();
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void common$click(int mouseX, int mouseY, int button, CallbackInfo ci) {
        this.common$clicked = -1;
        int x = mouseX - this.guiLeft;
        int y = mouseY - this.guiTop;
        if (!SlotPanels.click(common$self(), x, y, button) && !InventoryTabs.click(common$self(), x, y, button)
            && !common$moveToStorage(getSlotAtPosition(mouseX, mouseY), button)) {
            return;
        }
        this.common$clicked = button;
        ci.cancel();
    }

    @Inject(method = "mouseClickMove", at = @At("HEAD"), cancellable = true)
    private void common$drag(int mouseX, int mouseY, int button, long time, CallbackInfo ci) {
        if (button == 0 && InventoryTabs.drag(common$self(), mouseY - this.guiTop)) {
            ci.cancel();
        }
    }

    @Inject(method = "mouseMovedOrUp", at = @At("HEAD"), cancellable = true)
    private void common$release(int mouseX, int mouseY, int button, CallbackInfo ci) {
        if (button == 0) InventoryTabs.release();
        if (button < 0 || button != this.common$clicked) return;
        this.common$clicked = -1;
        ci.cancel();
    }

    @Unique
    private boolean common$moveToStorage(Slot slot, int button) {
        if (slot == null || button > 1 || this.mc.thePlayer.inventory.getItemStack() != null) return false;
        return StowKey.isHeld() && InventoryTabs.stow(common$self(), slot)
            || button == 0 && isShiftKeyDown() && InventoryTabs.quickMove(common$self(), slot);
    }

    /** Mouse Tweaks and other mods move items with this. */
    @Inject(method = "handleMouseClick", at = @At("HEAD"), cancellable = true)
    private void common$quickMove(Slot slot, int slotId, int button, int mode, CallbackInfo ci) {
        if (mode == 1 && InventoryTabs.quickMove(common$self(), slot)) ci.cancel();
    }

    /** A click beside the window throws the item away, but not one on a panel or side tab that stands out. */
    @ModifyExpressionValue(
        method = { "mouseClicked", "mouseMovedOrUp" },
        at = @At(value = "CONSTANT", args = "intValue=-999", ordinal = 0))
    private int common$keep(int outside, @Local(argsOnly = true, ordinal = 0) int mouseX,
        @Local(argsOnly = true, ordinal = 1) int mouseY) {
        int x = mouseX - this.guiLeft;
        int y = mouseY - this.guiTop;
        if (!SlotPanels.covers(common$self(), x, y) && !InventoryTabs.covers(common$self(), x, y)) return outside;
        Slot slot = getSlotAtPosition(mouseX, mouseY);
        return slot == null ? -1 : slot.slotNumber;
    }

    @Override
    public void handleMouseInput() {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel != 0 && this.mc != null && this.mc.displayWidth > 0 && this.mc.displayHeight > 0) {
            int mouseX = Mouse.getEventX() * this.width / this.mc.displayWidth;
            int mouseY = this.height - Mouse.getEventY() * this.height / this.mc.displayHeight - 1;
            InventoryTabs.scroll(common$self(), mouseX - this.guiLeft, mouseY - this.guiTop, wheel);
        }
    }
}
