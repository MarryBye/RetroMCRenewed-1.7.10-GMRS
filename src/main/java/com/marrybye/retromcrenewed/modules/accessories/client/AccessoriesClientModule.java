package com.marrybye.retromcrenewed.modules.accessories.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.IReloadableResourceManager;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.common.MinecraftForge;

import org.lwjgl.input.Keyboard;

import com.marrybye.retromcrenewed.common.client.gui.slots.HeldSlotsPanel;
import com.marrybye.retromcrenewed.common.client.gui.slots.SlotOutline;
import com.marrybye.retromcrenewed.common.client.gui.slots.SlotPanels;
import com.marrybye.retromcrenewed.common.ui.config.MbUiRegistry;
import com.marrybye.retromcrenewed.common.ui.config.OptionScreen;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcons;
import com.marrybye.retromcrenewed.modules.accessories.AccessoriesConfig;
import com.marrybye.retromcrenewed.modules.accessories.AccessoriesModule;
import com.marrybye.retromcrenewed.modules.accessories.PlayerAccessories;
import com.marrybye.retromcrenewed.modules.accessories.WornSlot;
import com.marrybye.retromcrenewed.modules.accessories.network.AccessoriesNetwork;
import com.marrybye.retromcrenewed.modules.accessories.network.UseSpyglass;
import com.marrybye.retromcrenewed.modules.nature.item.ItemSpyglass;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

public class AccessoriesClientModule extends AccessoriesModule {

    private static final KeyBinding SPYGLASS = new KeyBinding(
        "key.retromcrenewed.spyglass",
        Keyboard.KEY_V,
        "key.categories.gameplay");

    private boolean isScoping;

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        MbUiRegistry.register(new OptionScreen(AccessoriesConfig.FILE, UiIcons.STAR));
        ClientRegistry.registerKeyBinding(SPYGLASS);
        SlotPanels.add(new AccessoryPanel());
        SlotPanels.add(new HeldSlotsPanel());
        ((IReloadableResourceManager) Minecraft.getMinecraft()
            .getResourceManager()).registerReloadListener(manager -> SlotOutline.clear());
        MinecraftForge.EVENT_BUS.register(new WornLayers());
        MinecraftForge.EVENT_BUS.register(new ClockHud());
        FMLCommonHandler.instance()
            .bus()
            .register(this);
        FMLCommonHandler.instance()
            .bus()
            .register(new LanternLights());
    }

    /** The key looks through the worn spyglass as long as it is held. */
    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (event.phase != TickEvent.Phase.END) return;
        boolean isInUse = mc.thePlayer != null && mc.currentScreen == null
            && SPYGLASS.getIsKeyPressed()
            && PlayerAccessories.get(mc.thePlayer)
                .get(WornSlot.SPYGLASS) != null;
        if (isInUse == this.isScoping) return;
        this.isScoping = isInUse;
        if (mc.thePlayer == null) return;
        PlayerAccessories.get(mc.thePlayer)
            .setScoping(isInUse);
        AccessoriesNetwork.INSTANCE.sendToServer(new UseSpyglass(isInUse));
        ItemSpyglass.play(mc.thePlayer, isInUse ? "use" : "stop_using");
    }

    @Override
    public boolean isUser(EntityPlayer player) {
        return player == Minecraft.getMinecraft().thePlayer;
    }

    @Override
    public EntityPlayer findPlayer(int id) {
        Minecraft mc = Minecraft.getMinecraft();
        return mc.theWorld != null && mc.theWorld.getEntityByID(id) instanceof EntityPlayer player ? player : null;
    }
}
