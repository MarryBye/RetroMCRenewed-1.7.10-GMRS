package com.marrybye.retromcrenewed.modules.spears;

import net.minecraft.entity.Entity;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.Item.ToolMaterial;
import net.minecraft.item.ItemStack;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraftforge.common.ChestGenHooks;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.ShapedOreRecipe;

import com.marrybye.retromcrenewed.api.combat.ICombatPlayer;
import com.marrybye.retromcrenewed.common.item.FireproofItems;
import com.marrybye.retromcrenewed.common.item.ModernItems;
import com.marrybye.retromcrenewed.common.recipe.SmithingRecipes;
import com.marrybye.retromcrenewed.core.Module;
import com.marrybye.retromcrenewed.modules.combat.CombatManager;
import com.marrybye.retromcrenewed.modules.materials.MaterialItems;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.registry.GameRegistry;

/** The spears of 26.4. */
public class SpearsModule extends Module {

    /** The server accepts a stab that comes a bit early, because of the network. */
    private static final int TOLERANCE = 5;
    private static final int WOOD_BURN_TIME = 200;
    /** Of {@link #onSpearEvent}. */
    protected static final int START = SpearsNetwork.START;
    protected static final int HIT = SpearsNetwork.HIT;

    private static final float RECYCLING_XP = 0.1F;

    public static ItemSpear wooden;
    public static ItemSpear stone;
    public static ItemSpear copper;
    public static ItemSpear iron;
    public static ItemSpear golden;
    public static ItemSpear diamond;
    public static ItemSpear netherite;

    private static SpearsModule instance;

    private final SpearCharges charges = new SpearCharges();

    public SpearsModule() {
        super("spears");
        instance = this;
    }

    public static SpearsModule get() {
        return instance;
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        SpearsConfig.FILE.load(event.getModConfigurationDirectory());
        // Items of 26.4: the durations and speeds of every material.
        wooden = register(
            "wooden_spear",
            ToolMaterial.WOOD,
            "plankWood",
            new SpearStats(0.65F, 0.7F, 0.75F, 5, 14, 10, 5.1F, 15, 4.6F));
        stone = register(
            "stone_spear",
            ToolMaterial.STONE,
            "cobblestone",
            new SpearStats(0.75F, 0.82F, 0.7F, 4.5F, 13, 9, 5.1F, 13.75F, 4.6F));
        copper = register(
            "copper_spear",
            MaterialItems.COPPER_TOOLS,
            "ingotCopper",
            new SpearStats(0.85F, 0.82F, 0.65F, 4, 12, 8.25F, 5.1F, 12.5F, 4.6F));
        iron = register(
            "iron_spear",
            ToolMaterial.IRON,
            "ingotIron",
            new SpearStats(0.95F, 0.95F, 0.6F, 2.5F, 11, 6.75F, 5.1F, 11.25F, 4.6F));
        golden = register(
            "golden_spear",
            ToolMaterial.GOLD,
            "ingotGold",
            new SpearStats(0.95F, 0.7F, 0.7F, 3.5F, 13, 8.5F, 5.1F, 13.75F, 4.6F));
        diamond = register(
            "diamond_spear",
            ToolMaterial.EMERALD,
            "gemDiamond",
            new SpearStats(1.05F, 1.075F, 0.5F, 3, 10, 6.5F, 5.1F, 10, 4.6F));
        netherite = register(
            "netherite_spear",
            MaterialItems.NETHERITE_TOOLS,
            "ingotNetherite",
            new SpearStats(1.15F, 1.2F, 0.4F, 2.5F, 9, 5.5F, 5.1F, 8.75F, 4.6F));
        FireproofItems.add(netherite);
        Lunge.init();
        SpearsNetwork.init();
        FMLCommonHandler.instance()
            .bus()
            .register(this.charges);
        MinecraftForge.EVENT_BUS.register(new SpearMobs());
    }

    private static ItemSpear register(String name, ToolMaterial material, String made, SpearStats stats) {
        ItemSpear spear = new ItemSpear(material, made, stats);
        spear.setUnlocalizedName("retromcrenewed." + name)
            .setTextureName("retromcrenewed:" + name);
        GameRegistry.registerItem(spear, name);
        return spear;
    }

    @Override
    public void init(FMLInitializationEvent event) {
        craft(wooden, "plankWood");
        craft(stone, "cobblestone");
        craft(copper, "ingotCopper");
        craft(iron, "ingotIron");
        craft(golden, "ingotGold");
        craft(diamond, "gemDiamond");
        SmithingRecipes.add(diamond, netherite);
        recycle(copper, ModernItems.getItem("copper_nugget"));
        recycle(iron, ModernItems.getItem("iron_nugget"));
        recycle(golden, Items.gold_nugget);
        GameRegistry.registerFuelHandler(fuel -> fuel.getItem() == wooden ? WOOD_BURN_TIME : 0);
        ChestGenHooks.addItem(ChestGenHooks.VILLAGE_BLACKSMITH, new WeightedRandomChestContent(iron, 0, 1, 1, 5));
        ChestGenHooks.addItem(ChestGenHooks.VILLAGE_BLACKSMITH, new WeightedRandomChestContent(copper, 0, 1, 1, 7));
    }

    private static void craft(Item spear, String material) {
        GameRegistry.addRecipe(new ShapedOreRecipe(spear, "  X", " # ", "#  ", 'X', material, '#', "stickWood"));
    }

    private static void recycle(Item spear, Item nugget) {
        GameRegistry
            .addSmelting(new ItemStack(spear, 1, OreDictionary.WILDCARD_VALUE), new ItemStack(nugget), RECYCLING_XP);
    }

    final SpearCharges getCharges() {
        return this.charges;
    }

    /** PiercingWeapon.attack, asked for by the client. */
    final void stab(EntityPlayerMP player) {
        ItemStack stack = player.getHeldItem();
        ItemSpear spear = ItemSpear.of(stack);
        if (spear == null || !player.isEntityAlive()
            || player.isUsingItem()
            || !(player instanceof ICombatPlayer combat)
            || combat.getCooledAttackStrength(TOLERANCE) < 1) return;
        float strength = combat.getCooledAttackStrength(0.5F);
        float damage = CombatManager.getScaledDamage(
            (float) player.getEntityAttribute(SharedMonsterAttributes.attackDamage)
                .getAttributeValue(),
            strength);
        boolean hit = false;
        for (Entity target : SpearHits.find(player, player.getLook(1), 0, false)) {
            hit |= SpearHits.stab(player, stack, target, damage, strength, true, true, false);
            if (stack.stackSize <= 0) break;
        }
        combat.resetAttackCooldown();
        CombatManager.syncCooldownToClient(player);
        if (stack.stackSize > 0) Lunge.pay(player, stack);
        if (hit) player.worldObj.playSoundAtEntity(player, spear.getSound("hit"), 1, 1);
        player.worldObj.playSoundAtEntity(player, spear.getSound("attack"), 1, 1);
        if (stack.stackSize <= 0) player.destroyCurrentEquippedItem();
    }

    protected final void sendStab() {
        SpearsNetwork.sendStab();
    }

    /** Client only: the left click with a spear. */
    public void onLeftClick(EntityPlayer player) {}

    /** Client only: a mob lowers or raises its spear, or a charge has hit something. */
    public void onSpearEvent(int entityId, int event) {}
}
