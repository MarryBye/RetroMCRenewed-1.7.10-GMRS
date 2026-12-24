package com.marrybye.retromcrenewed.mixins.early.cursor.client;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.resources.ResourcePackListEntry;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.common.client.gui.CursorType;
import com.marrybye.retromcrenewed.common.client.gui.Cursors;

@Mixin(ResourcePackListEntry.class)
public abstract class ResourcePackListEntryMixin {

    @Shadow
    protected abstract boolean func_148310_d();

    /** The arrows over the picture of a pack. */
    @Inject(method = "drawEntry", at = @At("RETURN"))
    private void cursor$request(int index, int x, int y, int width, int height, Tessellator tessellator, int mouseX,
        int mouseY, boolean hovered, CallbackInfo ci) {
        if (hovered && func_148310_d() && mouseX >= x && mouseX < x + 32) Cursors.request(CursorType.POINTING_HAND);
    }
}
