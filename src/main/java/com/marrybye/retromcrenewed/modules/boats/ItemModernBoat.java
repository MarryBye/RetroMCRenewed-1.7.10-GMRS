package com.marrybye.retromcrenewed.modules.boats;

import net.minecraft.block.BlockDispenser;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.item.ItemVariants;
import com.marrybye.retromcrenewed.common.registry.BoatWoods;

/** All boats but the one of oak, which is that of 1.7.10. */
public class ItemModernBoat extends ItemVariants {

    private static final String[] NAMES = ("oak_chest_boat spruce_boat spruce_chest_boat birch_boat birch_chest_boat "
        + "jungle_boat jungle_chest_boat acacia_boat acacia_chest_boat dark_oak_boat dark_oak_chest_boat mangrove_boat "
        + "mangrove_chest_boat cherry_boat cherry_chest_boat poplar_boat poplar_chest_boat bamboo_raft bamboo_chest_raft "
        + "pale_oak_boat pale_oak_chest_boat").split(" ");

    ItemModernBoat() {
        super("boats", CreativeTabs.tabTransport, NAMES);
        this.setMaxStackSize(1);
        BlockDispenser.dispenseBehaviorRegistry.putObject(this, new DispenseBoat());
    }

    ItemStack add(BoatWoods.Wood wood, boolean chest) {
        String name = wood.name + (chest ? "_chest" : "") + (wood.raft ? "_raft" : "_boat");
        return this.add(name, name);
    }

    boolean hasChest(ItemStack stack) {
        return this.getName(stack.getItemDamage())
            .contains("_chest_");
    }

    BoatWoods.Wood getWood(ItemStack stack) {
        return BoatWoods.get(
            this.getName(stack.getItemDamage())
                .replaceFirst("(_chest)?_(boat|raft)$", ""));
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        return BoatPlacing.use(stack, world, player, this.getWood(stack), this.hasChest(stack));
    }
}
