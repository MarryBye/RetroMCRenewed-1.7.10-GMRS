package com.marrybye.retromcrenewed.mixins.early.cauldron.client;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockCauldron;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import com.marrybye.retromcrenewed.common.block.Cauldrons;
import com.marrybye.retromcrenewed.modules.cauldron.client.CauldronLook;

@Mixin(BlockCauldron.class)
public abstract class BlockCauldronMixin extends Block {

    private BlockCauldronMixin(Material material) {
        super(material);
    }

    @ModifyVariable(method = "getRenderLiquidLevel", at = @At("HEAD"), argsOnly = true)
    private static int cauldron$getLevel(int meta) {
        return Cauldrons.getLevel(meta);
    }

    @Override
    public void randomDisplayTick(World world, int x, int y, int z, Random random) {
        CauldronLook.addParticles(world, x, y, z, random);
    }
}
