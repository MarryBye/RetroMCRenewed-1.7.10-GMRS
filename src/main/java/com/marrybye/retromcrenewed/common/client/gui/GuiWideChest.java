package com.marrybye.retromcrenewed.common.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiChest;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;
import net.minecraft.inventory.ContainerChest;
import net.minecraft.inventory.IInventory;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.GuiOpenEvent;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.common.inventory.ContainerWideChest;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** The screen of a {@link ContainerWideChest}, put together from parts of the one of 1.7.10. */
public class GuiWideChest extends GuiContainer {

    private static final ResourceLocation TEXTURE = new ResourceLocation("textures/gui/container/generic_54.png");
    private static final int TEXT_COLOR = 4210752;
    private static final int BORDER = 7;
    private static final int TOP = 17;
    private static final int SLOT = 18;
    /** Of the texture. */
    private static final int WIDTH = 176;
    private static final int HEIGHT = 222;
    private static final int INVENTORY_TOP = 139;
    private static final int INVENTORY_HEIGHT = 76;
    private static final int INVENTORY_WIDTH = 162;

    private final IInventory player;
    private final IInventory chest;
    private final int columns;
    private final int rows;

    public GuiWideChest(IInventory player, IInventory chest) {
        this(new ContainerWideChest(player, chest), player, chest);
    }

    protected GuiWideChest(ContainerWideChest container, IInventory player, IInventory chest) {
        super(container);
        this.player = player;
        this.chest = chest;
        this.columns = container.columns;
        this.rows = container.rows;
        this.xSize = 2 * BORDER + this.columns * SLOT;
        this.ySize = 114 + this.rows * SLOT;
    }

    private static String getName(IInventory inventory) {
        return inventory.hasCustomInventoryName() ? inventory.getInventoryName()
            : I18n.format(inventory.getInventoryName());
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        this.fontRendererObj.drawString(getName(this.chest), 8, 6, TEXT_COLOR);
        this.fontRendererObj
            .drawString(getName(this.player), (this.xSize - INVENTORY_WIDTH) / 2 + 1, this.ySize - 94, TEXT_COLOR);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GL11.glColor4f(1, 1, 1, 1);
        this.mc.getTextureManager()
            .bindTexture(TEXTURE);
        int x = this.guiLeft;
        int y = this.guiTop;
        int bottom = y + this.ySize;
        int inner = this.columns * SLOT;
        int right = x + BORDER + inner;
        // The panel: corners as they are, edges and the middle stretched from pixels without slots.
        this.drawTexturedModalRect(x, y, 0, 0, BORDER, TOP);
        this.drawTexturedModalRect(right, y, WIDTH - BORDER, 0, BORDER, TOP);
        stretch(x + BORDER, y, inner, TOP, BORDER, 0, INVENTORY_WIDTH, TOP);
        int middle = this.ySize - TOP - BORDER;
        stretch(x, y + TOP, BORDER, middle, 0, INVENTORY_TOP, BORDER, 1);
        stretch(right, y + TOP, BORDER, middle, WIDTH - BORDER, INVENTORY_TOP, BORDER, 1);
        stretch(x + BORDER, y + TOP, inner, middle, BORDER, 127, INVENTORY_WIDTH, 1);
        this.drawTexturedModalRect(x, bottom - BORDER, 0, HEIGHT - BORDER, BORDER, BORDER);
        this.drawTexturedModalRect(right, bottom - BORDER, WIDTH - BORDER, HEIGHT - BORDER, BORDER, BORDER);
        stretch(x + BORDER, bottom - BORDER, inner, BORDER, BORDER, HEIGHT - BORDER, INVENTORY_WIDTH, BORDER);
        for (int i = 0; i < this.chest.getSizeInventory(); i++) this.drawTexturedModalRect(
            x + BORDER + i % this.columns * SLOT,
            y + TOP + i / this.columns * SLOT,
            BORDER,
            TOP,
            SLOT,
            SLOT);
        this.drawTexturedModalRect(
            x + (this.xSize - INVENTORY_WIDTH) / 2,
            bottom - BORDER - INVENTORY_HEIGHT,
            BORDER,
            INVENTORY_TOP,
            INVENTORY_WIDTH,
            INVENTORY_HEIGHT);
    }

    private static void stretch(int x, int y, int width, int height, int u, int v, int fromWidth, int fromHeight) {
        func_152125_a(x, y, u, v, fromWidth, fromHeight, width, height, 256, 256);
    }

    /** Chests that are too large for the screen of 1.7.10 get this one, also those of other mods. */
    public static final class Opener {

        @SubscribeEvent
        public void onOpen(GuiOpenEvent event) {
            if (event.gui == null || event.gui.getClass() != GuiChest.class) return;
            IInventory chest = ((ContainerChest) ((GuiChest) event.gui).inventorySlots).getLowerChestInventory();
            if (ContainerWideChest.isNeeded(chest.getSizeInventory()))
                event.gui = new GuiWideChest(Minecraft.getMinecraft().thePlayer.inventory, chest);
        }
    }
}
