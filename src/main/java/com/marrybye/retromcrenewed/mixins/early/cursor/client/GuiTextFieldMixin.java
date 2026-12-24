package com.marrybye.retromcrenewed.mixins.early.cursor.client;

import net.minecraft.client.gui.GuiTextField;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.retromcrenewed.modules.cursor.client.CursorAreas;

@Mixin(GuiTextField.class)
public abstract class GuiTextFieldMixin {

    @Shadow
    public int xPosition;
    @Shadow
    public int yPosition;
    @Shadow
    public int width;
    @Shadow
    public int height;
    @Shadow
    private boolean isEnabled;

    /** Every field asks this first when it is drawn, also those of mods that draw themselves. */
    @Inject(method = "getVisible", at = @At("RETURN"))
    private void cursor$request(CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ()) {
            CursorAreas.textField(this.xPosition, this.yPosition, this.width, this.height, this.isEnabled);
        }
    }
}
