package com.marrybye.retromcrenewed.mixins.early.menu.client;

import net.minecraft.client.resources.ResourcePackListEntryDefault;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.marrybye.retromcrenewed.modules.menu.client.screen.ScreenAddon;

/** The texts of the pack of the game are English in 1.7.10, whatever language is used. */
@Mixin(ResourcePackListEntryDefault.class)
public abstract class ResourcePackListEntryDefaultMixin {

    @ModifyReturnValue(method = "func_148312_b", at = @At("RETURN"))
    private String menu$translateName(String name) {
        return ScreenAddon.text("resourcePack.vanilla.name");
    }

    @ModifyReturnValue(method = "func_148311_a", at = @At("RETURN"))
    private String menu$translateDescription(String description) {
        return ScreenAddon.text("resourcePack.vanilla.description");
    }
}
