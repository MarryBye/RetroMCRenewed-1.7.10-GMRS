package com.marrybye.retromcrenewed.mixins.early.common;

import java.util.Map;

import net.minecraft.event.ClickEvent;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ClickEvent.Action.class)
public interface ClickActionAccessor {

    @Accessor("nameMapping")
    static Map<String, ClickEvent.Action> common$getNames() {
        throw new AssertionError();
    }

    @Invoker("<init>")
    static ClickEvent.Action common$create(String name, int ordinal, String canonicalName, boolean allowedInChat) {
        throw new AssertionError();
    }
}
