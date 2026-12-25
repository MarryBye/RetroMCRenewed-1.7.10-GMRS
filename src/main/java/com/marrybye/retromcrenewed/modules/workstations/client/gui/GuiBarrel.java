package com.marrybye.retromcrenewed.modules.workstations.client.gui;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.common.ui.widget.UiText;
import com.marrybye.retromcrenewed.modules.workstations.block.TileEntityBarrel;
import com.marrybye.retromcrenewed.modules.workstations.container.ContainerBarrel;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class GuiBarrel extends GuiContainer {

    private static final ResourceLocation TEXTURE = new ResourceLocation("textures/gui/container/generic_54.png");
    private static final int CONTENT_HEIGHT = 3 * 18 + 17;
    private static final int VANILLA_TEXT_COLOR = 0xFF404040;
    private final UiText titleLabel = new UiText("").setColor(VANILLA_TEXT_COLOR);
    private final UiText inventoryLabel = new UiText("").setColor(VANILLA_TEXT_COLOR);

    public GuiBarrel(InventoryPlayer playerInv, TileEntityBarrel barrel, int x, int y, int z) {
        super(new ContainerBarrel(playerInv, barrel, x, y, z));
        this.xSize = 176;
        this.ySize = CONTENT_HEIGHT + 96;
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        String title = I18n.format("container.retromcrenewed.barrel");
        this.titleLabel.setText(title);
        this.titleLabel.x = 8;
        this.titleLabel.y = 6;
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
            .bindTexture(TEXTURE);
        int k = (this.width - this.xSize) / 2;
        int l = (this.height - this.ySize) / 2;
        // The picture has room for six rows.
        this.drawTexturedModalRect(k, l, 0, 0, this.xSize, CONTENT_HEIGHT);
        this.drawTexturedModalRect(k, l + CONTENT_HEIGHT, 0, 126, this.xSize, 96);
    }
}
