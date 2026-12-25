package com.marrybye.retromcrenewed.mixins.early.signs;

import net.minecraft.block.Block;
import net.minecraft.block.BlockSign;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;

import com.marrybye.retromcrenewed.modules.signs.SignEditing;

@Mixin(BlockSign.class)
public abstract class BlockSignMixin extends Block {

    private BlockSignMixin() {
        super(null);
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        return SignEditing.onUse(world, x, y, z, player, side)
            || super.onBlockActivated(world, x, y, z, player, side, hitX, hitY, hitZ);
    }
}
