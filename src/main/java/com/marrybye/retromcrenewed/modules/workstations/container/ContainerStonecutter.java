package com.marrybye.retromcrenewed.modules.workstations.container;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.recipe.CuttingRecipes;
import com.marrybye.retromcrenewed.modules.workstations.WorkstationBlocks;
import com.marrybye.retromcrenewed.modules.workstations.block.BlockStonecutter;

public class ContainerStonecutter extends AbstractContainerStation implements ISelectableStation {

    private final boolean isSawmill;
    private final CuttingRecipes recipes;
    private int selectedRecipeIndex = 0;

    public ContainerStonecutter(InventoryPlayer playerInv, World world, int x, int y, int z) {
        this(playerInv, world, x, y, z, BlockStonecutter.isSawmill(world.getBlockMetadata(x, y, z)));
    }

    protected ContainerStonecutter(InventoryPlayer playerInv, World world, int x, int y, int z, boolean isSawmill) {
        super(playerInv, world, x, y, z);
        this.isSawmill = isSawmill;
        this.recipes = isSawmill ? CuttingRecipes.SAWMILL : CuttingRecipes.STONECUTTER;
    }

    public final boolean isSawmill() {
        return this.isSawmill;
    }

    @Override
    public int getInputCount() {
        return 1;
    }

    @Override
    public int getInputX(int slot) {
        return 20;
    }

    @Override
    public int getInputY(int slot) {
        return 33;
    }

    @Override
    public int getResultX() {
        return 143;
    }

    @Override
    public int getResultY() {
        return 33;
    }

    @Override
    protected boolean isStationBlock(Block block) {
        return block == WorkstationBlocks.stonecutter;
    }

    @Override
    public boolean acceptsInput(int slot, ItemStack stack) {
        return this.recipes.hasRecipes(stack);
    }

    public List<ItemStack> getRecipes() {
        return this.recipes.get(this.getInput(0));
    }

    public int getSelectedRecipeIndex() {
        return this.selectedRecipeIndex;
    }

    @Override
    public void setSelectedRecipe(int index) {
        List<ItemStack> recipes = this.getRecipes();
        if (index >= 0 && index < recipes.size()) {
            this.selectedRecipeIndex = index;
        } else if (index < 0) {
            this.selectedRecipeIndex = 0;
        }
        this.updateResult();
    }

    @Override
    public void updateResult() {
        List<ItemStack> recipes = this.getRecipes();
        if (recipes.isEmpty()) {
            this.selectedRecipeIndex = 0;
            this.setResult(null);
            return;
        }
        if (this.selectedRecipeIndex < 0 || this.selectedRecipeIndex >= recipes.size()) {
            this.selectedRecipeIndex = 0;
        }
        this.setResult(
            recipes.get(this.selectedRecipeIndex)
                .copy());
    }

    @Override
    protected void playCraftSound() {
        this.worldObj.playSoundEffect(
            this.xCoord + 0.5D,
            this.yCoord + 0.5D,
            this.zCoord + 0.5D,
            RetroMCRenewed.MODID + ":ui.stonecutter.take_result",
            1.0F,
            1.0F);
    }
}
