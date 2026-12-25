package com.marrybye.retromcrenewed.modules.accessories.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.RenderGameOverlayEvent;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import com.marrybye.retromcrenewed.modules.accessories.AccessoriesConfig;
import com.marrybye.retromcrenewed.modules.accessories.PlayerAccessories;
import com.marrybye.retromcrenewed.modules.accessories.WornSlot;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** The time of the world while a clock is worn. */
public final class ClockHud {

    private static final int DAY = 24000;
    /** The day of the game begins at six o'clock. */
    private static final int MORNING = 6000;
    private static final int HOUR = 1000;
    private static final int MARGIN = 4;
    private static final int ICON = 18;

    private final RenderItem items = new RenderItem();

    static String getTime(long worldTime) {
        long time = Math.floorMod(worldTime + MORNING, (long) DAY);
        return String.format("%02d:%02d", time / HOUR, time % HOUR * 60 / HOUR);
    }

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Post event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (event.type != RenderGameOverlayEvent.ElementType.HOTBAR || mc.gameSettings.showDebugInfo) return;
        ItemStack clock = PlayerAccessories.get(mc.thePlayer)
            .getShown(WornSlot.CLOCK);
        if (clock == null) return;
        // Clocks are lost where there is no day.
        String text = mc.theWorld.provider.isSurfaceWorld() ? getTime(mc.theWorld.getWorldTime()) : "§k00§r:§k00";
        int width = ICON + mc.fontRenderer.getStringWidth(getTime(0));
        AccessoriesConfig.Corner corner = AccessoriesConfig.clockCorner;
        boolean isLeft = corner == AccessoriesConfig.Corner.TOP_LEFT || corner == AccessoriesConfig.Corner.BOTTOM_LEFT;
        boolean isTop = corner == AccessoriesConfig.Corner.TOP_LEFT || corner == AccessoriesConfig.Corner.TOP_RIGHT;
        int x = isLeft ? MARGIN : event.resolution.getScaledWidth() - MARGIN - width;
        int y = isTop ? MARGIN : event.resolution.getScaledHeight() - MARGIN - 16;
        RenderHelper.enableGUIStandardItemLighting();
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        this.items.renderItemIntoGUI(mc.fontRenderer, mc.getTextureManager(), clock, x, y);
        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        RenderHelper.disableStandardItemLighting();
        GL11.glDisable(GL11.GL_LIGHTING);
        mc.fontRenderer.drawStringWithShadow(text, x + ICON, y + 4, 0xFFFFFF);
        GL11.glColor4f(1, 1, 1, 1);
    }
}
