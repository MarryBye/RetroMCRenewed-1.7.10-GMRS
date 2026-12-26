package com.marrybye.retromcrenewed.modules.workstations.client.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.model.ModelBook;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.init.Items;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnchantmentNameParts;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.util.glu.Project;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.client.gui.Cursors;
import com.marrybye.retromcrenewed.common.client.gui.GuiSprite;
import com.marrybye.retromcrenewed.common.client.gui.slots.SlotOutline;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcons;
import com.marrybye.retromcrenewed.modules.workstations.container.ContainerEnchantingTable;

/** EnchantmentScreen and EnchantmentOptionButton of 26.4, and a button for other offers. */
public class GuiEnchantingTable extends GuiStationContainer {

    private static final ResourceLocation BOOK = new ResourceLocation("textures/entity/enchanting_table_book.png");
    private static final String SPRITES = "container/enchanting_table/";
    private static final GuiSprite SLOT = sprite("enchantment_slot");
    private static final GuiSprite SLOT_DISABLED = sprite("enchantment_slot_disabled");
    private static final GuiSprite SLOT_HIGHLIGHTED = sprite("enchantment_slot_highlighted");
    private static final String KEYS = "container.retromcrenewed.enchant.";
    private static final ItemStack LAPIS = new ItemStack(Items.dye, 1, 4);

    private static final int LEFT = 60;
    private static final int TOP = 14;
    private static final int WIDTH = 108;
    private static final int HEIGHT = 19;
    private static final int TEXT_WIDTH = 86;

    private static final int REFRESH_X = 156;
    private static final int REFRESH_Y = 72;
    private static final int REFRESH_SIZE = 11;

    private static final int NAME = 0x685E4A;
    private static final int NAME_HIGHLIGHTED = 0xFFFF80;
    private static final int NAME_DISABLED = 0x342F25;
    private static final int COST = 0x80FF20;
    private static final int COST_DISABLED = 0x407F10;

    private final ContainerEnchantingTable table;
    private final ModelBook book = new ModelBook();
    private final Random random = new Random();
    private ItemStack last;
    private float flip;
    private float lastFlip;
    private float flipTarget;
    private float flipSpeed;
    private float open;
    private float lastOpen;

    public GuiEnchantingTable(ContainerEnchantingTable table) {
        super(
            table,
            new ResourceLocation(RetroMCRenewed.MODID, "textures/gui/container/enchanting_table.png"),
            "container.retromcrenewed.enchant");
        this.table = table;
    }

    private static GuiSprite sprite(String name) {
        return GuiSprite.own(SPRITES + name, WIDTH, HEIGHT, 1);
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
        this.tickBook();
    }

    private void tickBook() {
        ItemStack current = this.table.getSlot(0)
            .getStack();
        if (!ItemStack.areItemStacksEqual(current, this.last)) {
            this.last = current == null ? null : current.copy();
            do {
                this.flipTarget += this.random.nextInt(4) - this.random.nextInt(4);
            } while (Math.abs(this.flip - this.flipTarget) <= 1);
        }
        this.lastFlip = this.flip;
        this.lastOpen = this.open;
        boolean shouldBeOpen = false;
        for (int i = 0; i < ContainerEnchantingTable.OFFERS; i++) shouldBeOpen |= this.table.getCost(i) != 0;
        this.open = MathHelper.clamp_float(this.open + (shouldBeOpen ? 0.2F : -0.2F), 0, 1);
        float difference = MathHelper.clamp_float((this.flipTarget - this.flip) * 0.4F, -0.2F, 0.2F);
        this.flipSpeed += (difference - this.flipSpeed) * 0.9F;
        this.flip += this.flipSpeed;
    }

    private boolean isOver(int mouseX, int mouseY, int x, int y, int width, int height) {
        return mouseX >= this.guiLeft + x && mouseX < this.guiLeft + x + width
            && mouseY >= this.guiTop + y
            && mouseY < this.guiTop + y + height;
    }

    /** The offer or the button for others below the mouse, or -1. */
    private int getButton(int mouseX, int mouseY) {
        for (int i = 0; i < ContainerEnchantingTable.OFFERS; i++)
            if (this.isOver(mouseX, mouseY, LEFT, TOP + HEIGHT * i, WIDTH, HEIGHT)) return i;
        return this.table.getRefreshLevels() >= 0
            && this.isOver(mouseX, mouseY, REFRESH_X, REFRESH_Y, REFRESH_SIZE, REFRESH_SIZE)
                ? ContainerEnchantingTable.REFRESH
                : -1;
    }

    private boolean isActive(int button) {
        return button == ContainerEnchantingTable.REFRESH ? this.table.canRefresh() : this.table.canEnchant(button);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        int button = this.getButton(mouseX, mouseY);
        if (button >= 0 && this.table.enchantItem(this.mc.thePlayer, button))
            this.mc.playerController.sendEnchantPacket(this.table.windowId, button);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        super.drawGuiContainerBackgroundLayer(partialTicks, mouseX, mouseY);
        this.drawBook(partialTicks);
        Slot lapis = this.table.getSlot(1);
        if (!lapis.getHasStack())
            SlotOutline.draw(LAPIS, this.guiLeft + lapis.xDisplayPosition, this.guiTop + lapis.yDisplayPosition);

        int hovered = this.getButton(mouseX, mouseY);
        if (hovered >= 0) Cursors.requestClickable(this.isActive(hovered));
        EnchantmentNameParts.instance.reseedRandomGenerator(this.table.getNameSeed());
        for (int i = 0; i < ContainerEnchantingTable.OFFERS; i++) this.drawOffer(i, hovered == i);
        if (this.table.getRefreshLevels() >= 0)
            this.drawRefresh(hovered == ContainerEnchantingTable.REFRESH, this.table.canRefresh());
        GL11.glColor4f(1, 1, 1, 1);
    }

    private void drawOffer(int offer, boolean isHovered) {
        int x = this.guiLeft + LEFT;
        int y = this.guiTop + TOP + HEIGHT * offer;
        boolean isActive = this.table.canEnchant(offer);
        (!isActive ? SLOT_DISABLED : isHovered ? SLOT_HIGHLIGHTED : SLOT).draw(x, y, WIDTH, HEIGHT);
        int cost = this.table.getCost(offer);
        if (cost == 0) return;
        GuiSprite.own(SPRITES + "level_" + (offer + 1) + (isActive ? "" : "_disabled"), 16, 16, 1)
            .draw(x + 1, y, 16, 16);
        String costText = String.valueOf(cost);
        int width = TEXT_WIDTH - this.fontRendererObj.getStringWidth(costText);
        FontRenderer runes = this.mc.standardGalacticFontRenderer;
        String name = runes.trimStringToWidth(EnchantmentNameParts.instance.generateNewRandomName(), width);
        runes.drawString(name, x + 20, y + 2, !isActive ? NAME_DISABLED : isHovered ? NAME_HIGHLIGHTED : NAME);
        this.fontRendererObj.drawStringWithShadow(costText, x + 20 + width, y + 9, isActive ? COST : COST_DISABLED);
    }

    private void drawRefresh(boolean isHovered, boolean isActive) {
        int x = this.guiLeft + REFRESH_X;
        int y = this.guiTop + REFRESH_Y;
        (!isActive ? SLOT_DISABLED : isHovered ? SLOT_HIGHLIGHTED : SLOT).draw(x, y, REFRESH_SIZE, REFRESH_SIZE);
        float light = isActive ? 1 : 0.5F;
        GL11.glColor4f(light, light, light, 1);
        UiIcons.REFRESH.render(x + 1, y + 1, REFRESH_SIZE - 2, REFRESH_SIZE - 2);
    }

    /** As in 1.7.10, at the place where 26.4 has it. */
    private void drawBook(float partialTicks) {
        ScaledResolution screen = new ScaledResolution(this.mc, this.mc.displayWidth, this.mc.displayHeight);
        int scale = screen.getScaleFactor();
        GL11.glPushMatrix();
        GL11.glMatrixMode(GL11.GL_PROJECTION);
        GL11.glPushMatrix();
        GL11.glLoadIdentity();
        GL11.glViewport(
            (screen.getScaledWidth() - 320) / 2 * scale,
            (screen.getScaledHeight() - 240) / 2 * scale,
            320 * scale,
            240 * scale);
        GL11.glTranslatef(-0.34F, 0.23F, 0);
        Project.gluPerspective(90, 4 / 3.0F, 9, 80);
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glLoadIdentity();
        RenderHelper.enableStandardItemLighting();
        GL11.glTranslatef(0, 3.3F, -16);
        GL11.glScalef(5, 5, 5);
        GL11.glRotatef(180, 0, 0, 1);
        this.mc.getTextureManager()
            .bindTexture(BOOK);
        GL11.glRotatef(20, 1, 0, 0);
        float open = this.lastOpen + (this.open - this.lastOpen) * partialTicks;
        GL11.glTranslatef((1 - open) * 0.2F, (1 - open) * 0.1F, (1 - open) * 0.25F);
        GL11.glRotatef(-(1 - open) * 90 - 90, 0, 1, 0);
        GL11.glRotatef(180, 1, 0, 0);
        float flip = this.lastFlip + (this.flip - this.lastFlip) * partialTicks;
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        this.book.render(null, 0, getPage(flip + 0.25F), getPage(flip + 0.75F), open, 0, 0.0625F);
        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        RenderHelper.disableStandardItemLighting();
        GL11.glMatrixMode(GL11.GL_PROJECTION);
        GL11.glViewport(0, 0, this.mc.displayWidth, this.mc.displayHeight);
        GL11.glPopMatrix();
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPopMatrix();
        GL11.glColor4f(1, 1, 1, 1);
    }

    private static float getPage(float flip) {
        return MathHelper.clamp_float((flip - MathHelper.floor_float(flip)) * 1.6F - 0.3F, 0, 1);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        super.drawScreen(mouseX, mouseY, partialTicks);
        int button = this.getButton(mouseX, mouseY);
        if (button < 0) return;
        List<String> lines = button == ContainerEnchantingTable.REFRESH ? this.getRefreshTooltip()
            : this.getTooltip(button);
        if (!lines.isEmpty()) this.func_146283_a(lines, mouseX, mouseY);
    }

    private List<String> getTooltip(int offer) {
        List<String> lines = new ArrayList<>();
        int cost = this.table.getCost(offer);
        int id = this.table.getClue(offer);
        Enchantment clue = id < 0 || id >= Enchantment.enchantmentsList.length ? null
            : Enchantment.enchantmentsList[id];
        if (cost <= 0 || clue == null) return lines;
        lines.add(
            EnumChatFormatting.WHITE
                + I18n.format(KEYS + "clue", clue.getTranslatedName(this.table.getClueLevel(offer))));
        if (this.mc.thePlayer.capabilities.isCreativeMode) return lines;
        lines.add("");
        if (this.mc.thePlayer.experienceLevel < cost) {
            lines.add(EnumChatFormatting.RED + I18n.format(KEYS + "level.requirement", cost));
        } else this.addPrice(lines, offer + 1, offer + 1);
        return lines;
    }

    private List<String> getRefreshTooltip() {
        List<String> lines = new ArrayList<>();
        lines.add(EnumChatFormatting.WHITE + I18n.format(KEYS + "refresh"));
        if (!this.mc.thePlayer.capabilities.isCreativeMode)
            this.addPrice(lines, this.table.getRefreshLapis(), this.table.getRefreshLevels());
        return lines;
    }

    private void addPrice(List<String> lines, int lapis, int levels) {
        if (lapis > 0) lines.add(
            (this.table.getLapis() >= lapis ? EnumChatFormatting.GRAY : EnumChatFormatting.RED)
                + (lapis == 1 ? I18n.format(KEYS + "lapis.one") : I18n.format(KEYS + "lapis.many", lapis)));
        if (levels > 0) lines.add(
            (Minecraft.getMinecraft().thePlayer.experienceLevel >= levels ? EnumChatFormatting.GRAY
                : EnumChatFormatting.RED)
                + (levels == 1 ? I18n.format(KEYS + "level.one") : I18n.format(KEYS + "level.many", levels)));
    }
}
