package com.marrybye.retromcrenewed.mixins.early.chests;

import java.util.Arrays;

import net.minecraft.block.Block;
import net.minecraft.entity.item.EntityMinecartChest;
import net.minecraft.entity.item.EntityMinecartContainer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.marrybye.retromcrenewed.common.inventory.ChestTier;
import com.marrybye.retromcrenewed.common.inventory.ITieredChest;
import com.marrybye.retromcrenewed.modules.chests.ChestsModule;

/** Clients see the tier as the block in the minecart, which the game sends and saves by itself. */
@Mixin(EntityMinecartChest.class)
public abstract class EntityMinecartChestMixin extends EntityMinecartContainer implements ITieredChest {

    @Unique
    private ChestTier chests$tier;

    private EntityMinecartChestMixin(World world) {
        super(world);
    }

    @ModifyReturnValue(method = "getSizeInventory", at = @At("RETURN"))
    private int chests$getSize(int size) {
        return this.chests$tier == null ? size : this.chests$tier.slots;
    }

    @Override
    public ChestTier getChestTier() {
        return this.chests$tier;
    }

    @Override
    public void setChestTier(ChestTier tier) {
        this.chests$tier = tier;
        MinecartContainerAccessor container = (MinecartContainerAccessor) this;
        if (container.chests$getItems().length < tier.slots)
            container.chests$setItems(Arrays.copyOf(container.chests$getItems(), tier.slots));
        this.func_145819_k(Block.getIdFromBlock(ChestsModule.chest));
        this.setDisplayTileData(tier.ordinal());
        this.setDisplayTileOffset(this.getDefaultDisplayTileOffset());
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        ChestTier.write(tag, this.chests$tier);
    }

    /** The slots are read for the size, so the tier comes first. */
    @Override
    protected void readEntityFromNBT(NBTTagCompound tag) {
        this.chests$tier = ChestTier.read(tag);
        super.readEntityFromNBT(tag);
    }
}
