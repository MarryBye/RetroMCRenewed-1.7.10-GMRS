package com.marrybye.retromcrenewed.modules.caves.item;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.modules.caves.CaveItems;
import com.marrybye.retromcrenewed.modules.caves.entity.EntityAxolotl;
import com.marrybye.retromcrenewed.modules.ocean.item.ItemFishBucket;

/** Water bucket with an axolotl; keeps its colour, age, health and name. */
public class ItemAxolotlBucket extends ItemFishBucket {

    private static final String DATA = "AxolotlData";

    public ItemAxolotlBucket() {
        super("axolotl_bucket");
    }

    public static ItemStack fill(EntityAxolotl axolotl) {
        ItemStack stack = new ItemStack(CaveItems.axolotlBucket);
        NBTTagCompound data = new NBTTagCompound();
        axolotl.writeBucketData(data);
        stack.setTagInfo(DATA, data);
        return stack;
    }

    @Override
    protected void spawnMob(World world, ItemStack stack, int x, int y, int z) {
        EntityAxolotl axolotl = new EntityAxolotl(world);
        if (stack.hasTagCompound() && stack.getTagCompound()
            .hasKey(DATA)) {
            axolotl.readBucketData(
                stack.getTagCompound()
                    .getCompoundTag(DATA));
        } else {
            axolotl.setVariant(EntityAxolotl.randomCommonVariant(world.rand));
        }
        axolotl.setFromBucket(true);
        axolotl.setLocationAndAngles(x + 0.5D, y + 0.2D, z + 0.5D, world.rand.nextFloat() * 360.0F, 0.0F);
        world.spawnEntityInWorld(axolotl);
        world.playSoundAtEntity(axolotl, "retromcrenewed:item.bucket.empty_axolotl", 1.0F, 1.0F);
    }
}
