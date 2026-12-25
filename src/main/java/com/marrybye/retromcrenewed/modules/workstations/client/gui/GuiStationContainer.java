package com.marrybye.retromcrenewed.modules.workstations.client.gui;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;
import net.minecraft.inventory.Container;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.common.ui.widget.UiText;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class GuiStationContainer extends GuiContainer {

    private static final int VANILLA_TEXT_COLOR = 0xFF404040;
    private final ResourceLocation texture;
    private final String titleKey;
    /** Where the title is; most stations of 26.4 have it at the left edge. */
    protected int titleX = 8;
    protected int titleY = 6;
    private final UiText titleLabel = new UiText("").setColor(VANILLA_TEXT_COLOR);
    private final UiText inventoryLabel = new UiText("").setColor(VANILLA_TEXT_COLOR);

    public GuiStationContainer(Container container, ResourceLocation texture, String titleKey) {
        super(container);
        this.texture = texture;
        this.titleKey = titleKey;
        this.xSize = 176;
        this.ySize = 166;
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        String title = I18n.format(this.titleKey);
        this.titleLabel.setText(title);
        this.titleLabel.x = this.titleX;
        this.titleLabel.y = this.titleY;
        this.titleLabel.render(mouseX, mouseY);
        String inv = I18n.format("container.inventory");
        this.inventoryLabel.setText(inv);
        this.inventoryLabel.x = 8;
        this.inventoryLabel.y = this.ySize - 96 + 2;
        this.inventoryLabel.render(mouseX, mouseY);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.mc.getTextureManager()
            .bindTexture(this.texture);
        int k = (this.width - this.xSize) / 2;
        int l = (this.height - this.ySize) / 2;
        this.drawTexturedModalRect(k, l, 0, 0, this.xSize, this.ySize);
    }
}
