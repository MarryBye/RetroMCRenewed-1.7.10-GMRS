package com.marrybye.retromcrenewed.modules.combat.client;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.MinecraftForgeClient;
import net.minecraftforge.common.MinecraftForge;

import com.marrybye.retromcrenewed.api.combat.ICombatPlayer;
import com.marrybye.retromcrenewed.common.client.animation.BipedAnimations;
import com.marrybye.retromcrenewed.common.ui.config.MbUiRegistry;
import com.marrybye.retromcrenewed.common.ui.config.OptionGroup;
import com.marrybye.retromcrenewed.modules.combat.CombatConfig;
import com.marrybye.retromcrenewed.modules.combat.CombatModule;
import com.marrybye.retromcrenewed.modules.combat.ItemUseAccess;
import com.marrybye.retromcrenewed.modules.combat.ServerClock;
import com.marrybye.retromcrenewed.modules.combat.client.particle.EntitySweepFX;
import com.marrybye.retromcrenewed.modules.combat.client.renderer.ShieldItemRenderer;
import com.marrybye.retromcrenewed.modules.combat.item.ItemShield;
import com.marrybye.retromcrenewed.modules.combat.network.PacketSyncConfig;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.common.network.FMLNetworkEvent;
import cpw.mods.fml.relauncher.Side;

public class CombatClientModule extends CombatModule {

    private static final long SWEEP_MILLIS = 240L;

    private static long sweepAnimationStartTime;

    private int clientTickCount;
    private boolean clientNotified;

    /** From 0 to 1 while the hand of the local player sweeps, otherwise 0. */
    public static float getSweepAnimationProgress(float partialTicks) {
        if (sweepAnimationStartTime <= 0L) return 0.0F;
        long elapsed = Minecraft.getSystemTime() - sweepAnimationStartTime;
        if (elapsed < 0L || elapsed > SWEEP_MILLIS) {
            sweepAnimationStartTime = 0L;
            return 0.0F;
        }
        float progress = ((float) elapsed + partialTicks * 16.0F) / SWEEP_MILLIS;
        return Math.max(0.0F, Math.min(1.0F, progress));
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        BipedAnimations.register(BipedAnimations.Order.HOLD_ITEM, new ShieldAnimation());
        MinecraftForge.EVENT_BUS.register(AttackIndicatorRenderer.INSTANCE);
        MinecraftForge.EVENT_BUS.register(TooltipHandler.INSTANCE);
        MinecraftForge.EVENT_BUS.register(ShieldCooldownOverlay.INSTANCE);
        MinecraftForge.EVENT_BUS.register(HealthHudRenderer.INSTANCE);
        MbUiRegistry.register(OptionGroup.EQUIPMENT, new CombatConfigProvider());
    }

    @Override
    public void init(FMLInitializationEvent event) {
        super.init(event);
        if (shield != null) MinecraftForgeClient.registerItemRenderer(shield, new ShieldItemRenderer());
    }

    @Override
    public void handleSyncConfig(PacketSyncConfig message) {
        // The host shares its options with the integrated server. An override would keep changes made in the
        // configuration screen out of the file and discard them when the world is closed.
        if (!Minecraft.getMinecraft()
            .isIntegratedServerRunning()) {
            CombatConfig.applyServerSync(message);
        }
    }

    @Override
    public void handleSweepAttack(double x, double y, double z, float yaw, int attackerEntityId) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.theWorld != null) mc.effectRenderer.addEffect(new EntitySweepFX(mc.theWorld, x, y, z));
        if (mc.thePlayer != null && mc.thePlayer.getEntityId() == attackerEntityId) {
            sweepAnimationStartTime = Minecraft.getSystemTime();
        }
    }

    @Override
    public void handleShieldCooldown(int ticks) {
        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        if (!(player instanceof ICombatPlayer combatPlayer)) return;
        combatPlayer.setShieldCooldown(ticks);
        ItemStack inUse = ItemUseAccess.getInUse(player);
        if (inUse != null && inUse.getItem() instanceof ItemShield) player.clearItemInUse();
    }

    @Override
    public void handleSyncCooldown(int ticksSinceLastSwing, int shieldCooldown) {
        if (!(Minecraft.getMinecraft().thePlayer instanceof ICombatPlayer combatPlayer)) return;
        combatPlayer.setTicksSinceLastSwing(ticksSinceLastSwing);
        combatPlayer.setShieldCooldown(shieldCooldown);
    }

    @Override
    public void handleShieldState(int entityId, int hand, boolean blocking) {
        ClientShieldTracker.setState(entityId, hand, blocking);
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        // The integrated server does not tick while the game is paused, and the pause must not charge anything.
        if (Minecraft.getMinecraft()
            .isGamePaused()) {
            ServerClock.restart();
        }
    }

    @SubscribeEvent
    public void onClientPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.side != Side.CLIENT || event.player == null) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (event.player != mc.thePlayer) return;
        if (mc.theWorld != null) ClientShieldTracker.prune(mc.theWorld);
        HealthHudRenderer.INSTANCE.tick(mc.thePlayer);

        if (this.clientNotified || idReport().isEmpty() || mc.isIntegratedServerRunning()) return;
        if (++this.clientTickCount >= 20) {
            this.clientNotified = true;
            idReport().tell(event.player);
        }
    }

    @SubscribeEvent
    public void onClientDisconnect(FMLNetworkEvent.ClientDisconnectionFromServerEvent event) {
        this.clientTickCount = 0;
        this.clientNotified = false;
        sweepAnimationStartTime = 0L;
        ClientShieldTracker.clear();
        HealthHudRenderer.INSTANCE.reset();
        CombatConfig.restoreLocalConfigAfterDisconnect();
    }
}
