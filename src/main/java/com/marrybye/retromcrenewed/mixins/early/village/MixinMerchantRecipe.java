package com.marrybye.retromcrenewed.mixins.early.village;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.village.MerchantRecipe;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.retromcrenewed.modules.village.trade.ITradeOffer;

@Mixin(MerchantRecipe.class)
public abstract class MixinMerchantRecipe implements ITradeOffer {

    @Shadow
    private ItemStack itemToBuy;

    @Shadow
    private int toolUses;

    @Shadow
    private int maxTradeUses;

    @Unique
    private int village$villagerXp = 1;

    @Unique
    private float village$priceMultiplier = 0.05F;

    @Unique
    private int village$baseCostCount = -1;

    @Unique
    private int village$demand = 0;

    @Unique
    private int village$specialPriceDiff = 0;

    @Override
    public int getVillagerXp() {
        return this.village$villagerXp;
    }

    @Override
    public void setVillagerXp(int xp) {
        this.village$villagerXp = Math.max(1, xp);
    }

    @Override
    public float getPriceMultiplier() {
        return this.village$priceMultiplier;
    }

    @Override
    public void setPriceMultiplier(float priceMultiplier) {
        this.village$priceMultiplier = priceMultiplier;
    }

    @Override
    public int getBaseCostCount() {
        if (this.village$baseCostCount > 0) {
            return this.village$baseCostCount;
        }
        return this.itemToBuy != null ? Math.max(1, this.itemToBuy.stackSize) : 1;
    }

    @Override
    public void setBaseCostCount(int count) {
        this.village$baseCostCount = Math.max(1, count);
    }

    @Override
    public int getDemand() {
        return this.village$demand;
    }

    @Override
    public void setDemand(int demand) {
        this.village$demand = Math.max(0, demand);
    }

    @Override
    public int getSpecialPriceDiff() {
        return this.village$specialPriceDiff;
    }

    @Override
    public void setSpecialPriceDiff(int diff) {
        this.village$specialPriceDiff = diff;
    }

    @Override
    public void addToSpecialPriceDiff(int diff) {
        this.village$specialPriceDiff += diff;
    }

    @Override
    public void resetSpecialPriceDiff() {
        this.village$specialPriceDiff = 0;
    }

    @Override
    public int getAdjustedCostCount() {
        int base = this.getBaseCostCount();
        double demandDiff = Math
            .floor((double) base * (double) this.village$demand * (double) this.village$priceMultiplier);
        long value = (long) base + (long) demandDiff + (long) this.village$specialPriceDiff;
        if (value < 1L) {
            return 1;
        }
        // A price above one full stack of the requested item could never be paid with a single input slot.
        int maxStack = this.itemToBuy != null ? Math.max(1, Math.min(64, this.itemToBuy.getMaxStackSize())) : 64;
        if (value > maxStack) {
            return maxStack;
        }
        return (int) value;
    }

    @Override
    public ItemStack getAdjustedBuyItem() {
        if (this.itemToBuy == null) {
            return null;
        }
        int adjusted = this.getAdjustedCostCount();
        if (adjusted == this.itemToBuy.stackSize) {
            return this.itemToBuy;
        }
        ItemStack copy = this.itemToBuy.copy();
        copy.stackSize = adjusted;
        return copy;
    }

    @Override
    public void updateDemand() {
        this.village$demand = Math.max(0, this.village$demand + 2 * this.toolUses - this.maxTradeUses);
    }

    @Inject(method = "getItemToBuy", at = @At("HEAD"), cancellable = true)
    private void village$getItemToBuy(CallbackInfoReturnable<ItemStack> cir) {
        if (this.itemToBuy == null) {
            cir.setReturnValue(null);
            return;
        }
        int adjusted = this.getAdjustedCostCount();
        // Always expose a copy so callers (including optional integrations) cannot mutate the stored base price.
        ItemStack copy = this.itemToBuy.copy();
        copy.stackSize = adjusted;
        cir.setReturnValue(copy);
    }

    @Inject(method = "readFromTags", at = @At("RETURN"))
    private void onReadFromTags(NBTTagCompound tag, org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci) {
        if (tag.hasKey("VTB_xp")) {
            this.village$villagerXp = tag.getInteger("VTB_xp");
        }
        if (tag.hasKey("VTB_priceMultiplier")) {
            this.village$priceMultiplier = tag.getFloat("VTB_priceMultiplier");
        }
        if (tag.hasKey("VTB_BaseCost")) {
            this.village$baseCostCount = Math.max(1, tag.getInteger("VTB_BaseCost"));
        } else if (this.itemToBuy != null) {
            this.village$baseCostCount = Math.max(1, this.itemToBuy.stackSize);
        }
        this.village$demand = Math.max(0, tag.getInteger("VTB_Demand"));
        this.village$specialPriceDiff = tag.getInteger("VTB_SpecialPrice");
    }

    @Inject(method = "writeToTags", at = @At("RETURN"))
    private void onWriteToTags(CallbackInfoReturnable<NBTTagCompound> cir) {
        NBTTagCompound tag = cir.getReturnValue();
        if (tag != null) {
            tag.setInteger("VTB_xp", this.village$villagerXp);
            tag.setFloat("VTB_priceMultiplier", this.village$priceMultiplier);
            tag.setInteger("VTB_BaseCost", this.getBaseCostCount());
            tag.setInteger("VTB_Demand", this.village$demand);
            tag.setInteger("VTB_SpecialPrice", this.village$specialPriceDiff);
        }
    }
}
