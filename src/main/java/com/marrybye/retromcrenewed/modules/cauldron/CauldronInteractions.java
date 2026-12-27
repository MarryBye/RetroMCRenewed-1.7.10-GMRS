package com.marrybye.retromcrenewed.modules.cauldron;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.block.Cauldrons;
import com.marrybye.retromcrenewed.common.item.ModernItems;
import com.marrybye.retromcrenewed.modules.potions.PotionItems;

/**
 * {@code CauldronInteractions} of 26.4 and the potions of Bedrock Edition. Shulker boxes and banners wash themselves.
 */
public final class CauldronInteractions {

    private static final int ARROWS = 16;

    private final World world;
    private final int x;
    private final int y;
    private final int z;
    private final EntityPlayer player;
    private final ItemStack held;
    private final int content;
    private final int level;

    private CauldronInteractions(World world, int x, int y, int z, EntityPlayer player, ItemStack held) {
        this.world = world;
        this.x = x;
        this.y = y;
        this.z = z;
        this.player = player;
        this.held = held;
        int meta = world.getBlockMetadata(x, y, z);
        this.level = Cauldrons.getLevel(meta);
        this.content = this.level == 0 ? Cauldrons.WATER : Cauldrons.getContent(meta);
    }

    /** On the server. @return whether the item in the hand did something */
    public static boolean use(World world, int x, int y, int z, EntityPlayer player) {
        ItemStack held = player.getCurrentEquippedItem();
        return held != null && new CauldronInteractions(world, x, y, z, player, held).use();
    }

    private boolean use() {
        Item item = this.held.getItem();
        if (item == Items.water_bucket) return this.emptyBucket(Cauldrons.WATER, "empty");
        if (item == Items.lava_bucket) return this.emptyBucket(Cauldrons.LAVA, "empty_lava");
        if (ModernItems.is(this.held, "powder_snow_bucket"))
            return this.emptyBucket(Cauldrons.POWDER_SNOW, "empty_powder_snow");
        if (item == Items.bucket) return this.fillBucket();
        if (item == Items.glass_bottle) return this.fillBottle();
        if (item == Items.potionitem && this.held.getItemDamage() == 0 && !this.held.hasTagCompound())
            return this.addWater();
        if (item == Items.potionitem || item == PotionItems.lingeringPotion) return this.addPotion();
        if (item == Items.arrow) return this.dipArrows();
        return this.wash();
    }

    private boolean emptyBucket(int newContent, String sound) {
        // In water nothing else stays inside, but the bucket is not poured out beside the cauldron either.
        if (newContent != Cauldrons.WATER && CauldronContent.isUnderWater(this.world, this.x, this.y, this.z))
            return true;
        this.replaceHeld(1, new ItemStack(Items.bucket));
        Cauldrons.set(this.world, this.x, this.y, this.z, newContent, Cauldrons.FULL);
        this.playSound("item.bucket." + sound);
        return true;
    }

    private boolean fillBucket() {
        if (this.level < Cauldrons.FULL || this.content == Cauldrons.POTION) return false;
        switch (this.content) {
            case Cauldrons.LAVA:
                this.replaceHeld(1, new ItemStack(Items.lava_bucket));
                this.playSound("item.bucket.fill_lava");
                break;
            case Cauldrons.POWDER_SNOW:
                this.replaceHeld(1, ModernItems.find("powder_snow_bucket", 1));
                this.playSound("item.bucket.fill_powder_snow");
                break;
            default:
                this.replaceHeld(1, new ItemStack(Items.water_bucket));
                this.playSound("item.bucket.fill");
        }
        Cauldrons.set(this.world, this.x, this.y, this.z, Cauldrons.WATER, 0);
        return true;
    }

    private boolean fillBottle() {
        if (this.level == 0) return false;
        if (this.content == Cauldrons.WATER) {
            this.replaceHeld(1, new ItemStack(Items.potionitem));
            Cauldrons.set(this.world, this.x, this.y, this.z, Cauldrons.WATER, this.level - 1);
        } else {
            TileEntityCauldron tile = this.getPotion();
            if (tile == null) return false;
            this.replaceHeld(
                1,
                tile.getPotion()
                    .copy());
            this.setPotion(tile.getPotion(), TileEntityCauldron.takeBottle(tile.getPortions()));
        }
        this.playSound("item.bottle.fill");
        return true;
    }

    private boolean addWater() {
        if (this.content != Cauldrons.WATER || this.level == Cauldrons.FULL) return false;
        this.replaceHeld(1, new ItemStack(Items.glass_bottle));
        Cauldrons.set(this.world, this.x, this.y, this.z, Cauldrons.WATER, this.level + 1);
        this.playSound("item.bottle.empty");
        return true;
    }

    /** Different potions do not mix. In Bedrock Edition both would be lost. */
    private boolean addPotion() {
        TileEntityCauldron tile = this.getPotion();
        if (tile == null ? this.level > 0
            : tile.getPortions() == TileEntityCauldron.FULL || !this.held.isItemEqual(tile.getPotion())
                || !ItemStack.areItemStackTagsEqual(this.held, tile.getPotion())) {
            return false;
        }
        ItemStack potion = this.held.copy();
        this.replaceHeld(1, new ItemStack(Items.glass_bottle));
        this.setPotion(potion, TileEntityCauldron.addBottle(tile == null ? 0 : tile.getPortions()));
        this.playSound("item.bottle.empty");
        return true;
    }

    private boolean dipArrows() {
        TileEntityCauldron tile = this.getPotion();
        if (tile == null) return false;
        int count = Math.min(this.held.stackSize, ARROWS);
        ItemStack potion = tile.getPotion();
        this.replaceHeld(count, PotionItems.dipArrows(potion, count));
        this.setPotion(potion, tile.getPortions() - 1);
        this.playSound("item.bottle.fill");
        return true;
    }

    private boolean wash() {
        if (this.level == 0 || this.content != Cauldrons.WATER
            || !(this.held.getItem() instanceof ItemArmor armor)
            || !armor.hasColor(this.held)) return false;
        armor.removeColor(this.held);
        Cauldrons.set(this.world, this.x, this.y, this.z, Cauldrons.WATER, this.level - 1);
        return true;
    }

    private TileEntityCauldron getPotion() {
        return this.level > 0 && this.content == Cauldrons.POTION
            && this.world.getTileEntity(this.x, this.y, this.z) instanceof TileEntityCauldron tile
            && tile.getPotion() != null ? tile : null;
    }

    private void setPotion(ItemStack potion, int portions) {
        CauldronContent.setPotion(this.world, this.x, this.y, this.z, potion, portions);
    }

    /** {@code ItemUtils.createFilledResult}: in creative mode nothing is used up, and the result is only given once. */
    private void replaceHeld(int count, ItemStack result) {
        if (this.player.capabilities.isCreativeMode) {
            if (!this.player.inventory.hasItemStack(result)) this.player.inventory.addItemStackToInventory(result);
            return;
        }
        this.held.stackSize -= count;
        if (this.held.stackSize <= 0) {
            this.player.inventory.setInventorySlotContents(this.player.inventory.currentItem, result);
        } else if (!this.player.inventory.addItemStackToInventory(result)) {
            this.player.dropPlayerItemWithRandomChoice(result, false);
        }
    }

    private void playSound(String sound) {
        this.world.playSoundEffect(this.x + 0.5D, this.y + 0.5D, this.z + 0.5D, "retromcrenewed:" + sound, 1.0F, 1.0F);
    }
}
