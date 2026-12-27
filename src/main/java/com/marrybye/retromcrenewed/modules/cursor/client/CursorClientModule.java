package com.marrybye.retromcrenewed.modules.cursor.client;

import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.common.MinecraftForge;

import com.marrybye.retromcrenewed.common.client.gui.CursorType;
import com.marrybye.retromcrenewed.common.client.gui.Cursors;
import com.marrybye.retromcrenewed.common.ui.config.MbUiRegistry;
import com.marrybye.retromcrenewed.common.ui.config.OptionGroup;
import com.marrybye.retromcrenewed.common.ui.config.OptionScreen;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcons;
import com.marrybye.retromcrenewed.common.util.ModuleLogger;
import com.marrybye.retromcrenewed.core.Module;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/** The mouse cursor that changes over elements of screens, from 26.4. */
public class CursorClientModule extends Module {

    static final ModuleLogger LOG = new ModuleLogger("cursor", () -> false);

    /** Null where the platform has no cursors for us. */
    private SystemCursors cursors;
    private CursorType shown = CursorType.ARROW;

    public CursorClientModule() {
        super("cursor");
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        CursorConfig.FILE.load(event.getModConfigurationDirectory());
        MbUiRegistry.register(OptionGroup.INTERFACE, new OptionScreen(CursorConfig.FILE, UiIcons.TUNE));
    }

    @Override
    public void init(FMLInitializationEvent event) {
        this.cursors = SystemCursors.create();
        if (this.cursors == null) return;
        MinecraftForge.EVENT_BUS.register(this);
        FMLCommonHandler.instance()
            .bus()
            .register(this);
    }

    @SubscribeEvent
    public void beforeScreen(GuiScreenEvent.DrawScreenEvent.Pre event) {
        CursorAreas.screenIsDrawn = true;
    }

    /** After other mods have drawn over the screen. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void afterScreen(GuiScreenEvent.DrawScreenEvent.Post event) {
        CursorAreas.screenIsDrawn = false;
        CursorAreas.buttonsOf(event.gui);
    }

    @SubscribeEvent
    public void afterFrame(TickEvent.RenderTickEvent event) {
        if (event.phase != TickEvent.Phase.END || this.cursors == null) return;
        CursorType wanted = Cursors.take();
        if (!CursorConfig.allowCursorChanges || Minecraft.getMinecraft().currentScreen == null) {
            wanted = CursorType.ARROW;
        }
        if (this.cursors.isReplaced()) {
            this.shown = null;
        } else if (wanted != this.shown) {
            show(wanted);
        }
    }

    private void show(CursorType type) {
        try {
            this.cursors.show(type);
            this.shown = type;
        } catch (Exception e) {
            CursorClientModule.LOG.warn("The cursor does not change any more", e);
            this.cursors = null;
        }
    }
}
