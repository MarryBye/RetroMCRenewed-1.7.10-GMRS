package com.marrybye.retromcrenewed.modules.village.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.entity.boss.BossStatus;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraftforge.client.event.RenderGameOverlayEvent;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.common.ui.widget.UiText;
import com.marrybye.retromcrenewed.modules.village.client.ClientRaidState;
import com.marrybye.retromcrenewed.modules.village.raid.Raid;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Red raid boss bar of 26.4 BossHealthOverlay. */
@SideOnly(Side.CLIENT)
public class GuiRaidBarOverlay {

    private static final ResourceLocation BACKGROUND = new ResourceLocation(
        "retromcrenewed",
        "textures/gui/sprites/boss_bar/red_background.png");
    private static final ResourceLocation PROGRESS = new ResourceLocation(
        "retromcrenewed",
        "textures/gui/sprites/boss_bar/red_progress.png");
    private static final int BAR_WIDTH = 182;
    private static final int BAR_HEIGHT = 5;
    private static final int BAR_Y = 12;
    /** Distance between two boss bars. */
    private static final int BAR_SPACING = 19;

    private final UiText title = new UiText("").setColor(0xFFFFFFFF)
        .setShadow(true);

    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        Raid.Status status = ClientRaidState.status;
        if (event.type != RenderGameOverlayEvent.ElementType.ALL || status == null) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null) {
            return;
        }
        int screenWidth = event.resolution.getScaledWidth();
        int x = (screenWidth - BAR_WIDTH) / 2;
        int y = BAR_Y + (BossStatus.bossName != null && BossStatus.statusBarTime > 0 ? BAR_SPACING : 0);

        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_CURRENT_BIT);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        drawBar(mc, BACKGROUND, x, y, BAR_WIDTH);
        int filled = MathHelper
            .ceiling_float_int(MathHelper.clamp_float(ClientRaidState.progress, 0.0F, 1.0F) * BAR_WIDTH);
        if (filled > 0) {
            drawBar(mc, PROGRESS, x, y, filled);
        }
        String text = getTitle(status);
        this.title.setText(text);
        this.title.x = (screenWidth - mc.fontRenderer.getStringWidth(text)) / 2;
        this.title.y = y - 9;
        this.title.render(event.mouseX, event.mouseY);
        GL11.glPopAttrib();
    }

    private static void drawBar(Minecraft mc, ResourceLocation texture, int x, int y, int width) {
        mc.getTextureManager()
            .bindTexture(texture);
        Gui.func_146110_a(x, y, 0.0F, 0.0F, width, BAR_HEIGHT, BAR_WIDTH, BAR_HEIGHT);
    }

    private static String getTitle(Raid.Status status) {
        String raid = StatCollector.translateToLocal("raid.retromcrenewed.title");
        switch (status) {
            case VICTORY:
                return raid + " - " + StatCollector.translateToLocal("raid.retromcrenewed.victory");
            case LOSS:
                return raid + " - " + StatCollector.translateToLocal("raid.retromcrenewed.defeat");
            default:
                return ClientRaidState.remainingRaiders > 0 ? raid + " - "
                    + StatCollector.translateToLocalFormatted(
                        "raid.retromcrenewed.raiders_remaining",
                        ClientRaidState.remainingRaiders)
                    : raid;
        }
    }
}
