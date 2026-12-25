package com.marrybye.retromcrenewed.modules.redstone.client;

import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.client.gui.GuiSprite;
import com.marrybye.retromcrenewed.modules.redstone.crafter.ContainerCrafter;
import com.marrybye.retromcrenewed.modules.redstone.crafter.TileEntityCrafter;

/** CrafterScreen of 26.4. */
final class GuiCrafter extends GuiContainer {

    private static final ResourceLocation TEXTURE = new ResourceLocation(
        RetroMCRenewed.MODID,
        "textures/gui/container/crafter.png");
    private static final ResourceLocation CLICK = new ResourceLocation("gui.button.press");
    private static final GuiSprite DISABLED = GuiSprite.own("container/crafter/disabled_slot", 18, 18, 0);
    private static final GuiSprite POWERED = GuiSprite.own("container/crafter/powered_redstone", 16, 16, 0);
    private static final GuiSprite UNPOWERED = GuiSprite.own("container/crafter/unpowered_redstone", 16, 16, 0);
    private static final int GRID = 9;
    private static final int TEXT = 0x404040;

    private final ContainerCrafter container;

    GuiCrafter(InventoryPlayer player, TileEntityCrafter crafter) {
        super(new ContainerCrafter(player, crafter));
        this.container = (ContainerCrafter) this.inventorySlots;
    }

    @Override
    protected void handleMouseClick(Slot slot, int slotId, int button, int mode) {
        if (slot != null && this.container.isToggle(slot.slotNumber, button, mode, this.mc.thePlayer)) {
            float pitch = this.container.isDisabled(slot.slotNumber) ? 1 : 0.75F;
            this.mc.getSoundHandler()
                .playSound(
                    new PositionedSoundRecord(
                        CLICK,
                        0.4F,
                        pitch,
                        (float) this.mc.thePlayer.posX,
                        (float) this.mc.thePlayer.posY,
                        (float) this.mc.thePlayer.posZ));
        }
        super.handleMouseClick(slot, slotId, button, mode);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GL11.glColor4f(1, 1, 1, 1);
        this.mc.getTextureManager()
            .bindTexture(TEXTURE);
        this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
        for (int i = 0; i < GRID; i++) {
            Slot slot = this.container.getSlot(i);
            if (this.container.isDisabled(i)) DISABLED
                .draw(this.guiLeft + slot.xDisplayPosition - 1, this.guiTop + slot.yDisplayPosition - 1, 18, 18);
        }
        (this.container.isPowered() ? POWERED : UNPOWERED).draw(this.width / 2 + 9, this.height / 2 - 48, 16, 16);
        GL11.glDisable(GL11.GL_BLEND);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        String title = I18n.format("container.retromcrenewed.crafter");
        this.fontRendererObj.drawString(title, (this.xSize - this.fontRendererObj.getStringWidth(title)) / 2, 6, TEXT);
        this.fontRendererObj.drawString(I18n.format("container.inventory"), 8, this.ySize - 94, TEXT);
        for (int i = 0; i < GRID; i++) {
            Slot slot = this.container.getSlot(i);
            if (this.func_146978_c(slot.xDisplayPosition, slot.yDisplayPosition, 16, 16, mouseX, mouseY)
                && !slot.getHasStack()
                && !this.container.isDisabled(i)
                && this.mc.thePlayer.inventory.getItemStack() == null)
                this.drawCreativeTabHoveringText(
                    I18n.format("gui.retromcrenewed.togglable_slot"),
                    mouseX - this.guiLeft,
                    mouseY - this.guiTop);
        }
        GL11.glDisable(GL11.GL_LIGHTING);
    }
}
