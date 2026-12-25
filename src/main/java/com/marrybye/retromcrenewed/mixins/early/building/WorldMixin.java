package com.marrybye.retromcrenewed.mixins.early.building;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import com.marrybye.retromcrenewed.modules.building.DoorSounds;

@Mixin(World.class)
public abstract class WorldMixin {

    /** The door has moved already, and clients hear of the event before they see it. */
    @ModifyVariable(method = "playAuxSFXAtEntity", at = @At("HEAD"), argsOnly = true, ordinal = 4)
    private int building$tellDoor(int data, EntityPlayer player, int event, int x, int y, int z) {
        return event == DoorSounds.EVENT && data == 0 ? DoorSounds.getState((World) (Object) this, x, y, z) : data;
    }
}
