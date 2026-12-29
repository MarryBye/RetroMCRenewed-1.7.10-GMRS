package com.marrybye.retromcrenewed.modules.hud.client;

import java.io.InputStreamReader;
import java.io.Reader;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.block.BlockButton;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.BlockFenceGate;
import net.minecraft.block.BlockTrapDoor;
import net.minecraft.block.BlockWorkbench;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.IMerchant;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.item.EntityMinecartEmpty;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.world.World;

import org.apache.logging.log4j.LogManager;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.marrybye.retromcrenewed.RetroMCRenewed;

/**
 * What a click does with a block or an entity, as the end of a text key. The file has the blocks of the game and of
 * this
 * mod, because many of them only react to a certain item; those of other mods are recognised.
 */
final class UseActions {

    private static final String FILE = "/assets/retromcrenewed/interactions.json";
    private static final String OPEN = "open";
    private static final String CLOSE = "close";
    private static final String USE = "use";
    private static final String RIDE = "ride";

    /** By the name of the block, or its name, "@" and the metadata. */
    private static final Map<String, String> BLOCKS = read();
    private static final Map<Class<?>, Boolean> REACTS = new IdentityHashMap<>();

    private UseActions() {}

    static Map<String, String> read() {
        Map<String, String> actions = new HashMap<>();
        try (
            Reader reader = new InputStreamReader(UseActions.class.getResourceAsStream(FILE), StandardCharsets.UTF_8)) {
            JsonObject file = new JsonParser().parse(reader)
                .getAsJsonObject();
            for (Map.Entry<String, JsonElement> action : file.entrySet()) {
                for (JsonElement block : action.getValue()
                    .getAsJsonArray()) actions.put(block.getAsString(), action.getKey());
            }
        } catch (Exception e) {
            LogManager.getLogger("RetroMC Renewed")
                .warn("Could not read {}", FILE, e);
        }
        return actions;
    }

    static String ofBlock(EntityPlayer player, World world, int x, int y, int z) {
        // As in ItemInWorldManager.activateBlockOrUseItem: then the item is used, not the block.
        if (player.isSneaking() && player.getHeldItem() != null) return null;
        Block block = world.getBlock(x, y, z);
        int meta = world.getBlockMetadata(x, y, z);
        String action = find(BLOCKS, Block.blockRegistry.getNameForObject(block), meta);
        if (action != null) return "eat".equals(action) && !player.canEat(false) ? null : action;
        if (block instanceof BlockDoor door) {
            if (block.getMaterial() == Material.iron) return null;
            return (door.func_150012_g(world, x, y, z) & 4) != 0 ? CLOSE : OPEN;
        }
        if (block instanceof BlockTrapDoor) {
            if (block.getMaterial() == Material.iron) return null;
            return BlockTrapDoor.func_150118_d(meta) ? CLOSE : OPEN;
        }
        if (block instanceof BlockFenceGate) return BlockFenceGate.isFenceGateOpen(meta) ? CLOSE : OPEN;
        if (block instanceof BlockButton) return "press";
        if (block instanceof BlockWorkbench) return OPEN;
        if (block.isBed(world, x, y, z, player)) return "sleep";
        String name = Block.blockRegistry.getNameForObject(block);
        if (name == null || name.startsWith("minecraft:") || name.startsWith(RetroMCRenewed.MODID + ":")) return null;
        // Without a tile entity it is more often a plant or a decoration that wants a certain item.
        if (!block.hasTileEntity(meta) || !reacts(block)) return null;
        return world.getTileEntity(x, y, z) instanceof IInventory ? OPEN : USE;
    }

    static String find(Map<String, String> actions, String name, int meta) {
        String action = actions.get(name + "@" + meta);
        return action != null ? action : actions.get(name);
    }

    /** Whether the class does anything at all when it is clicked. */
    static boolean reacts(Block block) {
        return REACTS.computeIfAbsent(block.getClass(), type -> {
            try {
                for (Method method : type.getMethods()) {
                    String name = method.getName();
                    if ((name.equals("func_149727_a") || name.equals("onBlockActivated"))
                        && method.getParameterTypes().length == 9) return method.getDeclaringClass() != Block.class;
                }
            } catch (LinkageError e) {
                // It names a class of a mod that is not there.
            }
            return false;
        });
    }

    static String ofEntity(EntityPlayer player, Entity entity) {
        if (player.isSneaking() || entity.isDead) return null;
        if (entity instanceof IMerchant) return "trade";
        if (entity.riddenByEntity != null) return null;
        if (entity instanceof EntityBoat || entity instanceof EntityMinecartEmpty) return RIDE;
        if (entity instanceof EntityMinecart && entity instanceof IInventory) return OPEN;
        if (entity instanceof EntityHorse horse && horse.isTame() && horse.isAdultHorse()) return RIDE;
        return null;
    }
}
