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

@Mixin(StructureMineshaftPieces.Corridor.class)
public abstract class MineshaftCorridorMixin extends StructureComponent implements IMineshaftPiece {

    @Shadow
    private boolean hasRails;
    @Shadow
    private boolean hasSpiders;
    @Shadow
    private boolean spawnerPlaced;
    @Shadow
    private int sectionCount;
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
            value = "INVOKE",
            target = "Lnet/minecraft/world/gen/structure/StructureMineshaftPieces$Corridor;fillWithBlocks(Lnet/minecraft/world/World;Lnet/minecraft/world/gen/structure/StructureBoundingBox;IIIIIILnet/minecraft/block/Block;Lnet/minecraft/block/Block;Z)V",
            ordinal = 0),
        cancellable = true)
    private void depths$build(World world, Random random, StructureBoundingBox area,
        CallbackInfoReturnable<Boolean> cir) {
        if (!DepthsConfig.modernMineshafts) return;
        this.spawnerPlaced = new MineshaftBuilder(
            world,
            random,
            area,
            this.boundingBox,
            this.coordBaseMode,
            this.depths$mesa).corridor(this.sectionCount, this.hasRails, this.hasSpiders, this.spawnerPlaced);
        cir.setReturnValue(true);
    }
}
