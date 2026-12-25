package com.marrybye.retromcrenewed.modules.workstations.container;

import net.minecraft.block.Block;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.modules.workstations.WorkstationBlocks;
import com.marrybye.retromcrenewed.modules.workstations.recipe.SmithingRecipes;

public class ContainerSmithingTable extends AbstractContainerStation {

    public ContainerSmithingTable(InventoryPlayer playerInv, World world, int x, int y, int z) {
        super(playerInv, world, x, y, z);
    }

    @Override
    public int getInputCount() {
        return 3;
    }

    @Override
    public int getInputX(int slot) {
        return 8 + slot * 18;
    }

    @Override
    public int getInputY(int slot) {
        return 48;
    }

    @Override
    public int getResultX() {
        return 98;
    }

    @Override
    public int getResultY() {
        return 48;
    }

    @Override
    protected boolean isStationBlock(Block block) {
        return block == WorkstationBlocks.smithingTable;
    }

    @Override
    public boolean acceptsInput(int slot, ItemStack stack) {
        return switch (slot) {
            case 0 -> SmithingRecipes.isTemplate(stack);
            case 1 -> SmithingRecipes.isUpgradeable(stack);
            default -> SmithingRecipes.isUpgradeMaterial(stack);
        };
    }

    @Override
    public void updateResult() {
        this.setResult(SmithingRecipes.getResult(this.getInput(0), this.getInput(1), this.getInput(2)));
    }

    /** Everything lies in the table and gives nothing. */
    public boolean hasRecipeError() {
        for (int slot = 0; slot < this.inputCount; ++slot) {
            if (this.getInput(slot) == null) return false;
        }
        return this.outputSlot.getStackInSlot(0) == null;
    }

    @Override
    protected void playCraftSound() {
        this.worldObj.playSoundEffect(
            this.xCoord + 0.5D,
            this.yCoord + 0.5D,
            this.zCoord + 0.5D,
            "retromcrenewed:block.smithing_table.use",
            1.0F,
            this.worldObj.rand.nextFloat() * 0.1F + 0.9F);
    }
}
