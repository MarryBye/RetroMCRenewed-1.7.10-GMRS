package com.marrybye.retromcrenewed.mixins.early.end;

import java.util.Map;

import net.minecraft.entity.EntityList;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(EntityList.class)
public interface EntityListAccessor {

    @Accessor("classToIDMapping")
    static Map<Class<?>, Integer> end$getIds() {
        throw new AssertionError();
    }
}
