package com.marrybye.retromcrenewed.modules.nether.block;

import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.modules.nether.NetherBlocks;
import com.marrybye.retromcrenewed.modules.nether.item.ItemLodestoneCompass;

/** A compass that touches it points to it from then on. */
public class BlockLodestone extends BlockNether {

    public BlockLodestone() {
        super("lodestone", Material.rock, 3.5F, 3.5F);
        this.sound("lodestone");
        this.textures("lodestone_top", "lodestone_side", "lodestone_top");
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        ItemStack held = player.getHeldItem();
        if (held == null || held.getItem() != Items.compass && held.getItem() != NetherBlocks.lodestoneCompass)
            return false;
        if (world.isRemote) return true;
        world
            .playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, RetroMCRenewed.MODID + ":item.lodestone_compass.lock", 1, 1);
        ItemStack compass = ItemLodestoneCompass.create(held, world, x, y, z);
        if (!player.capabilities.isCreativeMode && --held.stackSize <= 0)
            player.inventory.setInventorySlotContents(player.inventory.currentItem, compass);
        else if (!player.inventory.addItemStackToInventory(compass))
            player.dropPlayerItemWithRandomChoice(compass, false);
        player.inventoryContainer.detectAndSendChanges();
        return true;
    }
}
