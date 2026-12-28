package com.marrybye.retromcrenewed.modules.emi.client.recipe.special;

import java.util.List;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.util.Constants;

import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipe;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipeCategory;
import com.marrybye.retromcrenewed.api.emi.recipe.VanillaEmiRecipeCategories;
import com.marrybye.retromcrenewed.api.emi.render.EmiTexture;
import com.marrybye.retromcrenewed.api.emi.shim.Immutable;
import com.marrybye.retromcrenewed.api.emi.stack.EmiIngredient;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.api.emi.widget.WidgetHolder;

public class EmiAnvilEnchantRecipe implements EmiRecipe {

    private final Item tool;
    private final Enchantment enchantment;
    private final int level;
    private final ResourceLocation id;

    public EmiAnvilEnchantRecipe(Item tool, Enchantment enchantment, int level, ResourceLocation id) {
        this.tool = tool;
        this.enchantment = enchantment;
        this.level = level;
        this.id = id;
    }

    @Override
    public EmiRecipeCategory getCategory() {
        return VanillaEmiRecipeCategories.ANVIL_REPAIRING;
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public List<EmiIngredient> getInputs() {
        return Immutable.listOf(EmiStack.of(tool), getBook());
    }

    @Override
    public List<EmiStack> getOutputs() {
        return Immutable.listOf(EmiStack.of(tool));
    }

    @Override
    public boolean supportsRecipeTree() {
        return false;
    }

    @Override
    public int getDisplayWidth() {
        return 125;
    }

    @Override
    public int getDisplayHeight() {
        return 18;
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        widgets.addTexture(EmiTexture.PLUS, 27, 3);
        widgets.addTexture(EmiTexture.EMPTY_ARROW, 75, 1);
        widgets.addSlot(EmiStack.of(tool), 0, 0);
        widgets.addSlot(getBook(), 49, 0);
        widgets.addSlot(EmiStack.of(getTool()), 107, 0)
            .recipeContext(this);
    }

    private ItemStack getTool() {
        ItemStack itemStack = new ItemStack(tool);
        itemStack.addEnchantment(enchantment, level);
        return itemStack;
    }

    private EmiStack getBook() {
        ItemStack item = new ItemStack(Items.enchanted_book);
        NBTTagCompound tag = new NBTTagCompound();
        NBTTagList StoredEnchantments = new NBTTagList();
        NBTTagCompound enchant = new NBTTagCompound();
        int id = getTool().getTagCompound()
            .getTagList("ench", Constants.NBT.TAG_COMPOUND)
            .getCompoundTagAt(0)
            .getInteger("id");

        enchant.setInteger("id", id);
        enchant.setShort("lvl", (short) level);
        StoredEnchantments.appendTag(enchant);
        tag.setTag("StoredEnchantments", StoredEnchantments);
        item.setTagCompound(tag);
        return EmiStack.of(item);
    }
}
