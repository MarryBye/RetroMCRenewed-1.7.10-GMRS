package com.marrybye.retromcrenewed.mixins.early.workstations;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ContainerRepair;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeHooks;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.retromcrenewed.modules.workstations.WorkstationsConfig;
import com.marrybye.retromcrenewed.modules.workstations.anvil.AnvilWork;
import com.marrybye.retromcrenewed.modules.workstations.anvil.IAnvil;
import com.marrybye.retromcrenewed.modules.workstations.anvil.ItemRepairKit;

/** The rules of {@link AnvilWork} in the container of the game, with the events of Forge for other mods. */
@Mixin(ContainerRepair.class)
public abstract class ContainerRepairMixin extends Container implements IAnvil {

    @Shadow
    private IInventory outputSlot;
    @Shadow
    private IInventory inputSlots;
    @Shadow
    private World theWorld;
    @Shadow
    private int field_82861_i;
    @Shadow
    private int field_82858_j;
    @Shadow
    private int field_82859_k;
    @Shadow
    public int maximumCost;
    @Shadow
    public int stackSizeToBeUsedInRepair;
    @Shadow
    private String repairedItemName;
    @Shadow
    @Final
    private EntityPlayer thePlayer;

    @Shadow
    public abstract void updateRepairOutput();

    @Unique
    private AnvilWork workstations$work = new AnvilWork();
    @Unique
    private int workstations$points;
    @Unique
    private boolean workstations$changed;

    @Override
    public AnvilWork workstations$getWork() {
        return this.workstations$work;
    }

    @Override
    public int workstations$getChosenPoints() {
        return this.workstations$points;
    }

    @Override
    public int[] workstations$getPlace() {
        return new int[] { this.field_82861_i, this.field_82858_j, this.field_82859_k };
    }

    @Override
    public void workstations$choosePoints(int points) {
        if (this.workstations$points == points) return;
        this.workstations$points = points;
        this.updateRepairOutput();
    }

    @Inject(method = "updateRepairOutput", at = @At("HEAD"), cancellable = true)
    private void workstations$plan(CallbackInfo ci) {
        if (!WorkstationsConfig.modernAnvil) return;
        ci.cancel();
        this.workstations$changed = true;
        ItemStack left = this.inputSlots.getStackInSlot(0);
        ItemStack right = this.inputSlots.getStackInSlot(1);
        this.workstations$work = new AnvilWork();
        this.maximumCost = 0;
        // Taking the result empties the first slot, and only then the game reads how much of the second one was used.
        if (left != null) this.stackSizeToBeUsedInRepair = 0;
        this.outputSlot.setInventorySlotContents(0, null);
        // Recipes of other mods come first, or they forbid the work.
        boolean isOurs = left == null || right == null
            || ForgeHooks
                .onAnvilChange((ContainerRepair) (Object) this, left, right, this.outputSlot, this.repairedItemName, 0);
        if (isOurs) {
            this.workstations$work = AnvilWork.plan(
                left,
                right,
                this.repairedItemName,
                this.workstations$points,
                this.thePlayer.capabilities.isCreativeMode);
            this.maximumCost = this.workstations$work.cost;
            if (left != null) this.stackSizeToBeUsedInRepair = this.workstations$work.used;
            this.outputSlot.setInventorySlotContents(0, this.workstations$work.output);
        }
        this.detectAndSendChanges();
    }

    /** The options of the server decide; the client only guesses until this arrives. */
    @Override
    public void detectAndSendChanges() {
        super.detectAndSendChanges();
        if (!this.workstations$changed || this.theWorld.isRemote) return;
        this.workstations$changed = false;
        for (Object listener : this.crafters) {
            ((ICrafting) listener).sendSlotContents(this, 2, this.outputSlot.getStackInSlot(0));
            ((ICrafting) listener).sendProgressBarUpdate(this, 0, this.maximumCost);
        }
    }

    /** Kits belong into the second slot even if the first one is empty. */
    @Inject(method = "transferStackInSlot", at = @At("HEAD"), cancellable = true)
    private void workstations$moveKit(EntityPlayer player, int index, CallbackInfoReturnable<ItemStack> cir) {
        if (!WorkstationsConfig.modernAnvil || index < 3) return;
        Slot from = (Slot) this.inventorySlots.get(index);
        if (ItemRepairKit.getKit(from.getStack()) == null) return;
        Slot to = (Slot) this.inventorySlots.get(1);
        if (!to.getHasStack()) {
            to.putStack(from.getStack());
            from.putStack(null);
        }
        cir.setReturnValue(null);
    }
}
