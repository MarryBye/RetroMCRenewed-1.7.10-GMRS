package com.marrybye.retromcrenewed.modules.carry;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;

import net.minecraft.block.Block;
import net.minecraft.block.BlockChest;
import net.minecraft.block.material.Material;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.InventoryLargeChest;
import net.minecraft.inventory.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import org.junit.Test;

import com.marrybye.retromcrenewed.api.carry.CarriableBlocks;
import com.marrybye.retromcrenewed.modules.carry.network.RulesMessage;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;

public class CarryTest {

    private static final class TestBlock extends Block {

        TestBlock() {
            super(Material.wood);
        }
    }

    private static final class TestChest extends BlockChest {

        TestChest() {
            super(0);
        }
    }

    private static CarryRules rules(boolean isEnabled, String others, String forbidden) {
        return new CarryRules(isEnabled, false, new String[] { others }, new String[] { forbidden });
    }

    @Test
    public void chestsOfEveryModAreCarriedUnlessForbidden() {
        Block chest = new TestChest();
        assertTrue(rules(true, "", "").allows(chest, "other:chest"));
        assertFalse(rules(false, "", "").allows(chest, "other:chest"));
        assertFalse(rules(true, "", "other:chest").allows(chest, "other:chest"));
        assertFalse(rules(true, "", "chest").allows(chest, "minecraft:chest"));
        assertTrue(rules(true, "", "chest").allows(chest, "other:chest"));
    }

    @Test
    public void otherBlocksNeedTheListOrTheApi() {
        Block block = new TestBlock();
        assertFalse(rules(true, "", "").allows(block, "other:box"));
        assertTrue(rules(true, "Other:Box", "").allows(block, "other:box"));
        assertFalse(rules(true, "other:box", "other:box").allows(block, "other:box"));
        Block added = new TestBlock();
        CarriableBlocks.add(added);
        assertTrue(rules(true, "", "").allows(added, "other:added"));
        assertFalse(rules(true, "", "").allows(block, "other:box"));
    }

    @Test
    public void theClientGetsTheRulesOfTheServer() {
        RulesMessage sent = new RulesMessage(
            new CarryRules(true, true, new String[] { "a:b", "c:d" }, new String[] { "e:f" }));
        ByteBuf buffer = Unpooled.buffer();
        sent.toBytes(buffer);
        RulesMessage received = new RulesMessage();
        received.fromBytes(buffer);
        assertTrue(received.getRules().isEnabled);
        assertTrue(received.getRules().machines);
        assertArrayEquals(new String[] { "a:b", "c:d" }, received.getRules().others);
        assertArrayEquals(new String[] { "e:f" }, received.getRules().forbidden);
    }

    @Test
    public void aChestIsOpenAlsoAsHalfOfADoubleOne() {
        InventoryBasic half = new InventoryBasic("half", false, 27);
        InventoryBasic other = new InventoryBasic("other", false, 27);
        InventoryBasic third = new InventoryBasic("third", false, 27);
        Slot single = new Slot(half, 0, 0, 0);
        Slot large = new Slot(new InventoryLargeChest("both", half, other), 30, 0, 0);
        assertTrue(Carrying.isShown(Collections.singleton(single), half));
        assertTrue(Carrying.isShown(Collections.singleton(large), half));
        assertTrue(Carrying.isShown(Collections.singleton(large), other));
        assertFalse(Carrying.isShown(Arrays.asList(single, large), third));
    }

    /** What is carried must not change when the block at its place does. */
    @Test
    public void theTileIsCopiedForItsNewPlace() {
        NBTTagCompound tile = new NBTTagCompound();
        tile.setInteger("x", 1);
        tile.setString("id", "Chest");
        CarriedBlock block = new CarriedBlock(new TestChest(), 3, new ItemStack(new Item()), tile);
        NBTTagCompound placed = block.getTile(7, 8, 9);
        assertEquals(7, placed.getInteger("x"));
        assertEquals(8, placed.getInteger("y"));
        assertEquals(9, placed.getInteger("z"));
        assertEquals("Chest", placed.getString("id"));
        assertEquals(1, tile.getInteger("x"));
        placed.setString("id", "changed");
        assertEquals(
            "Chest",
            block.getTile(0, 0, 0)
                .getString("id"));
    }

    @Test
    public void nothingIsCarriedWithoutData() {
        assertNull(CarriedBlock.read(new NBTTagCompound()));
        Carrier carrier = new Carrier();
        carrier.loadNBTData(new NBTTagCompound());
        assertNull(carrier.getBlock());
    }

    @Test
    public void clientsAreToldOnlyWhatChanged() {
        Carrier carrier = new Carrier();
        assertFalse(carrier.updateLook());
        carrier.setBlock(new CarriedBlock(new TestChest(), 0, new ItemStack(new Item()), new NBTTagCompound()));
        assertTrue(carrier.updateLook());
        assertFalse(carrier.updateLook());
        carrier.setBlock(null);
        assertTrue(carrier.updateLook());
        assertNull(carrier.getLook());
    }
}
