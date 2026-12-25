package com.marrybye.retromcrenewed.mixins.early.common;

import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.world.gen.structure.StructureComponent;
import net.minecraft.world.gen.structure.StructureNetherBridgePieces;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import com.marrybye.retromcrenewed.common.world.ChestLoot;

/** Chests of Nether fortresses, which Forge has no category for. */
@Mixin(StructureComponent.class)
public abstract class NetherFortressMixin {

    @ModifyVariable(method = "generateStructureChestContents", at = @At("HEAD"), argsOnly = true)
    private WeightedRandomChestContent[] common$addLoot(WeightedRandomChestContent[] loot) {
        return this.getClass()
            .getEnclosingClass() == StructureNetherBridgePieces.class ? ChestLoot.addFortressItems(loot) : loot;
    }
}
