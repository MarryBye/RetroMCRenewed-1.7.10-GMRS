package com.marrybye.retromcrenewed.modules.emisupport.client;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;

import net.minecraft.block.Block;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemShears;
import net.minecraft.item.ItemSpade;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fluids.FluidContainerRegistry;
import net.minecraftforge.fluids.FluidRegistry;

import com.marrybye.retromcrenewed.api.emi.EmiRegistry;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiInfoRecipe;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiWorldInteractionRecipe;
import com.marrybye.retromcrenewed.api.emi.shim.text.Text;
import com.marrybye.retromcrenewed.api.emi.stack.EmiIngredient;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.common.block.ModernBlocks;
import com.marrybye.retromcrenewed.common.block.ToolWork;
import com.marrybye.retromcrenewed.common.item.ModernItems;
import com.marrybye.retromcrenewed.common.util.DyeColors;
import com.marrybye.retromcrenewed.modules.animals.AnimalItems;
import com.marrybye.retromcrenewed.modules.copper.CopperFamily;
import com.marrybye.retromcrenewed.modules.emi.client.config.FluidUnit;
import com.marrybye.retromcrenewed.modules.end.block.BlockShulkerBox;
import com.marrybye.retromcrenewed.modules.potions.PotionItems;
import com.marrybye.retromcrenewed.modules.potions.PotionType;

/** What is made in the world and not in a screen. */
final class WorldSupport {

    private static final int ARROWS = 16;
    private static final int HONEYCOMBS = 3;

    private final EmiRegistry registry;
    private final EmiIngredient axes = tools(item -> item instanceof ItemAxe);
    private final EmiIngredient shovels = tools(item -> item instanceof ItemSpade);
    private final EmiIngredient shears = tools(item -> item instanceof ItemShears);
    private final EmiStack cauldron = Emi.kept(new ItemStack(Items.cauldron));

    private WorldSupport(EmiRegistry registry) {
        this.registry = registry;
    }

    static void register(EmiRegistry registry) {
        WorldSupport support = new WorldSupport(registry);
        support.addStripping();
        support.addPaths();
        support.addConcrete();
        support.addCopper();
        support.addHoney();
        support.addCauldron();
        support.addBuckets();
        support.addContainers();
        // The liquid itself is in the list; nobody can hold its block.
        registry.removeEmiStacks(stack -> isLiquidBlock(stack.getItemStack()));
    }

    private static boolean isLiquidBlock(ItemStack stack) {
        return stack != null && stack.getItem() instanceof ItemBlock
            && FluidRegistry.lookupFluidForBlock(Block.getBlockFromItem(stack.getItem())) != null;
    }

    /** Everything that can be filled, besides the buckets for liquids that lie in the world, which EMI has itself. */
    private void addContainers() {
        int number = 0;
        for (FluidContainerRegistry.FluidContainerData data : FluidContainerRegistry
            .getRegisteredFluidContainerData()) {
            if (data.emptyContainer == null || data.filledContainer == null || data.fluid == null) continue;
            boolean isKnown = data.emptyContainer.getItem() == Items.bucket && data.fluid.getFluid()
                .canBePlacedInWorld() || data.emptyContainer.getItem() == Items.glass_bottle;
            if (isKnown) continue;
            add(
                Emi.id("world/filling", data.filledContainer, number++),
                EmiStack.of(data.emptyContainer),
                EmiStack.of(data.fluid.getFluid(), data.fluid.amount),
                false,
                data.filledContainer);
        }
    }

    private static EmiIngredient tools(Predicate<Item> kind) {
        List<EmiStack> tools = new ArrayList<>();
        for (Object entry : Item.itemRegistry) if (entry instanceof Item item && kind.test(item)) {
            ItemStack used = new ItemStack(item, 1, 1);
            tools.add(
                EmiStack.of(item)
                    .setRemainder(EmiStack.of(used)));
        }
        return EmiIngredient.of(tools);
    }

    private void add(ResourceLocation id, EmiIngredient left, EmiIngredient right, boolean isKept, ItemStack result) {
        this.registry.addRecipe(
            EmiWorldInteractionRecipe.builder()
                .id(id)
                .leftInput(left)
                .rightInput(right, isKept)
                .output(EmiStack.of(result))
                .build());
    }

    private void addStripping() {
        for (ItemStack log : KnownItems.find(stack -> stack.getItem() instanceof ItemBlock)) {
            ItemStack stripped = ToolWork.getStrippedStack(Block.getBlockFromItem(log.getItem()), log.getItemDamage());
            if (stripped != null && stripped.getItem() != null)
                add(Emi.id("world/stripping", log), EmiStack.of(log), this.axes, true, stripped);
        }
    }

    private void addPaths() {
        if (!ModernBlocks.isOwn("dirt_path")) return;
        ItemStack path = ModernBlocks.getStack("dirt_path", 1);
        for (Block earth : ToolWork.getEarth()) {
            ItemStack stack = new ItemStack(earth);
            if (stack.getItem() != null) add(Emi.id("world/path", stack), EmiStack.of(stack), this.shovels, true, path);
        }
    }

    private void addConcrete() {
        EmiStack water = EmiStack.of(FluidRegistry.WATER, FluidUnit.BUCKET);
        for (int color = 0; color < DyeColors.COUNT; color++) {
            ItemStack powder = ModernBlocks.getStack(DyeColors.getName(color) + "_concrete_powder", 1);
            ItemStack concrete = ModernBlocks.getStack(DyeColors.getName(color) + "_concrete", 1);
            if (powder != null && concrete != null)
                add(Emi.id("world/concrete", concrete), EmiStack.of(powder), water, true, concrete);
        }
    }

    private void addCopper() {
        EmiStack wax = EmiStack.of(ModernItems.find("honeycomb", 1));
        List<EmiIngredient> aging = new ArrayList<>();
        for (CopperFamily family : CopperFamily.all()) {
            for (int age = 0; age <= CopperFamily.OXIDIZED; age++) {
                ItemStack bare = family.getStack(age, 1);
                ItemStack waxed = family.getStack(age | CopperFamily.WAXED, 1);
                if (bare == null || bare.getItem() == null || waxed == null || waxed.getItem() == null) continue;
                add(Emi.id("world/waxing", bare), EmiStack.of(bare), wax, false, waxed);
                add(Emi.id("world/unwaxing", waxed), EmiStack.of(waxed), this.axes, true, bare);
                if (age > 0) add(
                    Emi.id("world/scraping", bare),
                    EmiStack.of(bare),
                    this.axes,
                    true,
                    family.getStack(age - 1, 1));
                aging.add(EmiStack.of(bare));
            }
        }
        this.registry.addRecipe(
            new EmiInfoRecipe(
                aging,
                Arrays.asList(Text.translatable("emi.retromcrenewed.oxidation")),
                Emi.id("info", "oxidation")));
    }

    private void addHoney() {
        for (Block hive : new Block[] { AnimalItems.beeNest, AnimalItems.beehive }) {
            ItemStack stack = new ItemStack(hive);
            add(
                Emi.id("world/honeycomb", stack),
                Emi.kept(stack),
                this.shears,
                true,
                ModernItems.find("honeycomb", HONEYCOMBS));
            add(
                Emi.id("world/honey", stack),
                Emi.kept(stack),
                EmiStack.of(Items.glass_bottle),
                false,
                new ItemStack(AnimalItems.honeyBottle));
        }
    }

    /** What is caught or milked. The egg stands for the mob. */
    private void addBuckets() {
        String[][] mobs = { { "retromcrenewed.aqua_fish/cod", "cod_bucket" },
            { "retromcrenewed.aqua_fish/salmon", "salmon_bucket" },
            { "retromcrenewed.aqua_fish/tropical_fish", "tropical_fish_bucket" },
            { "retromcrenewed.aqua_fish/pufferfish", "pufferfish_bucket" },
            { "retromcrenewed.axolotl", "axolotl_bucket" }, { "retromcrenewed.tadpole", "tadpole_bucket" } };
        for (String[] mob : mobs) this.addMob(mob[0], new ItemStack(Items.water_bucket), ModernItems.find(mob[1], 1));
        this.addMob("Cow", new ItemStack(Items.bucket), new ItemStack(Items.milk_bucket));
        this.addMob("MushroomCow", new ItemStack(Items.bowl), new ItemStack(Items.mushroom_stew));
        ItemStack snow = ModernItems.find("powder_snow", 1);
        if (snow != null) add(
            Emi.id("world/powder_snow"),
            EmiStack.of(snow),
            EmiStack.of(Items.bucket),
            false,
            ModernItems.find("powder_snow_bucket", 1));
    }

    private void addMob(String mob, ItemStack used, ItemStack result) {
        ItemStack egg = MobSupport.findEgg(mob);
        if (egg != null && result != null)
            add(Emi.id("world/mob", mob, result), Emi.kept(egg), EmiStack.of(used), false, result);
    }

    private void addCauldron() {
        EmiStack water = EmiStack.of(FluidRegistry.WATER, FluidUnit.BOTTLE);
        for (ItemStack box : KnownItems.find(BlockShulkerBox::isBox)) {
            ItemStack plain = new ItemStack(
                box.getItem(),
                1,
                BlockShulkerBox.getDamage(BlockShulkerBox.NO_COLOR, BlockShulkerBox.getTier(box)));
            if (plain.getItemDamage() != box.getItemDamage())
                addInCauldron(Emi.id("world/washing", box), EmiStack.of(box), water, plain);
        }
        for (ItemStack potion : KnownItems.find(stack -> stack.getItem() == PotionItems.lingeringPotion)) {
            PotionType type = PotionType.of(potion);
            addInCauldron(
                Emi.id("world/dipping", potion.getItemDamage() + (type == null ? "" : "_" + type)),
                EmiStack.of(Items.arrow, ARROWS),
                EmiStack.of(potion),
                PotionItems.dipArrows(potion, ARROWS));
        }
    }

    private void addInCauldron(ResourceLocation id, EmiIngredient left, EmiStack content, ItemStack result) {
        this.registry.addRecipe(
            EmiWorldInteractionRecipe.builder()
                .id(id)
                .leftInput(left)
                .rightInput(this.cauldron, true)
                .rightInput(content, false)
                .output(EmiStack.of(result))
                .build());
    }
}
