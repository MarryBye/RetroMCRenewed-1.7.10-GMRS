package com.marrybye.retromcrenewed.modules.signs.client;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.resources.I18n;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.client.shape.ShapeIcons;
import com.marrybye.retromcrenewed.common.client.sign.SignTexts;
import com.marrybye.retromcrenewed.common.client.text.FormatBar;
import com.marrybye.retromcrenewed.common.client.text.TextEditor;
import com.marrybye.retromcrenewed.common.shape.IShapeTile;
import com.marrybye.retromcrenewed.common.shape.Shape;
import com.marrybye.retromcrenewed.common.shape.ShapeMaterial;
import com.marrybye.retromcrenewed.common.sign.SignData;
import com.marrybye.retromcrenewed.common.sign.SignKind;
import com.marrybye.retromcrenewed.modules.signs.SignsConfig;
import com.marrybye.retromcrenewed.modules.signs.SignsNetwork;

/** SignEditScreen and HangingSignEditScreen of 26.4, with buttons for the style of the letters. */
final class SignScreen extends GuiScreen {

    private static final int DONE = 0;
    private static final int TITLE_TOP = 6;
    private static final int BAR_TOP = 18;
    private static final int BAR_WIDTH = 330;
    private static final double MAX_DISTANCE = 8.5D;

    private static final float SCALE = 3.9F;
    private static final int WIDTH = 24;
    private static final int HEIGHT = 26;
    /** Without the post. */
    private static final int BOARD_HEIGHT = 12;
    private static final int TEXT_OFFSET = -26;

    private static final float HANGING_SCALE = 4.5F;
    private static final int HANGING_SIZE = 16;
    private static final int HANGING_BOARD_TOP = 6;
    private static final int HANGING_TEXT_OFFSET = -22;

    private final TileEntitySign sign;
    private final SignKind kind;
    private final int side;
    private final TextEditor[] lines = new TextEditor[SignData.LINES];
    private FormatBar bar;
    private int focused;
    private boolean found;

    SignScreen(TileEntitySign sign, SignKind kind, int side) {
        this.sign = sign;
        this.kind = kind;
        this.side = side;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void initGui() {
        Keyboard.enableRepeatEvents(true);
        this.buttonList.clear();
        this.buttonList
            .add(new GuiButton(DONE, this.width / 2 - 75, this.height - 27, 150, 20, I18n.format("gui.done")));
        String[] text = SignData.getLines(this.sign, this.side);
        for (int i = 0; i < this.lines.length; i++) {
            int line = i;
            this.lines[i] = new TextEditor(
                this.fontRendererObj,
                this.kind.lineWidth,
                this.kind.lineHeight,
                1,
                SignData.MAX_LETTERS,
                true,
                written -> this.write(line, written))
                    .at((this.width - this.kind.lineWidth) / 2, this.textTop() + i * this.kind.lineHeight)
                    .setValue(text[i]);
            if (SignsConfig.styles) this.lines[i].styled();
        }
        SignData data = SignData.of(this.sign);
        this.bar = new FormatBar(this.fontRendererObj, () -> this.lines[this.focused]).add(
            "glowing",
            "*",
            () -> data.setGlowing(this.side, !data.isGlowing(this.side)),
            () -> data.isGlowing(this.side));
        int barWidth = Math.min(BAR_WIDTH, this.width - 8);
        this.bar.arrange((this.width - barWidth) / 2, BAR_TOP, barWidth);
    }

    private int textTop() {
        return this.height / 2 - SignData.LINES * this.kind.lineHeight / 2
            + (this.kind == SignKind.HANGING ? HANGING_TEXT_OFFSET : TEXT_OFFSET);
    }

    /** The one in the world, which others see only when the player is done. */
    private TileEntitySign getPlaced() {
        return this.mc.theWorld != null && this.mc.theWorld
            .getTileEntity(this.sign.xCoord, this.sign.yCoord, this.sign.zCoord) instanceof TileEntitySign placed
                ? placed
                : null;
    }

    private void write(int line, String text) {
        SignData.getLines(this.sign, this.side)[line] = text;
        TileEntitySign placed = this.getPlaced();
        if (placed != null) SignData.getLines(placed, this.side)[line] = text;
    }

    @Override
    public void updateScreen() {
        this.bar.update();
        TileEntitySign placed = this.getPlaced();
        // Somebody has broken it, or the player was pushed away.
        if (this.found && placed == null
            || this.mc.thePlayer.getDistance(this.sign.xCoord + 0.5D, this.sign.yCoord + 0.5D, this.sign.zCoord + 0.5D)
                > MAX_DISTANCE)
            this.mc.displayGuiScreen(null);
        this.found |= placed != null;
    }

    @Override
    public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);
        if (this.mc.getNetHandler() != null) SignsNetwork.update(this.sign, this.side);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (button.id == DONE) this.mc.displayGuiScreen(null);
    }

    @Override
    protected void keyTyped(char typed, int key) {
        if (SignsConfig.styles && this.bar.keyTyped(typed, key)) return;
        switch (key) {
            case Keyboard.KEY_ESCAPE -> this.mc.displayGuiScreen(null);
            case Keyboard.KEY_UP -> this.focus(this.focused + SignData.LINES - 1);
            case Keyboard.KEY_DOWN, Keyboard.KEY_RETURN, Keyboard.KEY_NUMPADENTER, Keyboard.KEY_TAB -> this
                .focus(this.focused + 1);
            default -> this.lines[this.focused].keyTyped(typed, key);
        }
    }

    private void focus(int line) {
        this.focused = line % SignData.LINES;
        this.lines[this.focused].focus();
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) {
        super.mouseClicked(mouseX, mouseY, button);
        if (SignsConfig.styles && this.bar.click(mouseX, mouseY, button) || button != 0) return;
        for (int i = 0; i < this.lines.length; i++) if (this.lines[i].click(mouseX, mouseY)) this.focused = i;
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int button, long time) {
        if (button == 0) this.lines[this.focused].drag(mouseX, mouseY);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        this.drawCenteredString(
            this.fontRendererObj,
            I18n.format(this.kind == SignKind.HANGING ? "retromcrenewed.hanging_sign.edit" : "sign.edit"),
            this.width / 2,
            TITLE_TOP,
            0xFFFFFF);
        this.drawSign();
        int color = SignTexts.getColor(SignData.of(this.sign), this.side);
        for (int i = 0; i < this.lines.length; i++) {
            this.lines[i].setColor(color)
                .draw(i == this.focused && !this.bar.isTyping(), mouseX, mouseY);
        }
        super.drawScreen(mouseX, mouseY, partialTicks);
        if (!SignsConfig.styles) return;
        this.bar.draw(mouseX, mouseY);
        String tooltip = this.bar.getTooltip(mouseX, mouseY);
        if (tooltip != null) this.drawCreativeTabHoveringText(tooltip, mouseX, mouseY);
        GL11.glDisable(GL11.GL_LIGHTING);
    }

    private void drawSign() {
        boolean hanging = this.kind == SignKind.HANGING;
        ShapeMaterial material = this.sign instanceof IShapeTile tile ? tile.getShapeMaterial() : null;
        boolean foreign = material != null && material.isForeign();
        String wood = foreign ? "oak" : material == null ? "oak" : material.name;
        float scale = hanging ? HANGING_SCALE : SCALE;
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glPushMatrix();
        GL11.glTranslatef(this.width / 2.0F, this.height / 2.0F, 0.0F);
        GL11.glScalef(scale, scale, 1.0F);
        if (hanging) {
            // The chains look the same on all woods.
            this.bindPicture("hanging_signs/", wood);
            drawPicture(-HANGING_SIZE / 2, -HANGING_SIZE, HANGING_SIZE, foreign ? HANGING_BOARD_TOP : HANGING_SIZE, 16);
            if (foreign) {
                // The board from the texture of the block.
                IIcon icon = ShapeIcons.getSign(material, Shape.HANGING_SIGN);
                this.bindBlocks();
                drawIcon(icon, -7, -10, 14, 10, 1, 8);
            }
        } else {
            int height = this.kind == SignKind.WALL ? BOARD_HEIGHT : HEIGHT;
            if (foreign) {
                IIcon icon = ShapeIcons.getSign(material, Shape.SIGN);
                this.bindBlocks();
                drawIcon(icon, -WIDTH / 2, -HEIGHT / 2, WIDTH, BOARD_HEIGHT, 0, 1);
                if (height == HEIGHT) drawIcon(icon, -1, BOARD_HEIGHT - HEIGHT / 2, 2, HEIGHT - BOARD_HEIGHT, 14, 0);
            } else {
                this.bindPicture("signs/", wood);
                drawPicture(-WIDTH / 2, -HEIGHT / 2, WIDTH, height, HEIGHT);
            }
        }
        GL11.glPopMatrix();
    }

    private void bindPicture(String folder, String wood) {
        this.mc.getTextureManager()
            .bindTexture(new ResourceLocation(RetroMCRenewed.MODID, "textures/gui/" + folder + wood + ".png"));
    }

    private void bindBlocks() {
        this.mc.getTextureManager()
            .bindTexture(TextureMap.locationBlocksTexture);
    }

    /** The upper part of a picture. */
    private static void drawPicture(int x, int y, int width, int height, int fullHeight) {
        func_146110_a(x, y, 0.0F, 0.0F, width, height, width, fullHeight);
    }

    /** A part of a texture with 32 pixels; its corner is in the sixteenths of models. */
    private static void drawIcon(IIcon icon, int x, int y, int width, int height, int u, int v) {
        Tessellator tessellator = Tessellator.instance;
        double left = icon.getInterpolatedU(u);
        double right = icon.getInterpolatedU(u + width / 2.0D);
        double top = icon.getInterpolatedV(v);
        double bottom = icon.getInterpolatedV(v + height / 2.0D);
        tessellator.startDrawingQuads();
        tessellator.addVertexWithUV(x, y + height, 0.0D, left, bottom);
        tessellator.addVertexWithUV(x + width, y + height, 0.0D, right, bottom);
        tessellator.addVertexWithUV(x + width, y, 0.0D, right, top);
        tessellator.addVertexWithUV(x, y, 0.0D, left, top);
        tessellator.draw();
    }
}
