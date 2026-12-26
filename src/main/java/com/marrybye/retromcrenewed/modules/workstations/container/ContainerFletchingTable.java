package com.marrybye.retromcrenewed.modules.workstations.container;

import net.minecraft.block.Block;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.modules.workstations.WorkstationBlocks;
import com.marrybye.retromcrenewed.modules.workstations.recipe.FletchingRecipes;

public class ContainerFletchingTable extends AbstractContainerStation {

    public ContainerFletchingTable(InventoryPlayer playerInv, World world, int x, int y, int z) {
        super(playerInv, world, x, y, z);
    }

    @Override
    protected int getInputCount() {
        return 3;
    }

    @Override
    protected int getInputX(int slot) {
        return 35 + slot * 18;
    }

    @Override
    protected int getInputY(int slot) {
        return 35;
    }

    @Override
    protected int getResultX() {
        return 125;
    }

    @Override
    protected int getResultY() {
        return 35;
    }

    @Override
    protected boolean isStationBlock(Block block) {
        return block == WorkstationBlocks.fletchingTable;
    }

    @Override
    protected boolean acceptsInput(int slot, ItemStack stack) {
        return FletchingRecipes.isIngredient(slot, stack);
    }

    @Override
    protected void updateResult() {
        for (int slot = 0; slot < this.inputCount; ++slot) {
            if (!this.acceptsInput(slot, this.getInput(slot))) {
                this.setResult(null);
                return;
            }
        }
        this.setResult(FletchingRecipes.getResult(this.getInput(FletchingRecipes.TIP)));
    }

    @Override
    protected void playCraftSound() {
        this.worldObj
            .playSoundEffect(this.xCoord + 0.5D, this.yCoord + 0.5D, this.zCoord + 0.5D, "random.click", 0.8F, 1.0F);
    }
}
