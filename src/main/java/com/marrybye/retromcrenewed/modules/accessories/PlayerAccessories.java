package com.marrybye.retromcrenewed.modules.accessories;

import java.util.Arrays;
import java.util.Locale;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.IExtendedEntityProperties;

import com.marrybye.retromcrenewed.modules.accessories.baubles.Baubles;
import com.marrybye.retromcrenewed.modules.accessories.network.AccessoriesNetwork;
import com.marrybye.retromcrenewed.modules.accessories.network.WornItems;

/**
 * What a player wears besides the armour, and what of it is hidden. One number stands for each place: first the
 * armour that is only looked at, then {@link WornSlot}, then the slots of Baubles.
 */
public class PlayerAccessories implements IExtendedEntityProperties, IInventory {

    public static final String IDENTIFIER = "retromcrenewed.accessories";
    public static final int FIRST_WORN = BodyPart.values().length;
    public static final int FIRST_BAUBLE = FIRST_WORN + WornSlot.values().length;
    /** All places, whether the player has them or not. */
    public static final int SIZE = FIRST_BAUBLE + Baubles.MAX_SLOTS;

    private static final String ITEMS = "Items";
    private static final String HIDDEN = "Hidden";
    /** How many places were before those of Baubles when it was saved; new ones move the others. */
    private static final String PLACES = "Places";
    private static final int OLD_PLACES = 9;
    private static final String IMPORTED = "ImportedBaubles";

    private final ItemStack[] stacks = new ItemStack[FIRST_BAUBLE];
    /** The inventory of Baubles, unless that mod keeps it itself. */
    public Object baubles;
    /** Things of our own Baubles that the installed one has not taken over yet, or null. */
    private NBTTagList left;
    /** A bit for each place; those of the first four are for the armour itself. */
    private long hidden;
    private boolean imported;
    private EntityPlayer player;
    /** What the clients know. */
    private final ItemStack[] sent = new ItemStack[SIZE];
    private long sentHidden;
    private boolean isScoping;
    private boolean sentScoping;
    /** What the hand has just run out of, or null. */
    Supplies usedUp;
    /** Ticks since something without its belt came back. */
    private int beltWait;

    public static PlayerAccessories get(EntityPlayer player) {
        return (PlayerAccessories) player.getExtendedProperties(IDENTIFIER);
    }

    @Override
    public void init(Entity entity, World world) {
        this.player = (EntityPlayer) entity;
    }

    public ItemStack getCosmetic(BodyPart part) {
        return this.stacks[part.ordinal()];
    }

    public ItemStack get(WornSlot slot) {
        return this.stacks[FIRST_WORN + slot.ordinal()];
    }

    public void set(WornSlot slot, ItemStack stack) {
        this.stacks[FIRST_WORN + slot.ordinal()] = stack;
    }

    /** The item if others may see it. */
    public ItemStack getShown(WornSlot slot) {
        return isHidden(FIRST_WORN + slot.ordinal()) ? null : get(slot);
    }

    public boolean isHidden(int place) {
        return (this.hidden >> place & 1L) != 0;
    }

    public void setHidden(int place, boolean isHidden) {
        long bit = 1L << place;
        this.hidden = isHidden ? this.hidden | bit : this.hidden & ~bit;
    }

    public long getHidden() {
        return this.hidden;
    }

    public void setHidden(long places) {
        this.hidden = places;
    }

    /** Whether the player looks through the worn spyglass. */
    public boolean isScoping() {
        return this.isScoping && get(WornSlot.SPYGLASS) != null;
    }

    public void setScoping(boolean isScoping) {
        this.isScoping = isScoping;
    }

    /** The item of any place. Baubles sends its own ones if it is installed, so they are not among them then. */
    public ItemStack getOwn(int place) {
        if (place < FIRST_BAUBLE) return this.stacks[place];
        if (Baubles.INSTALLED) return null;
        ItemStack[] worn = Baubles.getStacks(this.player);
        return place - FIRST_BAUBLE < worn.length ? worn[place - FIRST_BAUBLE] : null;
    }

    public void setOwn(int place, ItemStack stack) {
        if (place < FIRST_BAUBLE) {
            this.stacks[place] = stack;
            return;
        }
        IInventory inventory = Baubles.INSTALLED ? null : Baubles.getInventory(this.player);
        int slot = place - FIRST_BAUBLE;
        if (inventory == null || slot >= inventory.getSizeInventory()
            || ItemStack.areItemStacksEqual(inventory.getStackInSlot(slot), stack)) return;
        inventory.setInventorySlotContents(slot, stack);
    }

    /** Tells the player and those who see them what has changed since the last time. */
    void sendChanges(EntityPlayerMP user) {
        WornItems message = null;
        for (int place = 0; place < SIZE; place++) {
            ItemStack stack = getOwn(place);
            if (ItemStack.areItemStacksEqual(stack, this.sent[place])) continue;
            this.sent[place] = ItemStack.copyItemStack(stack);
            if (message == null) message = new WornItems(this.player);
            message.add(place, this.sent[place]);
        }
        if (message == null && (this.hidden != this.sentHidden || isScoping() != this.sentScoping))
            message = new WornItems(this.player);
        if (message == null) return;
        this.sentHidden = this.hidden;
        this.sentScoping = isScoping();
        AccessoriesNetwork.INSTANCE.sendTo(message, user);
        ((WorldServer) user.worldObj).getEntityTracker()
            .func_151247_a(user, AccessoriesNetwork.INSTANCE.getPacketFrom(message));
    }

    void sendAll(EntityPlayerMP to) {
        WornItems message = new WornItems(this.player);
        for (int place = 0; place < SIZE; place++) {
            ItemStack stack = getOwn(place);
            if (stack != null || to == this.player) message.add(place, ItemStack.copyItemStack(stack));
        }
        AccessoriesNetwork.INSTANCE.sendTo(message, to);
    }

    /** Whether something that was lost can be worn there again. */
    boolean isFreeFor(EntityPlayer player, int place, ItemStack stack) {
        if (getOwn(place) != null) return false;
        if (place < FIRST_WORN) return AccessoriesConfig.cosmeticArmor && stack.getItem()
            .isValidArmor(stack, place, player);
        if (!AccessoriesConfig.accessories) return false;
        if (place < FIRST_BAUBLE) {
            WornSlot slot = WornSlot.values()[place - FIRST_WORN];
            return slot != WornSlot.RIGHT_BUNDLE && !isMissingBelt(place) && slot.items.test(stack);
        }
        return !Baubles.INSTALLED && Baubles.fits(player, place - FIRST_BAUBLE, stack);
    }

    boolean isMissingBelt(int place) {
        return place >= FIRST_WORN && place < FIRST_BAUBLE
            && WornSlot.values()[place - FIRST_WORN].isOnBelt()
            && get(WornSlot.BELT) == null;
    }

    /** Whether the time is not over yet. It begins again afterwards. */
    boolean waitForBelt(int ticks) {
        this.beltWait = this.beltWait < ticks ? this.beltWait + 1 : 0;
        return this.beltWait > 0;
    }

    /** Everything goes to the player who comes back; what was dropped is gone already. */
    public void copyFrom(PlayerAccessories old) {
        NBTTagCompound tag = new NBTTagCompound();
        old.saveNBTData(tag);
        loadNBTData(tag);
    }

    /** The file of Baubles is read once, in a world that was played with it. */
    public boolean startImport() {
        boolean isFirst = !this.imported;
        this.imported = true;
        return isFirst;
    }

    @Override
    public void saveNBTData(NBTTagCompound entity) {
        NBTTagCompound tag = new NBTTagCompound();
        NBTTagList items = new NBTTagList();
        for (int slot = 0; slot < this.stacks.length; slot++) {
            if (this.stacks[slot] == null) continue;
            NBTTagCompound item = this.stacks[slot].writeToNBT(new NBTTagCompound());
            item.setString("Slot", getKey(slot));
            items.appendTag(item);
        }
        tag.setTag(ITEMS, items);
        tag.setLong(HIDDEN, this.hidden);
        tag.setByte(PLACES, (byte) FIRST_BAUBLE);
        // The installed Baubles writes its file, which is to be read again when it is gone.
        tag.setBoolean(IMPORTED, this.imported && !Baubles.INSTALLED);
        Baubles.save(this.player, tag);
        if (this.left != null) tag.setTag(Baubles.ITEMS, this.left);
        entity.setTag(IDENTIFIER, tag);
    }

    @Override
    public void loadNBTData(NBTTagCompound entity) {
        NBTTagCompound tag = entity.getCompoundTag(IDENTIFIER);
        Arrays.fill(this.stacks, null);
        NBTTagList items = tag.getTagList(ITEMS, 10);
        for (int i = 0; i < items.tagCount(); i++) {
            NBTTagCompound item = items.getCompoundTagAt(i);
            for (int slot = 0; slot < this.stacks.length; slot++) {
                if (getKey(slot).equals(item.getString("Slot"))) {
                    this.stacks[slot] = ItemStack.loadItemStackFromNBT(item);
                }
            }
        }
        long hiddenPlaces = tag.getLong(HIDDEN);
        int places = tag.hasKey(PLACES) ? tag.getByte(PLACES) : OLD_PLACES;
        this.hidden = hiddenPlaces & (1L << places) - 1 | hiddenPlaces >>> places << FIRST_BAUBLE;
        this.imported = tag.getBoolean(IMPORTED);
        Baubles.load(this.player, tag);
        this.left = Baubles.getLeft(tag);
    }

    /** When the player has joined, and Baubles has read its file. */
    void moveLeft() {
        if (this.left == null) return;
        Baubles.moveLeft(this.player, this.left);
        this.left = null;
    }

    private static String getKey(int slot) {
        return slot < FIRST_WORN ? "cosmetic_" + BodyPart.values()[slot].name()
            .toLowerCase(Locale.ENGLISH) : WornSlot.values()[slot - FIRST_WORN].getName();
    }

    /** Also for the slots of Baubles, which our file does not have. */
    static String getPlaceName(int slot) {
        return slot < FIRST_BAUBLE ? getKey(slot) : "bauble_" + (slot - FIRST_BAUBLE);
    }

    /** Or -1. */
    static int findPlace(String name) {
        for (int slot = 0; slot < SIZE; slot++) if (getPlaceName(slot).equals(name)) return slot;
        return -1;
    }

    @Override
    public int getSizeInventory() {
        return this.stacks.length;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return this.stacks[slot];
    }

    @Override
    public ItemStack decrStackSize(int slot, int count) {
        ItemStack stack = this.stacks[slot];
        if (stack == null) return null;
        if (stack.stackSize > count) return stack.splitStack(count);
        this.stacks[slot] = null;
        return stack;
    }

    @Override
    public ItemStack getStackInSlotOnClosing(int slot) {
        return null;
    }

    @Override
    public void setInventorySlotContents(int slot, ItemStack stack) {
        this.stacks[slot] = stack;
    }

    @Override
    public String getInventoryName() {
        return IDENTIFIER;
    }

    @Override
    public boolean hasCustomInventoryName() {
        return false;
    }

    @Override
    public int getInventoryStackLimit() {
        return 1;
    }

    @Override
    public void markDirty() {}

    @Override
    public boolean isUseableByPlayer(EntityPlayer user) {
        return true;
    }

    @Override
    public void openInventory() {}

    @Override
    public void closeInventory() {}

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        return true;
    }
}
