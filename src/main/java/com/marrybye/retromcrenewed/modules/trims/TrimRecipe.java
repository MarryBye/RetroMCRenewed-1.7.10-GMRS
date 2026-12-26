package com.marrybye.retromcrenewed.modules.trims;

import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.modules.workstations.recipe.SmithingRecipe;

/** SmithingTrimRecipe of 26.4. */
final class TrimRecipe implements SmithingRecipe {

    @Override
    public boolean isTemplate(ItemStack stack) {
        return stack.getItem() == TrimsModule.template;
    }

    @Override
    public boolean isBase(ItemStack stack) {
        return ArmorTrim.canHave(stack);
    }

    @Override
    public boolean isAddition(ItemStack stack) {
        return TrimMaterial.of(stack) != null;
    }

    @Override
    public boolean fitsManyItems() {
        return true;
    }

    @Override
    public ItemStack craft(ItemStack template, ItemStack base, ItemStack addition) {
        ArmorTrim trim = new ArmorTrim(TrimMaterial.of(addition), TrimPattern.byMeta(template.getItemDamage()));
        if (trim.isSame(ArmorTrim.of(base))) return null;
        ItemStack result = base.copy();
        result.stackSize = 1;
        trim.put(result);
        return result;
    }
}
