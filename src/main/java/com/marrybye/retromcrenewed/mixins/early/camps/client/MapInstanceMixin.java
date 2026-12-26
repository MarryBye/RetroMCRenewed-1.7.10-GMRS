package com.marrybye.retromcrenewed.mixins.early.camps.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.storage.MapData;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.modules.camps.item.ExplorerTarget;

/** The marks of explorer maps, which map_icons.png does not have. */
@Mixin(targets = "net.minecraft.client.gui.MapItemRenderer$Instance")
public class MapInstanceMixin {

    @Unique
    private static final ResourceLocation CAMPS$MARKS = new ResourceLocation(
        RetroMCRenewed.MODID,
        "textures/misc/map_targets.png");
    @Unique
    private static final ResourceLocation CAMPS$ICONS = new ResourceLocation("textures/map/map_icons.png");
    /** The treasure of the ocean module, the first mark that 1.7.10 does not use. */
    @Unique
    private static final int CAMPS$FIRST_TARGET = 4;
    /** The only kind that 1.7.10 draws on maps in item frames. */
    @Unique
    private static final int CAMPS$FRAME = 1;

    /** The number has four bits, but comes with a sign. */
    @ModifyExpressionValue(
        method = "func_148237_a",
        at = @At(value = "FIELD", target = "Lnet/minecraft/world/storage/MapData$MapCoord;iconSize:B"))
    private byte camps$withoutSign(byte number) {
        return (byte) (number & 15);
    }

    /** Targets are also shown in item frames, as in 26.4. */
    @ModifyExpressionValue(
        method = "func_148237_a",
        at = @At(value = "FIELD", target = "Lnet/minecraft/world/storage/MapData$MapCoord;iconSize:B", ordinal = 0))
    private byte camps$showInFrame(byte number) {
        return (number & 15) >= CAMPS$FIRST_TARGET ? CAMPS$FRAME : number;
    }

    @WrapOperation(
        method = "func_148237_a",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/Tessellator;draw()I", ordinal = 1))
    private int camps$drawMark(Tessellator tessellator, Operation<Integer> original, @Local MapData.MapCoord mark) {
        if ((mark.iconSize & 15) < ExplorerTarget.FIRST_MARK) return original.call(tessellator);
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(CAMPS$MARKS);
        int size = original.call(tessellator);
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(CAMPS$ICONS);
        return size;
    }
}
