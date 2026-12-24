package com.marrybye.retromcrenewed.mixins.early.village;

import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.monster.EntityWitch;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;

import com.marrybye.retromcrenewed.modules.village.entity.RaiderData;

/**
 * Witches of a raid stay however far the players are, as in 26.4 Raider. LivingSpawnEvent.AllowDespawn is only asked
 * every 32 ticks and cannot keep them.
 */
@Mixin(EntityWitch.class)
public abstract class MixinEntityWitch extends EntityMob {

    private MixinEntityWitch(World world) {
        super(world);
    }

    @Override
    protected boolean canDespawn() {
        return RaiderData.getRaid(this) == null && super.canDespawn();
    }
}
