package com.marrybye.retromcrenewed.mixins.early.depths;

import java.util.Random;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureComponent;
import net.minecraft.world.gen.structure.StructureMineshaftPieces;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.retromcrenewed.modules.depths.DepthsConfig;
import com.marrybye.retromcrenewed.modules.depths.world.IMineshaftPiece;
import com.marrybye.retromcrenewed.modules.depths.world.MineshaftBuilder;

@Mixin(StructureMineshaftPieces.Cross.class)
public abstract class MineshaftCrossMixin extends StructureComponent implements IMineshaftPiece {

    @Shadow
    private boolean isMultipleFloors;
    @Unique
    private boolean depths$mesa;

    @Override
    public void depths$setMesa() {
        this.depths$mesa = true;
    }

    @Inject(method = "func_143012_a", at = @At("TAIL"))
    private void depths$save(NBTTagCompound tag, CallbackInfo ci) {
        tag.setInteger("MST", this.depths$mesa ? 1 : 0);
    }

    @Inject(method = "func_143011_b", at = @At("TAIL"))
    private void depths$load(NBTTagCompound tag, CallbackInfo ci) {
        this.depths$mesa = tag.getInteger("MST") == 1;
    }

    /** After the check for liquids around the piece. */
    @Inject(
        method = "addComponentParts",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/world/gen/structure/StructureMineshaftPieces$Cross;isMultipleFloors:Z",
            ordinal = 0),
        cancellable = true)
    private void depths$build(World world, Random random, StructureBoundingBox area,
        CallbackInfoReturnable<Boolean> cir) {
        if (!DepthsConfig.modernMineshafts) return;
        new MineshaftBuilder(world, random, area, this.boundingBox, -1, this.depths$mesa)
            .crossing(this.isMultipleFloors);
        cir.setReturnValue(true);
    }
}
