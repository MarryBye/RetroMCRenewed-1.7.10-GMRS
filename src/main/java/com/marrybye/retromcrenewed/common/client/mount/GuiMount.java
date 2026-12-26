package com.marrybye.retromcrenewed.common.client.mount;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.common.client.gui.GuiSprite;
import com.marrybye.retromcrenewed.common.client.gui.slots.SlotOutline;
import com.marrybye.retromcrenewed.common.client.gui.slots.WindowPanel;
import com.marrybye.retromcrenewed.common.mount.ContainerMount;

/** The screen of horses with a second window for the chest. */
public final class GuiMount extends GuiContainer {

    private static final ResourceLocation TEXTURE = new ResourceLocation("textures/gui/container/horse.png");
    private static final GuiSprite CHEST = GuiSprite.own("container/slot/chest", 16, 16, 0);
    private static final int TEXT_COLOR = 4210752;
    private static final int WINDOW_HEIGHT = 166;
    /** In front of the picture of the animal. */
    private static final int PREVIEW_HEIGHT = 46;
    private static final int PREVIEW_SCALE = 17;

    private final EntityPlayer player;
    private final ContainerMount container;

    public GuiMount(EntityPlayer player, ContainerMount container) {
        super(container);
        this.player = player;
        this.container = container;
        this.resize();
    }

    private void resize() {
        int chest = this.container.getChestWidth();
        this.xSize = ContainerMount.WINDOW_WIDTH + (chest == 0 ? 0 : ContainerMount.GAP + chest);
        this.ySize = Math.max(WINDOW_HEIGHT, this.container.getChestHeight());
        this.guiLeft = (this.width - this.xSize) / 2;
        this.guiTop = (this.height - this.ySize) / 2;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        if (this.container.arrange()) this.resize();
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        this.fontRendererObj.drawString(this.container.mount.getCommandSenderName(), 8, 6, TEXT_COLOR);
        this.fontRendererObj
            .drawString(I18n.format(this.player.inventory.getInventoryName()), 8, WINDOW_HEIGHT - 94, TEXT_COLOR);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        int x = this.guiLeft;
        int y = this.guiTop;
        GL11.glColor4f(1, 1, 1, 1);
        this.mc.getTextureManager()
            .bindTexture(TEXTURE);
        this.drawTexturedModalRect(x, y, 0, 0, ContainerMount.WINDOW_WIDTH, WINDOW_HEIGHT);
        // The slot for the armour of horses.
        this.drawTexturedModalRect(x + 7, y + 35, 0, WINDOW_HEIGHT + 54, 18, 18);
        int slots = this.container.getSlots();
        if (slots > 0) {
            WindowPanel.draw(
                this,
                x + ContainerMount.WINDOW_WIDTH + ContainerMount.GAP,
                y,
                this.container.getChestWidth(),
                this.container.getChestHeight());
            for (int i = 0; i < slots; i++) {
                Slot slot = this.container.getSlot(2 + i);
                WindowPanel.drawSlot(this, x + slot.xDisplayPosition - 1, y + slot.yDisplayPosition - 1);
            }
        }
        ContainerMount.GearSlot gear = (ContainerMount.GearSlot) this.container.getSlot(0);
        if (!gear.getHasStack()) SlotOutline.draw(gear.owner.getGearExample(), x + 8, y + 18);
        ItemStack bags = gear.owner.getChestExample();
        if (slots == 0 && bags != null) SlotOutline.draw(bags, x + 8, y + 36);
        else if (slots == 0) CHEST.draw(x + 8, y + 36, 16, 16);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glColor4f(1, 1, 1, 1);
        EntityLivingBase mount = this.container.mount;
        GuiInventory.func_147046_a(
            x + 51,
            y + 64,
            Math.min(PREVIEW_SCALE, (int) (PREVIEW_HEIGHT / Math.max(mount.height, 1.6F * mount.width))),
            x + 51 - mouseX,
            y + 25 - mouseY,
            mount);
    }
}
