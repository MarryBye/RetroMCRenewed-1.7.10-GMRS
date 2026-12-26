package com.marrybye.retromcrenewed.modules.workstations.container;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import net.minecraft.enchantment.EnchantmentData;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeHooks;

import com.marrybye.retromcrenewed.common.item.OreNames;
import com.marrybye.retromcrenewed.modules.workstations.WorkstationsConfig;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** EnchantmentMenu of 26.4. Its numbers are those of 1.7.10, only the price and the seed of the player are new. */
public class ContainerEnchantingTable extends Container {

    public static final int OFFERS = 3;
    /** The button for other offers, which 26.4 does not have. */
    public static final int REFRESH = OFFERS;

    private static final String SEED = "retromcrenewed:enchantment_seed";
    private static final int ITEM = 0;
    private static final int LAPIS = 1;
    private static final int FIRST_PLAYER_SLOT = 2;
    private static final int LAST_PLAYER_SLOT = 38;
    private static final int SHELF_DISTANCE = 2;
    private static final int NAME_SEED = 3 * OFFERS;
    private static final int REFRESH_LEVELS = NAME_SEED + 1;
    private static final int REFRESH_LAPIS = NAME_SEED + 2;

    /**
     * Costs, enchantments, their levels, the seed for the names and the price of other
     * offers, in the order in which clients get them.
     */
    private final int[] data = new int[3 * OFFERS + 3];
    private final int[] sent = new int[this.data.length];

    private final IInventory inputs = new InventoryBasic("Enchant", true, 2) {

        @Override
        public void markDirty() {
            super.markDirty();
            ContainerEnchantingTable.this.onCraftMatrixChanged(this);
        }
    };
    private final EntityPlayer player;
    private final World world;
    private final int x;
    private final int y;
    private final int z;
    private final Random random = new Random();

    public ContainerEnchantingTable(InventoryPlayer inventory, World world, int x, int y, int z) {
        this.player = inventory.player;
        this.world = world;
        this.x = x;
        this.y = y;
        this.z = z;
        this.addSlotToContainer(new Slot(this.inputs, ITEM, 15, 47) {

            @Override
            public int getSlotStackLimit() {
                return 1;
            }
        });
        this.addSlotToContainer(new Slot(this.inputs, LAPIS, 35, 47) {

            @Override
            public boolean isItemValid(ItemStack stack) {
                return isLapis(stack);
            }
        });
        for (int row = 0; row < 3; row++) for (int column = 0; column < 9; column++)
            this.addSlotToContainer(new Slot(inventory, column + row * 9 + 9, 8 + column * 18, 84 + row * 18));
        for (int column = 0; column < 9; column++)
            this.addSlotToContainer(new Slot(inventory, column, 8 + column * 18, 142));
        this.clearOffers();
        this.updateSeed();
        this.data[REFRESH_LEVELS] = world.isRemote ? -1 : WorkstationsConfig.refreshLevels;
        this.data[REFRESH_LAPIS] = WorkstationsConfig.refreshLapis;
    }

    private static boolean isLapis(ItemStack stack) {
        return OreNames.is(stack, "gemLapis");
    }

    public int getCost(int offer) {
        return this.data[offer];
    }

    public int getClue(int offer) {
        return this.data[OFFERS + offer];
    }

    public int getClueLevel(int offer) {
        return this.data[2 * OFFERS + offer];
    }

    public int getNameSeed() {
        return this.data[NAME_SEED];
    }

    /** What other offers cost, negative if they are not for sale. */
    public int getRefreshLevels() {
        return this.data[REFRESH_LEVELS];
    }

    public int getRefreshLapis() {
        return this.data[REFRESH_LAPIS];
    }

    public int getLapis() {
        ItemStack lapis = this.inputs.getStackInSlot(LAPIS);
        return lapis == null ? 0 : lapis.stackSize;
    }

    /** The offers stay the same until the player enchants something, so that nobody can look for better ones. */
    private int getSeed() {
        NBTTagCompound saved = this.player.getEntityData()
            .getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);
        return saved.hasKey(SEED) ? saved.getInteger(SEED) : this.changeSeed();
    }

    private int changeSeed() {
        NBTTagCompound data = this.player.getEntityData();
        NBTTagCompound saved = data.getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);
        int seed = this.player.getRNG()
            .nextInt();
        saved.setInteger(SEED, seed);
        data.setTag(EntityPlayer.PERSISTED_NBT_TAG, saved);
        return seed;
    }

    private void updateSeed() {
        // A window sends only shorts. The names are for the eye, the client must not know the real seed.
        if (!this.world.isRemote) this.data[NAME_SEED] = (short) (this.getSeed() * 31 >> 16);
    }

    private void clearOffers() {
        for (int i = 0; i < OFFERS; i++) {
            this.data[i] = 0;
            this.data[OFFERS + i] = -1;
            this.data[2 * OFFERS + i] = -1;
        }
    }

    @Override
    public void onCraftMatrixChanged(IInventory inventory) {
        if (inventory != this.inputs || this.world.isRemote) return;
        this.clearOffers();
        ItemStack stack = this.inputs.getStackInSlot(ITEM);
        if (stack != null && stack.isItemEnchantable()) {
            int power = (int) this.getPower();
            this.random.setSeed(this.getSeed());
            for (int i = 0; i < OFFERS; i++) {
                int cost = EnchantmentHelper.calcItemStackEnchantability(this.random, i, power, stack);
                this.data[i] = cost < i + 1 ? 0 : cost;
            }
            for (int i = 0; i < OFFERS; i++) {
                if (this.data[i] <= 0) continue;
                List<EnchantmentData> list = this.getEnchantments(stack, i);
                if (list.isEmpty()) continue;
                EnchantmentData clue = list.get(this.random.nextInt(list.size()));
                this.data[OFFERS + i] = clue.enchantmentobj.effectId;
                this.data[2 * OFFERS + i] = clue.enchantmentLevel;
            }
        }
        // Clients hear of it at the end of the tick: in the middle of a shift click they would keep the item twice.
    }

    /** EnchantingTableBlock.isValidBookShelf: every shelf only needs the block between it and the table to be free. */
    private float getPower() {
        float power = 0;
        for (int dx = -SHELF_DISTANCE; dx <= SHELF_DISTANCE; dx++)
            for (int dz = -SHELF_DISTANCE; dz <= SHELF_DISTANCE; dz++) {
                if (Math.abs(dx) != SHELF_DISTANCE && Math.abs(dz) != SHELF_DISTANCE) continue;
                for (int py = this.y; py <= this.y + 1; py++) {
                    int px = this.x + dx / 2;
                    int pz = this.z + dz / 2;
                    if (this.world.getBlock(px, py, pz)
                        .isReplaceable(this.world, px, py, pz))
                        power += ForgeHooks.getEnchantPower(this.world, this.x + dx, py, this.z + dz);
                }
            }
        return power;
    }

    @SuppressWarnings("unchecked")
    private List<EnchantmentData> getEnchantments(ItemStack stack, int offer) {
        this.random.setSeed(this.getSeed() + offer);
        List<EnchantmentData> list = EnchantmentHelper.buildEnchantmentList(this.random, stack, this.data[offer]);
        if (list == null) return new ArrayList<>();
        if (stack.getItem() == Items.book && list.size() > 1) list.remove(this.random.nextInt(list.size()));
        return list;
    }

    public boolean canEnchant(int offer) {
        return this.data[offer] > 0 && this.inputs.getStackInSlot(ITEM) != null
            && (this.player.capabilities.isCreativeMode
                || this.getLapis() > offer && this.player.experienceLevel >= Math.max(offer + 1, this.data[offer]));
    }

    public boolean canRefresh() {
        return this.getRefreshLevels() >= 0 && this.data[0] > 0
            && (this.player.capabilities.isCreativeMode
                || this.getLapis() >= this.getRefreshLapis() && this.player.experienceLevel >= this.getRefreshLevels());
    }

    /** Called with the button that was pressed, on both sides. */
    @Override
    public boolean enchantItem(EntityPlayer player, int button) {
        if (button == REFRESH) {
            if (!this.canRefresh()) return false;
            if (!this.world.isRemote) this.pay(this.getRefreshLevels(), this.getRefreshLapis());
            return true;
        }
        if (button < 0 || button >= OFFERS || !this.canEnchant(button)) return false;
        if (this.world.isRemote) return true;
        ItemStack stack = this.inputs.getStackInSlot(ITEM);
        List<EnchantmentData> enchantments = this.getEnchantments(stack, button);
        if (enchantments.isEmpty()) return true;
        boolean isBook = stack.getItem() == Items.book;
        if (isBook) stack.func_150996_a(Items.enchanted_book);
        for (EnchantmentData enchantment : enchantments) {
            if (isBook) Items.enchanted_book.addEnchantment(stack, enchantment);
            else stack.addEnchantment(enchantment.enchantmentobj, enchantment.enchantmentLevel);
        }
        this.world.playSoundEffect(
            this.x + 0.5D,
            this.y + 0.5D,
            this.z + 0.5D,
            "retromcrenewed:block.enchantment_table.use",
            1,
            this.world.rand.nextFloat() * 0.1F + 0.9F);
        this.pay(button + 1, button + 1);
        return true;
    }

    /** What has been paid gives other offers for the next item. */
    private void pay(int levels, int lapis) {
        this.changeSeed();
        this.updateSeed();
        this.player.addExperienceLevel(-levels);
        if (lapis > 0 && !this.player.capabilities.isCreativeMode) this.inputs.decrStackSize(LAPIS, lapis);
        this.onCraftMatrixChanged(this.inputs);
    }

    @Override
    public void addCraftingToCrafters(ICrafting crafter) {
        super.addCraftingToCrafters(crafter);
        for (int i = 0; i < this.data.length; i++) crafter.sendProgressBarUpdate(this, i, this.data[i]);
    }

    @Override
    public void detectAndSendChanges() {
        super.detectAndSendChanges();
        for (int i = 0; i < this.data.length; i++) {
            if (this.sent[i] == this.data[i]) continue;
            this.sent[i] = this.data[i];
            for (Object crafter : this.crafters) ((ICrafting) crafter).sendProgressBarUpdate(this, i, this.data[i]);
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void updateProgressBar(int index, int value) {
        if (index >= 0 && index < this.data.length) this.data[index] = value;
    }

    @Override
    public void onContainerClosed(EntityPlayer player) {
        super.onContainerClosed(player);
        if (this.world.isRemote) return;
        for (int i = 0; i < this.inputs.getSizeInventory(); i++) {
            ItemStack stack = this.inputs.getStackInSlotOnClosing(i);
            if (stack != null && (!player.isEntityAlive() || !player.inventory.addItemStackToInventory(stack)))
                player.dropPlayerItemWithRandomChoice(stack, false);
        }
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return this.world.getBlock(this.x, this.y, this.z) == Blocks.enchanting_table
            && player.getDistanceSq(this.x + 0.5D, this.y + 0.5D, this.z + 0.5D) <= 64;
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        Slot slot = (Slot) this.inventorySlots.get(index);
        if (!slot.getHasStack()) return null;
        ItemStack stack = slot.getStack();
        ItemStack before = stack.copy();
        if (index < FIRST_PLAYER_SLOT) {
            if (!this.mergeItemStack(stack, FIRST_PLAYER_SLOT, LAST_PLAYER_SLOT, true)) return null;
        } else if (isLapis(stack)) {
            if (!this.mergeItemStack(stack, LAPIS, LAPIS + 1, true)) return null;
        } else {
            Slot item = (Slot) this.inventorySlots.get(ITEM);
            if (item.getHasStack()) return null;
            item.putStack(stack.splitStack(1));
        }
        if (stack.stackSize == 0) slot.putStack(null);
        else slot.onSlotChanged();
        if (stack.stackSize == before.stackSize) return null;
        slot.onPickupFromSlot(player, stack);
        // Merging told the client of a stack with no items left, and the server sends nothing more after a click.
        this.detectAndSendChanges();
        return before;
    }
}
