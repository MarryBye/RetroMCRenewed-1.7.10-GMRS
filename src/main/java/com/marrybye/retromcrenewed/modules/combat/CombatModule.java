package com.marrybye.retromcrenewed.modules.combat;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.enchantment.EnchantmentData;
import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.entity.ai.attributes.RangedAttribute;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.util.WeightedRandomFishable;
import net.minecraftforge.common.ChestGenHooks;
import net.minecraftforge.common.FishingHooks;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.oredict.RecipeSorter;
import net.minecraftforge.oredict.ShapedOreRecipe;

import com.marrybye.retromcrenewed.api.combat.ICombatPlayer;
import com.marrybye.retromcrenewed.common.util.ModuleLogger;
import com.marrybye.retromcrenewed.core.Module;
import com.marrybye.retromcrenewed.modules.combat.enchantment.EnchantmentIdReport;
import com.marrybye.retromcrenewed.modules.combat.enchantment.EnchantmentMending;
import com.marrybye.retromcrenewed.modules.combat.enchantment.EnchantmentSweepingEdge;
import com.marrybye.retromcrenewed.modules.combat.item.ItemShield;
import com.marrybye.retromcrenewed.modules.combat.network.CombatNetwork;
import com.marrybye.retromcrenewed.modules.combat.network.PacketSyncConfig;
import com.marrybye.retromcrenewed.modules.combat.network.PacketSyncCooldown;
import com.marrybye.retromcrenewed.modules.combat.recipe.RecipeShieldDecorate;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;

/** Attack cooldown, sweep attacks, shields and the rules of damage and hunger of newer versions. */
public class CombatModule extends Module {

    public static final ModuleLogger LOG = new ModuleLogger("combat", () -> false);

    public static final IAttribute ATTACK_SPEED = new RangedAttribute("generic.attackSpeed", 4.0D, 0.0D, 1024.0D)
        .setDescription("Attack Speed")
        .setShouldWatch(true);

    /** Null while the config turns them off or no enchantment id is left. */
    public static EnchantmentSweepingEdge sweepingEdgeEnchantment;
    public static EnchantmentMending mendingEnchantment;
    /** Null while the config turns shields off. */
    public static ItemShield shield;

    private static CombatModule instance;

    private final EnchantmentIdReport idReport = new EnchantmentIdReport();
    private final Map<UUID, Integer> pendingNotifications = new ConcurrentHashMap<>();

    public CombatModule() {
        super("combat");
        instance = this;
    }

    public static CombatModule get() {
        return instance;
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        CombatConfig.synchronizeConfiguration(configFile(event, "combatbackport"));
        CombatNetwork.init();
        FMLCommonHandler.instance()
            .bus()
            .register(this);
        MinecraftForge.EVENT_BUS.register(CombatManager.INSTANCE);

        if (CombatConfig.enableShield) {
            shield = new ItemShield();
            GameRegistry.registerItem(shield, "shield");
        }
        if (CombatConfig.enableSweepingEdgeEnchantment) {
            int id = this.idReport.allocate("sweeping_edge", CombatConfig.sweepingEdgeEnchantmentId);
            if (id >= 0) sweepingEdgeEnchantment = new EnchantmentSweepingEdge(id, 2);
        }
        if (CombatConfig.enableMendingEnchantment) {
            int id = this.idReport.allocate("mending", CombatConfig.mendingEnchantmentId);
            if (id >= 0) mendingEnchantment = new EnchantmentMending(id, 2);
        }
    }

    @Override
    public void init(FMLInitializationEvent event) {
        if (shield != null) {
            GameRegistry.addRecipe(
                new ShapedOreRecipe(
                    new ItemStack(shield),
                    "PIP",
                    "PPP",
                    " P ",
                    'P',
                    "plankWood",
                    'I',
                    Items.iron_ingot));
            RecipeSorter.register(
                "retromcrenewed:shield_decorate",
                RecipeShieldDecorate.class,
                RecipeSorter.Category.SHAPELESS,
                "after:minecraft:shapeless");
            GameRegistry.addRecipe(new RecipeShieldDecorate());
        }
        if (mendingEnchantment != null) addMendingLoot();
    }

    private static void addMendingLoot() {
        WeightedRandomChestContent loot = new WeightedRandomChestContent(mendingBook(), 1, 1, 1);
        for (String chest : new String[] { ChestGenHooks.DUNGEON_CHEST, ChestGenHooks.MINESHAFT_CORRIDOR,
            ChestGenHooks.PYRAMID_DESERT_CHEST, ChestGenHooks.PYRAMID_JUNGLE_CHEST,
            ChestGenHooks.STRONGHOLD_LIBRARY }) {
            ChestGenHooks.addItem(chest, loot);
        }
        FishingHooks.addTreasure(new WeightedRandomFishable(mendingBook(), 1));
    }

    private static ItemStack mendingBook() {
        ItemStack book = new ItemStack(Items.enchanted_book);
        Items.enchanted_book.addEnchantment(book, new EnchantmentData(mendingEnchantment, 1));
        return book;
    }

    @SubscribeEvent
    public void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.player instanceof EntityPlayerMP player) {
            CombatNetwork.INSTANCE.sendTo(PacketSyncConfig.fromConfig(), player);
            if (player instanceof ICombatPlayer combatPlayer) {
                CombatNetwork.INSTANCE.sendTo(
                    new PacketSyncCooldown(combatPlayer.getTicksSinceLastSwing(), combatPlayer.getShieldCooldown()),
                    player);
            }
        }
        if (!this.idReport.isEmpty() && event.player != null) {
            this.pendingNotifications.put(event.player.getUniqueID(), 20);
        }
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        MinecraftServer server = MinecraftServer.getServer();
        if (server == null || server.getConfigurationManager() == null) return;

        int elapsedTicks = ServerClock.advance();
        boolean resync = CombatConfig.consumeResyncRequest();
        for (Object entry : server.getConfigurationManager().playerEntityList) {
            if (entry instanceof ServerTickAccess access) access.combat$serverTick(elapsedTicks);
            if (resync && entry instanceof EntityPlayerMP player) {
                CombatNetwork.INSTANCE.sendTo(PacketSyncConfig.fromConfig(), player);
            }
        }
    }

    @SubscribeEvent
    public void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.player instanceof ICombatPlayer combatPlayer) {
            combatPlayer.resetAttackCooldown();
            combatPlayer.setShieldCooldown(0);
        }
        resetMovementAndShield(event.player);
    }

    @SubscribeEvent
    public void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        // The shield cooldown is kept, as in 26.4; the new client player entity receives it from the sync below.
        resetMovementAndShield(event.player);
    }

    private static void resetMovementAndShield(EntityPlayer player) {
        MovementAccess.resetMovementTracking(player);
        CombatManager.broadcastShieldState(player, 0);
        CombatManager.syncCooldownToClient(player);
    }

    @SubscribeEvent
    public void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.player == null) return;
        CombatManager.broadcastShieldState(event.player, 0);
        this.pendingNotifications.remove(event.player.getUniqueID());
    }

    /** Tells a player about changed enchantment ids a second after the login. */
    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.side != Side.SERVER || event.player == null) return;
        UUID uuid = event.player.getUniqueID();
        Integer ticks = this.pendingNotifications.get(uuid);
        if (ticks == null) return;
        if (ticks <= 0) {
            this.pendingNotifications.remove(uuid);
            this.idReport.tell(event.player);
        } else {
            this.pendingNotifications.put(uuid, ticks - 1);
        }
    }

    protected final EnchantmentIdReport idReport() {
        return this.idReport;
    }

    /** Client only: the options of the server. */
    public void handleSyncConfig(PacketSyncConfig message) {}

    /** Client only: particle and hand animation of a sweep attack. */
    public void handleSweepAttack(double x, double y, double z, float yaw, int attackerEntityId) {}

    /** Client only: the shield of the local player was disabled. */
    public void handleShieldCooldown(int ticks) {}

    /** Client only: cooldowns of the local player. */
    public void handleSyncCooldown(int ticksSinceLastSwing, int shieldCooldown) {}

    /** Client only: another player raised or lowered a shield. */
    public void handleShieldState(int entityId, int hand, boolean blocking) {}
}
