package com.marrybye.retromcrenewed.modules.emi.client.platform;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraftforge.client.event.GuiScreenEvent;

import org.lwjgl.input.Mouse;

import com.marrybye.retromcrenewed.api.emi.EmiApi;
import com.marrybye.retromcrenewed.common.client.gui.DrawnAreas;
import com.marrybye.retromcrenewed.common.client.gui.SelfDrawnScreens;
import com.marrybye.retromcrenewed.modules.emi.client.EmiPort;
import com.marrybye.retromcrenewed.modules.emi.client.RetroEMI;
import com.marrybye.retromcrenewed.modules.emi.client.runtime.EmiDrawContext;
import com.marrybye.retromcrenewed.modules.emi.client.runtime.EmiLog;
import com.marrybye.retromcrenewed.modules.emi.client.runtime.EmiReloadManager;
import com.marrybye.retromcrenewed.modules.emi.client.screen.EmiScreenBase;
import com.marrybye.retromcrenewed.modules.emi.client.screen.EmiScreenManager;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.network.FMLNetworkEvent;

public class EmiEvents implements SelfDrawnScreens.Guest {

    @Override
    public void draw(int mouseX, int mouseY, float partialTicks) {
        render(mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean onMouse() {
        return RetroEMI.handleMouseInput();
    }

    @Override
    public boolean isTyping() {
        return EmiApi.isSearchFocused();
    }

    @Override
    public boolean onKey() {
        return RetroEMI.handleKeyboardInput();
    }

    /** Below the slots of a container. */
    public static void render(int mouseX, int mouseY, float partialTicks) {
        EmiDrawContext context = EmiDrawContext.instance();
        context.push();
        EmiPort.setPositionTexShader();
        EmiScreenManager.render(context, mouseX, mouseY, partialTicks);
        context.pop();
    }

    /** Over the gradient that darkens the world. */
    public static void drawBackground(GuiContainer screen) {
        if (EmiScreenBase.of(screen)
            .isEmpty()) {
            return;
        }
        Minecraft client = Minecraft.getMinecraft();
        int mouseX = Mouse.getX() * screen.width / client.displayWidth;
        int mouseY = screen.height - Mouse.getY() * screen.height / client.displayHeight - 1;
        DrawnAreas.pause(() -> EmiScreenManager.drawBackground(EmiDrawContext.instance(), mouseX, mouseY, 0));
    }

    @SubscribeEvent
    public void renderScreenForeground(GuiScreenEvent.DrawScreenEvent.Pre event) {
        EmiDrawContext context = EmiDrawContext.instance();
        GuiScreen screen = event.gui;
        if (!(screen instanceof GuiContainer)) {
            return;
        }
        EmiScreenBase base = EmiScreenBase.of(screen);
        if (base != null) {
            context.push();
            EmiPort.setPositionTexShader();
            DrawnAreas.pause(
                () -> EmiScreenManager.drawBackground(context, event.mouseX, event.mouseY, event.renderPartialTicks));
            context.pop();
        }
    }

    @SubscribeEvent
    public void postRenderScreen(GuiScreenEvent.DrawScreenEvent.Post event) {
        EmiDrawContext context = EmiDrawContext.instance();
        GuiScreen screen = event.gui;
        if (!(screen instanceof GuiContainer)) {
            return;
        }
        EmiScreenBase base = EmiScreenBase.of(screen);
        if (base != null) {
            context.push();
            EmiPort.setPositionTexShader();
            EmiScreenManager.drawForeground(context, event.mouseX, event.mouseY, event.renderPartialTicks);
            context.pop();
        }
    }

    @SubscribeEvent
    public void onClientDisconnection(FMLNetworkEvent.ClientDisconnectionFromServerEvent event) {
        EmiLog.info("Disconnecting from server, EMI data cleared");
        EmiReloadManager.clear();
        EmiClient.onServer = false;
    }
}
