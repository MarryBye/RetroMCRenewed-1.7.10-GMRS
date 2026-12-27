package com.marrybye.retromcrenewed.modules.end.world;

import java.util.Random;

import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.world.structure.Orientation;
import com.marrybye.retromcrenewed.modules.end.EndBlocks;
import com.marrybye.retromcrenewed.modules.end.entity.EntityShulker;
import com.marrybye.retromcrenewed.modules.village.world.TemplatePiece;
import com.marrybye.retromcrenewed.modules.village.world.VillageLoot;

/** One template of an End city. Must keep its public empty constructor for loading. */
public class EndCityPiece extends TemplatePiece {

    public EndCityPiece() {}

    EndCityPiece(String template, int x, int y, int z, int rotation, boolean overwrite) {
        super("end_city/" + template, x, y, z, rotation, overwrite);
    }

    /** Pieces of the same depth may overlap. */
    void setDepth(int depth) {
        this.componentType = depth;
    }

    @Override
    protected void handleMarker(World world, Random random, int x, int y, int z, String marker) {
        if (marker.startsWith("Chest")) {
            if (world.getTileEntity(x, y - 1, z) instanceof IInventory chest)
                VillageLoot.fillFrom(chest, random, "chests/end_city_treasure");
        } else if (marker.startsWith("Sentry")) {
            EntityShulker shulker = new EntityShulker(world);
            shulker.setPosition(x + 0.5D, y, z + 0.5D);
            world.spawnEntityInWorld(shulker);
        } else if (marker.startsWith("Elytra")) {
            int facing = Orientation.SOUTH + this.getRotation() & 3;
            // 1.7.10 wants the block that holds the frame.
            EntityItemFrame frame = new EntityItemFrame(
                world,
                x - Orientation.stepX(facing),
                y,
                z - Orientation.stepZ(facing),
                facing);
            frame.setDisplayedItem(new ItemStack(EndBlocks.elytra));
            world.spawnEntityInWorld(frame);
        }
    }
}
