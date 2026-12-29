package com.marrybye.retromcrenewed.modules.variants;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.StatCollector;
import net.minecraftforge.oredict.OreDictionary;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.block.ToolWork;
import com.marrybye.retromcrenewed.common.recipe.CuttingRecipes;
import com.marrybye.retromcrenewed.common.shape.Shape;
import com.marrybye.retromcrenewed.common.shape.ShapeKind;
import com.marrybye.retromcrenewed.common.shape.ShapeMaterial;
import com.marrybye.retromcrenewed.common.shape.ShapeMaterials;
import com.marrybye.retromcrenewed.common.util.ModuleLogger;

import cpw.mods.fml.common.registry.LanguageRegistry;

/** Finds the stones and planks of other mods. A server and its clients have to find the same ones. */
final class ForeignBlocks {

    private static final ModuleLogger LOG = new ModuleLogger("variants", () -> false);
    /** Names of blocks that are stone, for the many mods that do not use the ore dictionary for them. */
    private static final Pattern STONE = Pattern.compile(
        "stone|marble|granite|diorite|andesite|slate|basalt|limestone|gneiss|schist|shale|rhyolite|dacite|gabbro|"
            + "komatiite|chalk|travertine|quartz|brick|rock|migmatite|siltstone|chert|dolomite");
    private static final Pattern NO_STONE = Pattern.compile(
        "redstone|glowstone|bedrock|rocket|lodestone|brimstone|soulstone|whetstone|moonstone|sunstone|bloodstone|keystone|gemstone|"
            + "grindstone|millstone|headstone|gravestone|tombstone|waystone|stonecutter|furnace|machine|casing|infused|"
            + "button|plate|lamp|torch|altar|door|slab|stair|wall|fence|(^|[^a-z])ore([^a-z]|$)");
    /** Those that are a pattern already only get shapes. */
    static final Pattern REFINED = Pattern.compile(
        "brick|tile|polish|chisel|smooth|carved|cobble|pillar|crack|moss|panel|engrave|ornate|circular|decor|layer|"
            + "raw|frame|paver|column");

    private static final int LOG_KINDS = 4;
    /** Stones whose names say nothing. */
    private static final String[] KNOWN = { "Thaumcraft:blockCosmeticSolid/6", "Thaumcraft:blockCosmeticSolid/11",
        "Botania:livingrock/0" };
    /** The same, but they are a pattern already. */
    private static final String KNOWN_BRICKS = "Thaumcraft:blockCosmeticSolid/7";
    /** Not all mods add these to the ore dictionary. */
    private static final String[] KNOWN_PLANKS = { "Botania:livingwood/1", "Botania:dreamwood/1" };

    private final Set<String> ignored = new HashSet<>(Arrays.asList(VariantsConfig.ignored));
    private int stones;
    private int woods;

    private ForeignBlocks() {}

    static void init() {
        new ForeignBlocks().search();
    }

    private void search() {
        for (String entry : VariantsConfig.added) {
            int split = entry.lastIndexOf('/');
            Block block = Block.getBlockFromName(split < 0 ? entry : entry.substring(0, split));
            if (block == null) LOG.warn("Unknown block in variants.cfg: " + entry);
            else if (split < 0) addAll(block, true);
            else add(block, Integer.parseInt(entry.substring(split + 1)), true);
        }
        addKnown(KNOWN);
        addKnown(KNOWN_BRICKS);
        addKnown(KNOWN_PLANKS);
        for (String ore : new TreeSet<>(Arrays.asList(OreDictionary.getOreNames()))) {
            boolean wood = ore.equals("plankWood");
            if (!wood && !ore.startsWith("stone") && !ore.equals("cobblestone")) continue;
            for (ItemStack stack : new ArrayList<>(OreDictionary.getOres(ore))) {
                Block block = stack.getItem() == null ? null : Block.getBlockFromItem(stack.getItem());
                if (block == null) continue;
                if (stack.getItemDamage() == OreDictionary.WILDCARD_VALUE) addAll(block, false);
                // Thaumcraft's planks share their block with machines.
                else add(block, stack.getItemDamage(), wood);
            }
        }
        for (Object entry : Block.blockRegistry) {
            Block block = (Block) entry;
            if (block.getMaterial() != Material.rock) continue;
            for (int meta : getVariants(block)) {
                if (isStone(describe(block, meta))) add(block, meta, false);
            }
        }
        this.addPlanks();
        int kept = new ForeignParts(this).search();
        if (VariantsConfig.woods) addLogs();
        if (this.stones + this.woods > 0) {
            LOG.info(
                "Added shapes for " + this.stones
                    + " stones and "
                    + this.woods
                    + " planks of other mods, without "
                    + kept
                    + " that these mods have themselves");
        }
    }

    /** Some mods forget the ore dictionary for their planks. */
    private void addPlanks() {
        for (Object entry : Block.blockRegistry) {
            Block block = (Block) entry;
            if (block.getMaterial() != Material.wood) continue;
            for (int meta : getVariants(block)) if (isPlanks(describe(block, meta))) add(block, meta, false);
        }
    }

    static boolean isStone(String name) {
        return STONE.matcher(name)
            .find()
            && !NO_STONE.matcher(name)
                .find();
    }

    static boolean isPlanks(String name) {
        return name.contains("plank") && !NO_STONE.matcher(name)
            .find();
    }

    private void addKnown(String... names) {
        for (String name : names) {
            int split = name.lastIndexOf('/');
            Block block = Block.getBlockFromName(name.substring(0, split));
            if (block != null) add(block, Integer.parseInt(name.substring(split + 1)), true);
        }
    }

    /** Logs that give planks with shapes. An axe and the sawmill take their bark off. */
    private static void addLogs() {
        for (ItemStack ore : new ArrayList<>(OreDictionary.getOres("logWood"))) {
            Block log = ore.getItem() == null ? null : Block.getBlockFromItem(ore.getItem());
            if (log == null || log.getMaterial() != Material.wood) continue;
            boolean all = ore.getItemDamage() == OreDictionary.WILDCARD_VALUE;
            for (int meta = all ? 0 : ore.getItemDamage(); meta < (all ? LOG_KINDS : ore.getItemDamage() + 1); meta++) {
                ItemStack stack = new ItemStack(log, 1, meta);
                ItemStack planks = getPlanks(stack);
                if (planks == null) continue;
                ShapeMaterial wood = Cutting.find(planks);
                boolean hasOwn = wood.getOriginal(Shape.STRIPPED_LOG, 1) != null;
                wood.add(Shape.STRIPPED_LOG);
                if (hasOwn) continue;
                ItemStack stripped = wood.getStack(Shape.STRIPPED_LOG, 1);
                ShapeMaterials.follow(stripped, wood);
                ToolWork.addStripped(log, meta, wood);
                CuttingRecipes.SAWMILL.add(stack, stripped);
                CuttingRecipes.SAWMILL.add(stack, planks);
                CuttingRecipes.SAWMILL.add(stripped, planks);
            }
        }
    }

    /** The planks with shapes that a log alone gives on a workbench. */
    private static ItemStack getPlanks(ItemStack log) {
        InventoryCrafting grid = new InventoryCrafting(new Container() {

            @Override
            public boolean canInteractWith(EntityPlayer player) {
                return true;
            }
        }, 1, 1);
        grid.setInventorySlotContents(0, log);
        for (Object entry : CraftingManager.getInstance()
            .getRecipeList()) {
            try {
                IRecipe recipe = (IRecipe) entry;
                ItemStack output = recipe.getRecipeOutput();
                ShapeMaterial wood = output == null ? null : Cutting.find(output);
                if (wood != null && wood.isForeign()
                    && wood.pattern == null
                    && wood.kind == ShapeKind.WOOD
                    && recipe.matches(grid, null)) return output.copy();
            } catch (RuntimeException e) {
                // This recipe asks the world.
            }
        }
        return null;
    }

    private static String getName(Block block) {
        return Block.blockRegistry.getNameForObject(block);
    }

    private void addAll(Block block, boolean wanted) {
        for (int meta : getVariants(block)) add(block, meta, wanted);
    }

    /** The metadata with names of their own. The list for the creative tabs only exists on the client. */
    private static List<Integer> getVariants(Block block) {
        return getVariants(Item.getItemFromBlock(block));
    }

    static List<Integer> getVariants(Item item) {
        List<Integer> result = new ArrayList<>();
        if (item == null) return result;
        result.add(0);
        if (!item.getHasSubtypes()) return result;
        Set<String> names = new HashSet<>();
        for (int meta = 0; meta < 16; meta++) {
            try {
                String name = item.getUnlocalizedName(new ItemStack(item, 1, meta));
                // Many mods make up names for metadata that they do not use, but translate only the real ones.
                if (names.add(name) && meta > 0 && StatCollector.canTranslate(getKey(new ItemStack(item, 1, meta))))
                    result.add(meta);
            } catch (RuntimeException e) {
                // There is no such variant.
                break;
            }
        }
        return result;
    }

    private void add(Block block, int meta, boolean wanted) {
        this.add(block, meta, wanted, false);
    }

    /** A block that is the pattern of another one. It only gets the shapes that these have. */
    void addPattern(ItemStack stack) {
        this.add(Block.getBlockFromItem(stack.getItem()), stack.getItemDamage(), true, true);
    }

    private void add(Block block, int meta, boolean wanted, boolean refined) {
        String id = getName(block);
        String mod = id.substring(0, id.indexOf(':') + 1);
        if (mod.equals("minecraft:") || mod.equals(RetroMCRenewed.MODID + ":")
            || meta < 0
            || meta > 15
            || Item.getItemFromBlock(block) == null
            || this.ignored.contains(mod + "*")
            || this.ignored.contains(id)
            || this.ignored.contains(id + "/" + meta)
            || ShapeMaterials.byId(id + "/" + meta) != null) return;
        String name = describe(block, meta);
        if (!wanted && (NO_STONE.matcher(name)
            .find() || !isPlainCube(block, meta))) return;
        boolean wood = block.getMaterial() == Material.wood || block.getMaterial() == ShapeKind.FIREPROOF_WOOD.material;
        if (!wood && block.getMaterial() != Material.rock && !wanted) return;
        if (!(wood ? VariantsConfig.woods : VariantsConfig.stones)) return;
        ShapeMaterial material = ShapeMaterials.addForeign(block, meta);
        if (material == null) return;
        Cutting.add(material);
        if (wood) {
            this.woods++;
            if (refined) {
                material.add(Shape.STAIRS, Shape.SLAB);
                return;
            }
            material.add(
                Shape.STAIRS,
                Shape.SLAB,
                Shape.FENCE,
                Shape.FENCE_GATE,
                Shape.DOOR,
                Shape.TRAPDOOR,
                Shape.BUTTON,
                Shape.PRESSURE_PLATE,
                Shape.SIGN,
                Shape.HANGING_SIGN);
            WoodVariants.addPatterns(material);
        } else {
            this.stones++;
            material.add(Shape.STAIRS, Shape.SLAB, Shape.WALL);
            if (!refined && !material.name.equals(KNOWN_BRICKS)
                && !REFINED.matcher(name)
                    .find())
                StoneVariants.addPatterns(material, StoneVariants.ALL);
        }
    }

    /** Both names of a block in lower case, without that of the mod. */
    private static String describe(Block block, int meta) {
        String id = getName(block);
        int split = id.indexOf(':');
        return (id.substring(split + 1) + " " + getUnlocalizedName(block, meta)).toLowerCase()
            .replace("tile.", "")
            .replace(
                id.substring(0, split)
                    .toLowerCase(),
                "");
    }

    private static String getUnlocalizedName(Block block, int meta) {
        try {
            return new ItemStack(block, 1, meta).getUnlocalizedName();
        } catch (RuntimeException e) {
            return "";
        }
    }

    /** The key of the name that players see. Some mods change it in this method only. */
    private static String getKey(ItemStack stack) {
        return stack.getItem()
            .getUnlocalizedNameInefficiently(stack) + ".name";
    }

    /** The name in English, which servers know too, or null. */
    static String getEnglish(ItemStack stack) {
        try {
            String name = LanguageRegistry.instance()
                .getStringLocalization(getKey(stack), "en_US");
            return name == null || name.isEmpty() ? null : name;
        } catch (RuntimeException e) {
            // There is no such variant.
            return null;
        }
    }

    private static boolean isPlainCube(Block block, int meta) {
        return block.isOpaqueCube() && block.renderAsNormalBlock() && !block.hasTileEntity(meta);
    }
}
