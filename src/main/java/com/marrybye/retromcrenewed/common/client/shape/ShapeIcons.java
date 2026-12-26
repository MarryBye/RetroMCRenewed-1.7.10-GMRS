package com.marrybye.retromcrenewed.common.client.shape;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.IconFlipped;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.init.Blocks;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.client.event.TextureStitchEvent;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.shape.IShapeBlock;
import com.marrybye.retromcrenewed.common.shape.Shape;
import com.marrybye.retromcrenewed.common.shape.ShapeBlocks;
import com.marrybye.retromcrenewed.common.shape.ShapeMaterial;
import com.marrybye.retromcrenewed.common.shape.ShapeMaterials;
import com.marrybye.retromcrenewed.common.shape.block.BlockShapeLog;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * Textures of everything that is made of a {@link ShapeMaterial}. Woods of 26.4 have doors, trapdoors and signs of
 * their
 * own; other materials get one of those in their own colours.
 */
public final class ShapeIcons {

    private static final String DOMAIN = RetroMCRenewed.MODID;
    /** Woods whose doors, trapdoors and signs other woods can get. */
    private static final String[] MODELS = { "spruce", "birch", "jungle", "acacia", "dark_oak", "mangrove", "cherry",
        "bamboo", "crimson", "warped" };
    private static final int HALF_TURNED = 16;
    private static final int UPPER = 8;
    private static final int OPEN = 4;
    /** The side with the flipped texture by the direction of a closed and of an open door. */
    private static final int[] FLIPPED_CLOSED = { 5, 3, 4, 2 };
    private static final int[] FLIPPED_OPEN = { 2, 5, 3, 4 };

    private static final class Icons {

        /** Null for the texture of the full block. */
        IIcon full;
        IIcon trapdoor;
        IIcon sign;
        IIcon log;
        IIcon logEnd;
        /** Lower, lower flipped, upper, upper flipped. */
        final IIcon[] door = new IIcon[4];
        IIcon doorItem;
        IIcon signItem;
        IIcon hangingSign;
        IIcon hangingSignItem;
    }

    private static final Map<ShapeMaterial, Icons> ICONS = new HashMap<>();

    @SubscribeEvent
    public void onStitch(TextureStitchEvent.Pre event) {
        boolean forBlocks = event.map.getTextureType() == 0;
        if (!forBlocks && event.map.getTextureType() != 1) return;
        if (forBlocks) ShapeSignRenderer.loadModels(event.map);
        List<ShapeMaterial> materials = new ArrayList<>();
        for (ShapeMaterial material : ShapeMaterials.getAll()) {
            materials.add(material);
            material.getPatterns()
                .forEach(materials::add);
        }
        for (ShapeMaterial material : materials) {
            Icons icons = ICONS.computeIfAbsent(material, key -> new Icons());
            if (forBlocks) {
                if (material.pattern != null) {
                    icons.full = paint(event.map, material, "shape_pattern/" + material.pattern.texture);
                }
                if (material.isDrawn(Shape.TRAPDOOR)) icons.trapdoor = getPart(event.map, material, "_trapdoor");
                if (material.isDrawn(Shape.STRIPPED_LOG)) {
                    icons.log = paint(event.map, material, "stripped_oak_log");
                    icons.logEnd = paint(event.map, material, "stripped_oak_log_top");
                }
                if (material.isDrawn(Shape.SIGN)) icons.sign = getPart(event.map, material, "_sign");
                if (material.isDrawn(Shape.HANGING_SIGN))
                    icons.hangingSign = getPart(event.map, material, "_hanging_sign");
                if (material.isDrawn(Shape.DOOR)) {
                    icons.door[0] = getPart(event.map, material, "_door_lower");
                    icons.door[1] = new IconFlipped(icons.door[0], true, false);
                    icons.door[2] = getPart(event.map, material, "_door_upper");
                    icons.door[3] = new IconFlipped(icons.door[2], true, false);
                }
            } else {
                if (material.isDrawn(Shape.DOOR)) icons.doorItem = getPart(event.map, material, "_door");
                if (material.isDrawn(Shape.SIGN)) icons.signItem = getPart(event.map, material, "_sign");
                if (material.isDrawn(Shape.HANGING_SIGN)) {
                    icons.hangingSignItem = getPart(event.map, material, "_hanging_sign");
                }
            }
        }
    }

    /** The texture that 26.4 has for the material, or that of another wood in its colours. */
    private static IIcon getPart(TextureMap map, ShapeMaterial material, String part) {
        String own = material.name + part;
        String folder = map.getTextureType() == 0 ? "textures/blocks/" : "textures/items/";
        if (!material.isForeign() && material.pattern == null
            && exists(new ResourceLocation(DOMAIN, folder + own + ".png"))) {
            return map.registerIcon(DOMAIN + ":" + own);
        }
        return paint(map, material, MODELS[Math.floorMod(material.name.hashCode(), MODELS.length)] + part);
    }

    private static boolean exists(ResourceLocation location) {
        try {
            Minecraft.getMinecraft()
                .getResourceManager()
                .getResource(location)
                .getInputStream()
                .close();
            return true;
        } catch (java.io.IOException e) {
            return false;
        }
    }

    private static IIcon paint(TextureMap map, ShapeMaterial material, String texture) {
        boolean forBlocks = map.getTextureType() == 0;
        String name = DOMAIN + ":shape/"
            + material.getId()
                .replace(':', '/')
                .replace('#', '/')
            + "/"
            + texture;
        TextureMap atlas = map;
        if (atlas.getTextureExtry(name) == null) {
            String folder = forBlocks ? "textures/blocks/" : "textures/items/";
            atlas.setTextureEntry(
                name,
                new ShapeSprite(
                    name,
                    getFile(material),
                    new ResourceLocation(DOMAIN, folder + texture + ".png"),
                    forBlocks));
        }
        return atlas.getTextureExtry(name);
    }

    /** The file of the side of the full block. */
    private static ResourceLocation getFile(ShapeMaterial material) {
        IIcon icon = material.getBlock()
            .getIcon(2, material.getMeta());
        ResourceLocation name = new ResourceLocation(icon == null ? "stone" : icon.getIconName());
        return new ResourceLocation(name.getResourceDomain(), "textures/blocks/" + name.getResourcePath() + ".png");
    }

    /** The side of a full block of the material. */
    public static IIcon getFull(ShapeMaterial material, int side) {
        if (material.pattern == null) return material.getBlock()
            .getIcon(side, material.getMeta());
        Icons icons = ICONS.get(material);
        return icons != null && icons.full != null ? icons.full : Blocks.stone.getIcon(0, 0);
    }

    /** Without a place, for items. */
    public static IIcon get(Shape shape, ShapeMaterial material, int side) {
        IIcon icon = null;
        Icons icons = ICONS.get(material);
        if (icons != null) {
            if (shape == Shape.STRIPPED_LOG) icon = side < 2 ? icons.logEnd : icons.log;
            else icon = shape == Shape.TRAPDOOR ? icons.trapdoor : shape == Shape.DOOR ? icons.door[0] : null;
        }
        return icon != null ? icon : getFull(material, side);
    }

    public static IIcon get(IShapeBlock block, IBlockAccess world, int x, int y, int z, int side) {
        ShapeMaterial material = ShapeBlocks.getMaterial(world, x, y, z);
        if (block instanceof net.minecraft.block.BlockDoor door && side > 1) {
            Icons icons = ICONS.get(material);
            if (icons != null && icons.door[0] != null) {
                return icons.door[getDoorIcon(door.func_150012_g(world, x, y, z), side)];
            }
        }
        if (block.getShape() == Shape.STRIPPED_LOG) {
            return get(
                Shape.STRIPPED_LOG,
                material,
                BlockShapeLog.isEnd(side, world.getBlockMetadata(x, y, z)) ? 0 : 2);
        }
        return get(block.getShape(), material, side);
    }

    /** The choice of {@code BlockDoor.getIcon}. */
    private static int getDoorIcon(int meta, int side) {
        boolean open = (meta & OPEN) != 0;
        boolean flipped = side == (open ? FLIPPED_OPEN : FLIPPED_CLOSED)[meta & 3];
        if (!open && (meta & HALF_TURNED) != 0) flipped = !flipped;
        return ((meta & UPPER) != 0 ? 2 : 0) + (flipped ? 1 : 0);
    }

    /** The texture of the model of a sign. */
    public static IIcon getSign(ShapeMaterial material, Shape shape) {
        Icons icons = ICONS.get(material);
        IIcon icon = icons == null ? null : shape == Shape.HANGING_SIGN ? icons.hangingSign : icons.sign;
        return icon != null ? icon : getFull(material, 2);
    }

    /** Icon of a door or a sign as an item. */
    public static IIcon getItem(Shape shape, ShapeMaterial material) {
        Icons icons = ICONS.get(material);
        if (icons == null) return null;
        return shape == Shape.DOOR ? icons.doorItem : shape == Shape.SIGN ? icons.signItem : icons.hangingSignItem;
    }
}
