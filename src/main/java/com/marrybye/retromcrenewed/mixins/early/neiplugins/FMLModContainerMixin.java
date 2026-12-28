package com.marrybye.retromcrenewed.mixins.early.neiplugins;

import java.util.HashSet;
import java.util.Set;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import cpw.mods.fml.common.FMLModContainer;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.versioning.ArtifactVersion;

/**
 * GregTech and others refuse to start without Not Enough Items, although only their pages for it need it, and those run
 * here without it. It is still not called loaded, because then mods would expect more of it than its API.
 */
@Mixin(value = FMLModContainer.class, remap = false)
public abstract class FMLModContainerMixin {

    private static final String NEI = "NotEnoughItems";

    @ModifyReturnValue(method = "getRequirements", at = @At("RETURN"))
    private Set<ArtifactVersion> neiplugins$startWithoutNei(Set<ArtifactVersion> requirements) {
        if (Loader.instance()
            .getIndexedModList()
            .containsKey(NEI)) return requirements;
        Set<ArtifactVersion> others = new HashSet<>(requirements);
        others.removeIf(
            mod -> mod.getLabel()
                .equals(NEI));
        return others;
    }
}
