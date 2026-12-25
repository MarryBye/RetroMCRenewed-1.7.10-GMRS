package com.marrybye.retromcrenewed.modules.workstations.client.gui;

import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.modules.workstations.container.ContainerStonecutter;
import com.marrybye.retromcrenewed.modules.workstations.network.WorkstationsNetwork;

/** StonecutterScreen of 26.4. */
public class GuiStonecutter extends GuiContainer {

    private static final ResourceLocation TEXTURE = new ResourceLocation(
        "retromcrenewed",
        "textures/gui/container/stonecutter.png");
    private static final int VANILLA_TEXT_COLOR = 0x404040;

    private final ContainerStonecutter stonecutter;
    private final UiRecipeGrid grid = new UiRecipeGrid(this::selectRecipe);
    private ItemStack lastInput;

    public GuiStonecutter(InventoryPlayer playerInv, World world, int x, int y, int z) {
        super(new ContainerStonecutter(playerInv, world, x, y, z));
        this.stonecutter = (ContainerStonecutter) this.inventorySlots;
    }

    @Override
    public void initGui() {
        super.initGui();
        this.grid.x = this.guiLeft + 52;
        this.grid.y = this.guiTop + 15;
        refresh();
    }

    private void refresh() {
        ItemStack input = this.stonecutter.getInput(0);
        if (input == null || this.lastInput == null || !input.isItemEqual(this.lastInput)) this.grid.scrollToTop();
        this.lastInput = input == null ? null : input.copy();
        this.grid.setEntries(this.stonecutter.getRecipes(), this.stonecutter.getSelectedRecipeIndex());
    }

    private void selectRecipe(int index) {
        if (index == this.stonecutter.getSelectedRecipeIndex()) return;
        this.stonecutter.setSelectedRecipe(index);
        WorkstationsNetwork.sendSelectStationRecipe(index);
        this.mc.getSoundHandler()
            .playSound(
                PositionedSoundRecord
                    .func_147674_a(new ResourceLocation("retromcrenewed", "ui.stonecutter.select_recipe"), 1.0F));
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        refresh();
        super.drawScreen(mouseX, mouseY, partialTicks);
        ItemStack hovered = this.grid.getHovered(mouseX, mouseY);
        if (hovered != null) this.renderToolTip(hovered, mouseX, mouseY);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        String name = this.stonecutter.isSawmill() ? "sawmill" : "stonecutter";
        this.fontRendererObj.drawString(I18n.format("container.retromcrenewed." + name), 8, 5, VANILLA_TEXT_COLOR);
        this.fontRendererObj.drawString(I18n.format("container.inventory"), 8, this.ySize - 94, VANILLA_TEXT_COLOR);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.mc.getTextureManager()
            .bindTexture(TEXTURE);
        this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
        this.grid.render(mouseX, mouseY);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) {
        if (!this.grid.mouseClicked(mouseX, mouseY, button)) super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int button, long timeSinceLastClick) {
        this.grid.mouseDragged(mouseX, mouseY, button, timeSinceLastClick);
        super.mouseClickMove(mouseX, mouseY, button, timeSinceLastClick);
    }

    @Override
    protected void mouseMovedOrUp(int mouseX, int mouseY, int button) {
        this.grid.mouseReleased(mouseX, mouseY, button);
        super.mouseMovedOrUp(mouseX, mouseY, button);
    }

    @Override
    public void handleMouseInput() {
        super.handleMouseInput();
        int delta = Mouse.getEventDWheel();
        if (delta != 0) this.grid.mouseScrolled(delta);
    }
}
