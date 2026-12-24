package com.marrybye.retromcrenewed.modules.commands.client;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.WorldSettings.GameType;

import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import com.marrybye.retromcrenewed.common.entity.GameModes;

/** The menu of F3 + F4: GameModeSwitcherScreen in 26.4. */
final class GameModeSwitcherScreen extends GuiScreen {

    private static final ResourceLocation BACKGROUND = texture("container/gamemode_switcher");
    private static final ResourceLocation SLOT = texture("sprites/gamemode_switcher/slot");
    private static final ResourceLocation SELECTION = texture("sprites/gamemode_switcher/selection");
    private static final int SLOT_SIZE = 26;
    private static final int SLOT_DISTANCE = 31;

    // 26.4 shows a map to a treasure for the adventure mode.
    private final GameType[] modes = { GameType.CREATIVE, GameType.SURVIVAL, GameType.ADVENTURE,
        GameModes.getSpectator() };
    private final ItemStack[] icons = { new ItemStack(Blocks.grass), new ItemStack(Items.iron_sword),
        new ItemStack(Items.filled_map), new ItemStack(Items.ender_eye) };
    private int selected;
    private int firstMouseX;
    private int firstMouseY;
    private boolean mouseKnown;

    GameModeSwitcherScreen() {
        GameType mode = GameModeKeys.getPreviousMode();
        if (mode == null) mode = GameModeKeys.getMode() == GameType.CREATIVE ? GameType.SURVIVAL : GameType.CREATIVE;
        for (int i = 0; i < this.modes.length; i++) if (this.modes[i] == mode) this.selected = i;
    }

    private static ResourceLocation texture(String name) {
        return new ResourceLocation("retromcrenewed", "textures/gui/" + name + ".png");
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        int centerX = this.width / 2;
        int top = this.height / 2 - 31;
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.mc.getTextureManager()
            .bindTexture(BACKGROUND);
        Gui.func_146110_a(centerX - 62, top - 27, 0.0F, 0.0F, 125, 75, 128.0F, 128.0F);
        drawCenteredString(
            this.fontRendererObj,
            I18n.format("retromcrenewed.gameMode." + this.modes[this.selected].getName()),
            centerX,
            top - 20,
            0xFFFFFF);
        drawCenteredString(
            this.fontRendererObj,
            I18n.format(
                "retromcrenewed.debug.gamemodes.select_next",
                EnumChatFormatting.AQUA + Keyboard.getKeyName(Keyboard.KEY_F4) + EnumChatFormatting.RESET),
            centerX,
            this.height / 2 + 5,
            0xFFFFFF);
        if (!this.mouseKnown) {
            this.firstMouseX = mouseX;
            this.firstMouseY = mouseY;
            this.mouseKnown = true;
        }
        boolean moved = mouseX != this.firstMouseX || mouseY != this.firstMouseY;
        int left = centerX - (this.modes.length * SLOT_DISTANCE - 5) / 2;
        int hovered = this.selected;
        for (int i = 0; i < this.modes.length; i++) {
            int x = left + i * SLOT_DISTANCE;
            drawSprite(SLOT, x, top);
            if (i == this.selected) drawSprite(SELECTION, x, top);
            drawIcon(this.icons[i], x + 5, top + 5);
            if (moved && mouseX >= x && mouseX < x + SLOT_SIZE && mouseY >= top && mouseY < top + SLOT_SIZE)
                hovered = i;
        }
        this.selected = hovered;
    }

    private void drawSprite(ResourceLocation sprite, int x, int y) {
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.mc.getTextureManager()
            .bindTexture(sprite);
        Gui.func_146110_a(x, y, 0.0F, 0.0F, SLOT_SIZE, SLOT_SIZE, SLOT_SIZE, SLOT_SIZE);
    }

    private void drawIcon(ItemStack icon, int x, int y) {
        RenderHelper.enableGUIStandardItemLighting();
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        itemRender.renderItemAndEffectIntoGUI(this.fontRendererObj, this.mc.getTextureManager(), icon, x, y);
        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        RenderHelper.disableStandardItemLighting();
    }

    @Override
    public void handleKeyboardInput() {
        int key = Keyboard.getEventKey();
        if (Keyboard.getEventKeyState()) {
            if (key == Keyboard.KEY_F4) {
                this.mouseKnown = false;
                this.selected = (this.selected + 1) % this.modes.length;
                return;
            }
        } else if (key == Keyboard.KEY_F3) {
            GameModeKeys.released();
            GameModeKeys.switchTo(this.modes[this.selected]);
            this.mc.displayGuiScreen(null);
            return;
        }
        super.handleKeyboardInput();
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
