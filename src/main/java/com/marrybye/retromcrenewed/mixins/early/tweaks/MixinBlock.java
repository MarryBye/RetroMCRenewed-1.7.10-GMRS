package com.marrybye.retromcrenewed.mixins.early.tweaks;

import net.minecraft.block.Block;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.common.EnumPlantType;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.common.util.ForgeDirection;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.retromcrenewed.modules.tweaks.SoilRules;
import com.marrybye.retromcrenewed.modules.tweaks.TweaksConfig;

/**
 * Extends {@link Block#canSustainPlant} for the two modern plant tags EasyTweaks supports, using the real soil
 * metadata at the queried position. Plains plants (flowers, saplings, tall grass, double plants) accept mycelium and
 * OreDictionary dirt/grass soils; Beach plants (sugar cane) also accept them when adjacent water is present. Other
 * plant types keep vanilla rules.
 */
@Mixin(Block.class)
public class MixinBlock {

    @Inject(method = "canSustainPlant", at = @At("RETURN"), cancellable = true, remap = false)
    private void easyTweaks$allowSoils(IBlockAccess world, int x, int y, int z, ForgeDirection direction,
        IPlantable plantable, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue() || !TweaksConfig.isEnabled()) {
            return;
        }

        EnumPlantType plantType = plantable.getPlantType(world, x, y + 1, z);
        if (plantType != EnumPlantType.Plains && plantType != EnumPlantType.Beach) {
            return;
        }

        Block soil = world.getBlock(x, y, z);
        int meta = world.getBlockMetadata(x, y, z);
        if (plantType == EnumPlantType.Plains && TweaksConfig.isVegetationAnySoil()
            && SoilRules.isDirtLike(soil, meta)) {
            cir.setReturnValue(true);
        } else if (plantType == EnumPlantType.Beach && TweaksConfig.isSugarCaneAnySoil()
            && SoilRules.isSugarCaneSoil(soil, meta)
            && SoilRules.isWaterAdjacent(world, x, y, z)) {
                cir.setReturnValue(true);
            }
    }
}
