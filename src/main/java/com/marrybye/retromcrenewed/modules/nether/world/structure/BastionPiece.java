package com.marrybye.retromcrenewed.modules.nether.world.structure;

import net.minecraft.entity.EntityLiving;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.modules.nether.entity.EntityHoglin;
import com.marrybye.retromcrenewed.modules.nether.entity.EntityPiglin;
import com.marrybye.retromcrenewed.modules.nether.entity.EntityPiglinBrute;
import com.marrybye.retromcrenewed.modules.village.item.VillageItems;
import com.marrybye.retromcrenewed.modules.village.world.JigsawLayout;
import com.marrybye.retromcrenewed.modules.village.world.VillagePiece;

/** One template of a bastion remnant. Must keep its public empty constructor for loading. */
public class BastionPiece extends VillagePiece {

    public BastionPiece() {}

    BastionPiece(JigsawLayout.Part part) {
        super(part.element, part.x, part.y, part.z, part.rotation, part.box);
    }

    /** Bastions clear the netherrack out of their rooms. */
    @Override
    protected boolean placesAir() {
        return true;
    }

    @Override
    protected String getLootFolder() {
        return "chests/";
    }

    @Override
    protected int getStartHeight() {
        return MapGenBastion.START_HEIGHT;
    }

    @Override
    protected void spawnResident(World world, double x, double y, double z, NBTTagCompound tag) {
        EntityLiving mob = create(world, tag);
        if (mob == null) return;
        mob.setLocationAndAngles(x, y, z, world.rand.nextFloat() * 360, 0);
        mob.func_110163_bv();
        world.spawnEntityInWorld(mob);
    }

    private static EntityLiving create(World world, NBTTagCompound tag) {
        switch (tag.getString("id")) {
            case "minecraft:hoglin": {
                EntityHoglin hoglin = new EntityHoglin(world);
                hoglin.setCannotBeHunted(tag.getBoolean("CannotBeHunted"));
                return hoglin;
            }
            case "minecraft:piglin_brute": {
                EntityPiglinBrute brute = new EntityPiglinBrute(world);
                brute.setCurrentItemOrArmor(0, new ItemStack(Items.golden_axe));
                return brute;
            }
            case "minecraft:piglin": {
                EntityPiglin piglin = new EntityPiglin(world);
                String weapon = tag.getCompoundTag("equipment")
                    .getCompoundTag("mainhand")
                    .getString("id");
                piglin.setCurrentItemOrArmor(
                    0,
                    weapon.endsWith("crossbow") ? VillageItems.createCrossbow(1) : new ItemStack(Items.golden_sword));
                piglin.wearRandomArmor();
                piglin.setCannotHunt(tag.getBoolean("CannotHunt"));
                return piglin;
            }
            default:
                return null;
        }
    }
}
