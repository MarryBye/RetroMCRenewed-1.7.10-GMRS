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
    private static final String DROPPED = "Dropped";
    private static final String DROPPED_ARMOR = "DroppedArmor";

    private final ItemStack[] stacks = new ItemStack[FIRST_BAUBLE];
    /** Worn items dropped on death, re-equipped when recovered from drops or a grave. */
    private final ItemStack[] dropped = new ItemStack[SIZE];
    private int droppedCount;
    /** Bitmask of {@link BodyPart} slots that held regular armour when the player died. */
    private int droppedRealArmor;
    private int pendingRealArmor;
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

    public boolean hasDropped() {
        return this.droppedCount > 0;
    }

    /** Records which vanilla armour slots were occupied right before {@code dropAllItems()} clears them. */
    public void recordRealArmor(int mask) {
        this.pendingRealArmor = mask;
    }

    /** Remembers an item dropped from {@code place} so picking it up (or recovering a grave) puts it back. */
    public void rememberDrop(int place, ItemStack stack) {
        if (stack == null || place < 0 || place >= SIZE) return;
        if (this.dropped[place] == null) this.droppedCount++;
        this.dropped[place] = stack.copy();
        this.dropped[place].stackSize = 1;
        if (place < FIRST_WORN) {
            int bit = 1 << place;
            if ((this.pendingRealArmor & bit) != 0) this.droppedRealArmor |= bit;
            else this.droppedRealArmor &= ~bit;
        }
    }

    public ItemStack getDropped(int place) {
        return place >= 0 && place < SIZE ? this.dropped[place] : null;
    }

    private void clearDropped(int place) {
        if (this.dropped[place] == null) return;
        this.dropped[place] = null;
        this.droppedCount--;
        if (place < FIRST_WORN) this.droppedRealArmor &= ~(1 << place);
    }

    /**
     * Tries to equip one item from a picked-up stack directly into the accessory or cosmetic slot it dropped from.
     *
     * @return true if one item was consumed and equipped
     */
    public boolean tryRestorePickup(EntityPlayer player, ItemStack picked) {
        if (this.droppedCount <= 0 || picked == null || picked.stackSize <= 0) return false;
        int beltPlace = FIRST_WORN + WornSlot.BELT.ordinal();
        if (tryRestorePickupPlace(player, beltPlace, picked)) return true;
        for (int place = 0; place < SIZE; place++) {
            if (place != beltPlace && tryRestorePickupPlace(player, place, picked)) return true;
        }
        return false;
    }

    private boolean tryRestorePickupPlace(EntityPlayer player, int place, ItemStack picked) {
        ItemStack expected = this.dropped[place];
        if (expected == null) return false;
        if (getOwn(place) != null) {
            clearDropped(place);
            return false;
        }
        if (!matchesDropped(expected, picked) || !canAutoEquip(player, place, picked)) return false;
        setOwn(place, picked.splitStack(1));
        clearDropped(place);
        return true;
    }

    /**
     * Restores dropped cosmetic armour and accessories that a grave mod placed back into the player's inventory (or
     * into an empty vanilla armour slot when the player was not wearing real armour there at death).
     *
     * @return true if any item was moved into its worn slot
     */
    public boolean restoreFromInventory(EntityPlayer player) {
        if (this.droppedCount <= 0) return false;
        boolean changed = false;
        // Restore the belt first so items hanging on it (lantern, bundle) see an available slot on the same tick.
        int beltPlace = FIRST_WORN + WornSlot.BELT.ordinal();
        changed |= restorePlaceFromInventory(player, beltPlace);
        for (int place = 0; place < SIZE; place++) {
            if (place != beltPlace) changed |= restorePlaceFromInventory(player, place);
        }
        return changed;
    }

    private boolean restorePlaceFromInventory(EntityPlayer player, int place) {
        ItemStack expected = this.dropped[place];
        if (expected == null) return false;
        if (getOwn(place) != null) {
            clearDropped(place);
            return false;
        }
        ItemStack[] main = player.inventory.mainInventory;
        for (int i = 0; i < main.length; i++) {
            ItemStack candidate = main[i];
            if (candidate == null || !matchesDropped(expected, candidate) || !canAutoEquip(player, place, candidate))
                continue;
            setOwn(place, candidate.splitStack(1));
            if (candidate.stackSize <= 0) main[i] = null;
            clearDropped(place);
            player.inventory.markDirty();
            return true;
        }
        // Grave mods that auto-equip any armour into empty vanilla armour slots can misplace cosmetic armour when the
        // player had no regular armour in that slot at death.
        if (place < FIRST_WORN && (this.droppedRealArmor & 1 << place) == 0) {
            int armorIndex = BodyPart.values()[place].getArmorIndex();
            ItemStack worn = player.inventory.armorInventory[armorIndex];
            if (worn != null && matchesDropped(expected, worn) && canAutoEquip(player, place, worn)) {
                setOwn(place, worn.splitStack(1));
                if (worn.stackSize <= 0) player.inventory.armorInventory[armorIndex] = null;
                clearDropped(place);
                player.inventory.markDirty();
                return true;
            }
        }
        return false;
    }

    private boolean canAutoEquip(EntityPlayer player, int place, ItemStack stack) {
        if (place < FIRST_WORN) {
            return AccessoriesConfig.cosmeticArmor && stack.getItem()
                .isValidArmor(stack, place, player);
        }
        if (place < FIRST_BAUBLE) {
            if (!AccessoriesConfig.accessories) return false;
            WornSlot slot = WornSlot.values()[place - FIRST_WORN];
            if (slot == WornSlot.RIGHT_BUNDLE) return false;
            if (slot.isOnBelt() && get(WornSlot.BELT) == null) return false;
            return slot.items.test(stack);
        }
        if (Baubles.INSTALLED || !AccessoriesConfig.accessories) return false;
        return Baubles.fits(player, place - FIRST_BAUBLE, stack);
    }

    private static boolean matchesDropped(ItemStack expected, ItemStack candidate) {
        return candidate.stackSize >= 1 && expected.getItem() == candidate.getItem()
            && expected.getItemDamage() == candidate.getItemDamage()
            && ItemStack.areItemStackTagsEqual(expected, candidate);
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
        if (this.droppedCount > 0) {
            NBTTagList lost = new NBTTagList();
            for (int slot = 0; slot < this.dropped.length; slot++) {
                if (this.dropped[slot] == null) continue;
                NBTTagCompound item = this.dropped[slot].writeToNBT(new NBTTagCompound());
                item.setString("Slot", getDroppedKey(slot));
                lost.appendTag(item);
            }
            tag.setTag(DROPPED, lost);
            tag.setByte(DROPPED_ARMOR, (byte) this.droppedRealArmor);
        }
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
        Arrays.fill(this.dropped, null);
        this.droppedCount = 0;
        NBTTagList lost = tag.getTagList(DROPPED, 10);
        for (int i = 0; i < lost.tagCount(); i++) {
            NBTTagCompound item = lost.getCompoundTagAt(i);
            String key = item.getString("Slot");
            for (int slot = 0; slot < this.dropped.length; slot++) {
                if (getDroppedKey(slot).equals(key)) {
                    ItemStack stack = ItemStack.loadItemStackFromNBT(item);
                    if (stack != null) {
                        this.dropped[slot] = stack;
                        this.droppedCount++;
                    }
                    break;
                }
            }
        }
        this.droppedRealArmor = this.droppedCount > 0 ? tag.getByte(DROPPED_ARMOR) & 15 : 0;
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

    private static String getDroppedKey(int slot) {
        return slot < FIRST_BAUBLE ? getKey(slot) : "bauble_" + (slot - FIRST_BAUBLE);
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
