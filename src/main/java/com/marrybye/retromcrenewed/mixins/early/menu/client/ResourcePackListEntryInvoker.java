package com.marrybye.retromcrenewed.mixins.early.menu.client;

import net.minecraft.client.resources.ResourcePackListEntry;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ResourcePackListEntry.class)
public interface ResourcePackListEntryInvoker {

    @Invoker("func_148312_b")
    String menu$getName();

    @Invoker("func_148311_a")
    String menu$getDescription();
}
