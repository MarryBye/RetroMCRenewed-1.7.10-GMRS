package com.marrybye.retromcrenewed.mixins.early.depths;

import java.util.List;

import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureMineshaftPieces;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(StructureMineshaftPieces.Room.class)
public interface MineshaftRoomAccessor {

    @Accessor("roomsLinkedToTheRoom")
    List<StructureBoundingBox> depths$getEntrances();
}
