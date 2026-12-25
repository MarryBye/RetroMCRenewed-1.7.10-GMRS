package com.marrybye.retromcrenewed.modules.menu.client.screen;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiSlot;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.storage.SaveFormatComparator;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.common.client.gui.Cursors;
import com.marrybye.retromcrenewed.common.client.gui.GuiSprite;
import com.marrybye.retromcrenewed.mixins.early.menu.client.GuiSelectWorldAccessor;

/** WorldSelectionList of 26.4. */
final class WorldList extends GuiSlot {

    private static final int ICON = 32;
    private static final int ROW_WIDTH = 270;
    private static final GuiSprite JOIN = GuiSprite.own("world_list/join", ICON, ICON, 0);
    private static final GuiSprite JOIN_HIGHLIGHTED = GuiSprite.own("world_list/join_highlighted", ICON, ICON, 0);
    private static final GuiSprite ERROR = GuiSprite.own("world_list/error", ICON, ICON, 0);
    private static final GuiSprite ERROR_HIGHLIGHTED = GuiSprite.own("world_list/error_highlighted", ICON, ICON, 0);

    private final DateFormat dates = new SimpleDateFormat();
    private final Minecraft minecraft = Minecraft.getMinecraft();
    private final SelectWorldAddon addon;
    private final GuiSelectWorldAccessor worlds;

    WorldList(SelectWorldAddon addon, GuiSelectWorldAccessor worlds, GuiScreen screen, int top, int bottom) {
        super(Minecraft.getMinecraft(), screen.width, screen.height, top, bottom, 36);
        this.field_148163_i = false;
        this.addon = addon;
        this.worlds = worlds;
        WorldIcons.forget();
    }

    @Override
    protected int getSize() {
        return this.worlds.menu$getWorlds()
            .size();
    }

    @Override
    public int getListWidth() {
        return ROW_WIDTH;
    }

    @Override
    protected int getScrollBarX() {
        return this.width / 2 + ROW_WIDTH / 2 + 8;
    }

    @Override
    protected boolean isSelected(int index) {
        return index == this.worlds.menu$getSelected();
    }

    /** Scrolls until the whole row can be seen. */
    void show(int index) {
        int y = index * this.slotHeight - getAmountScrolled();
        int visible = this.bottom - this.top - 4 - this.slotHeight;
        if (y < 0) scrollBy(y);
        else if (y > visible) scrollBy(y - visible);
    }

    @Override
    protected void elementClicked(int index, boolean twice, int mouseX, int mouseY) {
        if (index < 0 || index >= getSize()) return;
        this.addon.select(index);
        int x = mouseX - this.width / 2 + ROW_WIDTH / 2 - 2;
        if (!twice && (x < 0 || x >= ICON)) return;
        this.minecraft.getSoundHandler()
            .playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
        this.addon.play(index);
    }

    @Override
    protected void drawBackground() {}

    @Override
    protected void drawSlot(int index, int x, int y, int height, Tessellator tessellator, int mouseX, int mouseY) {
        SaveFormatComparator world = this.worlds.menu$getWorlds()
            .get(index);
        String details = world.getFileName() + " (" + this.dates.format(new Date(world.getLastTimePlayed())) + ")";
        int textX = x + ICON + 3;
        text(world.getDisplayName(), textX, y + 1, 0xFFFFFF);
        text(details, textX, y + 12, 0x808080);
        text(info(world), textX, y + 21, 0x808080);

        this.minecraft.getTextureManager()
            .bindTexture(WorldIcons.get(world.getFileName()));
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        Gui.func_146110_a(x, y, 0.0F, 0.0F, ICON, ICON, ICON, ICON);
        if (func_148124_c(mouseX, mouseY) != index || mouseY < this.top || mouseY >= this.bottom) return;
        Gui.drawRect(x, y, x + ICON, y + ICON, 0xA0909090);
        boolean overIcon = mouseX >= x && mouseX < x + ICON && mouseY >= y && mouseY < y + ICON;
        boolean old = world.requiresConversion();
        GuiSprite sprite = old ? overIcon ? ERROR_HIGHLIGHTED : ERROR : overIcon ? JOIN_HIGHLIGHTED : JOIN;
        sprite.draw(x, y, ICON, ICON);
        if (overIcon) Cursors.requestClickable(true);
    }

    private void text(String text, int x, int y, int color) {
        FontRenderer font = this.minecraft.fontRenderer;
        int width = ROW_WIDTH - 4 - ICON - 3 - 2;
        if (font.getStringWidth(text) > width) {
            text = font.trimStringToWidth(text, width - font.getStringWidth("...")) + "...";
        }
        font.drawStringWithShadow(text, x, y, color);
    }

    private static String info(SaveFormatComparator world) {
        if (world.requiresConversion()) return EnumChatFormatting.RED + ScreenAddon.text("selectWorld.conversion");
        String mode = world.isHardcoreModeEnabled()
            ? EnumChatFormatting.RED + ScreenAddon.text("gameMode.hardcore") + EnumChatFormatting.RESET
            : I18n.format(
                "gameMode." + world.getEnumGameType()
                    .getName());
        return world.getCheatsEnabled() ? mode + ", " + ScreenAddon.text("selectWorld.commands") : mode;
    }
}
