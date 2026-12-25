package com.marrybye.retromcrenewed.modules.text.client;

import java.util.Arrays;

import net.minecraft.block.Block;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.inventory.GuiEditSign;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.client.resources.I18n;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.shape.IShapeTile;
import com.marrybye.retromcrenewed.common.shape.ShapeMaterial;

/** SignEditScreen of 26.4. */
final class SignScreen extends GuiEditSign {

    private static final int LINES = 4;
    private static final int LINE_HEIGHT = 10;
    /** SignBlockEntity.getMaxTextLineWidth */
    private static final int LINE_WIDTH = 90;
    private static final int CHARACTER_LIMIT = 384;
    private static final int TEXT_OFFSET = -26;
    private static final float BACKGROUND_SCALE = 3.9F;
    private static final int TEXTURE_WIDTH = 24;
    private static final int TEXTURE_HEIGHT = 26;
    /** Without the post. */
    private static final int BOARD_HEIGHT = 12;

    private final TileEntitySign sign;
    private final TextEditor[] lines = new TextEditor[LINES];
    private int focused;

    SignScreen(TileEntitySign sign) {
        super(sign);
        this.sign = sign;
    }

    @Override
    public void initGui() {
        super.initGui();
        GuiButton done = (GuiButton) this.buttonList.get(0);
        done.width = 150;
        done.xPosition = (this.width - done.width) / 2;
        done.yPosition = this.height - 27;
        for (int i = 0; i < LINES; i++) {
            int line = i;
            this.lines[i] = new TextEditor(
                this.fontRendererObj,
                LINE_WIDTH,
                LINE_HEIGHT,
                1,
                CHARACTER_LIMIT,
                true,
                text -> this.sign.signText[line] = text)
                    .at((this.width - LINE_WIDTH) / 2, this.textTop() + i * LINE_HEIGHT)
                    .setValue(this.sign.signText[i]);
        }
    }

    private int textTop() {
        return this.height / 2 - LINES * LINE_HEIGHT / 2 + TEXT_OFFSET;
    }

    /** Somebody has broken it. */
    @Override
    public void updateScreen() {
        super.updateScreen();
        if (this.sign.isInvalid()) this.mc.displayGuiScreen(null);
    }

    @Override
    protected void keyTyped(char typed, int key) {
        if (key == Keyboard.KEY_ESCAPE) {
            super.keyTyped(typed, key);
        } else if (key == Keyboard.KEY_UP) {
            this.focus(this.focused + LINES - 1);
        } else if (key == Keyboard.KEY_DOWN || key == Keyboard.KEY_RETURN
            || key == Keyboard.KEY_NUMPADENTER
            || key == Keyboard.KEY_TAB) {
                this.focus(this.focused + 1);
            } else {
                this.lines[this.focused].keyTyped(typed, key);
            }
    }

    private void focus(int line) {
        this.focused = line % LINES;
        this.lines[this.focused].focus();
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) {
        super.mouseClicked(mouseX, mouseY, button);
        for (int i = 0; i < LINES && button == 0; i++) {
            if (this.lines[i].click(mouseX, mouseY)) this.focused = i;
        }
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int button, long time) {
        if (button == 0) this.lines[this.focused].drag(mouseX, mouseY);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        this.drawCenteredString(this.fontRendererObj, I18n.format("sign.edit"), this.width / 2, 12, 0xFFFFFF);
        Block block = this.sign.getWorldObj()
            .getBlock(this.sign.xCoord, this.sign.yCoord, this.sign.zCoord);
        block.setBlockBoundsBasedOnState(this.sign.getWorldObj(), this.sign.xCoord, this.sign.yCoord, this.sign.zCoord);
        boolean wall = block.getBlockBoundsMaxY() < 1.0D;
        String wood = block == Blocks.standing_sign || block == Blocks.wall_sign ? "oak"
            : this.sign instanceof IShapeTile tile ? getPicture(tile.getShapeMaterial()) : null;
        if (wood == null) this.drawSignOfMod(wall);
        else this.drawPicture(wood, wall);
        for (int i = 0; i < LINES; i++) this.lines[i].draw(i == this.focused, mouseX, mouseY);
        for (Object button : this.buttonList) ((GuiButton) button).drawButton(this.mc, mouseX, mouseY);
    }

    /** Null for woods of other mods. */
    private static String getPicture(ShapeMaterial material) {
        return material.isForeign() ? null : material.name;
    }

    private void drawPicture(String wood, boolean wall) {
        this.mc.getTextureManager()
            .bindTexture(new ResourceLocation(RetroMCRenewed.MODID, "textures/gui/signs/" + wood + ".png"));
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glPushMatrix();
        GL11.glTranslatef(this.width / 2.0F, this.height / 2.0F, 0.0F);
        GL11.glScalef(BACKGROUND_SCALE, BACKGROUND_SCALE, 1.0F);
        int height = wall ? BOARD_HEIGHT : TEXTURE_HEIGHT;
        func_146110_a(
            -TEXTURE_WIDTH / 2,
            -TEXTURE_HEIGHT / 2,
            0.0F,
            0.0F,
            TEXTURE_WIDTH,
            height,
            TEXTURE_WIDTH,
            TEXTURE_HEIGHT);
        GL11.glPopMatrix();
    }

    /** As in 1.7.10, but without its text and at the place of the picture. */
    private void drawSignOfMod(boolean wall) {
        int meta = this.sign.getBlockMetadata();
        float angle = wall ? meta == 2 ? 180.0F : meta == 4 ? 90.0F : meta == 5 ? -90.0F : 0.0F : meta * 22.5F;
        float middle = wall ? 1.2917F : 0.9792F;
        String[] text = this.sign.signText.clone();
        Arrays.fill(this.sign.signText, "");
        GL11.glPushMatrix();
        GL11.glTranslatef(this.width / 2.0F, this.height / 2.0F + TEXT_OFFSET, 50.0F);
        GL11.glScalef(-93.75F, -93.75F, -93.75F);
        GL11.glRotatef(180.0F + angle, 0.0F, 1.0F, 0.0F);
        GL11.glTranslatef(0.0F, middle - 1.0625F, 0.0F);
        TileEntityRendererDispatcher.instance.renderTileEntityAt(this.sign, -0.5D, -0.75D, -0.5D, 0.0F);
        GL11.glPopMatrix();
        System.arraycopy(text, 0, this.sign.signText, 0, LINES);
    }
}
