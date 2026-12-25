package com.marrybye.retromcrenewed.modules.text.client;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreenBook;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.common.client.text.FormatBar;
import com.marrybye.retromcrenewed.common.client.text.TextEditor;
import com.marrybye.retromcrenewed.mixins.early.text.client.GuiScreenBookAccessor;

/** BookEditScreen, BookSignScreen and BookViewScreen of 26.4. */
final class BookScreen extends GuiScreenBook {

    private static final ResourceLocation TEXTURE = new ResourceLocation("textures/gui/book.png");
    private static final int IMAGE_SIZE = 192;
    private static final int TOP = 2;
    private static final int TEXT_WIDTH = 114;
    private static final int TEXT_TOP = 32;
    private static final int LINE_HEIGHT = 9;
    private static final int LINE_LIMIT = 14;
    private static final int CHARACTER_LIMIT = 1024;
    private static final int TITLE_LIMIT = 15;
    private static final int PAGE_LIMIT = 100;
    private static final int MIN_BAR_WIDTH = 78;

    private static final int FORWARD = 1;
    private static final int BACK = 2;
    private static final int FINALIZE = 5;

    private final EntityPlayer owner;
    private final boolean editable;
    private final GuiScreenBookAccessor book = (GuiScreenBookAccessor) (Object) this;
    private TextEditor page;
    private TextEditor title;
    private FormatBar bar;
    private int shownPage;

    BookScreen(EntityPlayer owner, ItemStack stack, boolean editable) {
        super(owner, stack, editable);
        this.owner = owner;
        this.editable = editable;
    }

    @Override
    public void initGui() {
        super.initGui();
        int left = this.left();
        this.button(FORWARD).xPosition = left + 116;
        this.button(FORWARD).yPosition = TOP + 157;
        this.button(BACK).xPosition = left + 43;
        this.button(BACK).yPosition = TOP + 157;
        this.page = new TextEditor(
            this.fontRendererObj,
            TEXT_WIDTH,
            LINE_HEIGHT,
            LINE_LIMIT,
            CHARACTER_LIMIT,
            false,
            this::setPage).at(left + (this.editable ? 35 : 36), TEXT_TOP)
                .styled();
        this.bar = new FormatBar(this.fontRendererObj, () -> this.page).arrange(4, TEXT_TOP, left - 8);
        this.title = new TextEditor(this.fontRendererObj, TEXT_WIDTH, LINE_HEIGHT, 1, TITLE_LIMIT, true, this::setTitle)
            .at(left + 36, 50)
            .setValue(this.book.text$getTitle());
        this.showPage();
    }

    private int left() {
        return (this.width - IMAGE_SIZE) / 2;
    }

    private GuiButton button(int id) {
        for (Object button : this.buttonList) if (((GuiButton) button).id == id) return (GuiButton) button;
        throw new IllegalStateException("Button " + id);
    }

    private void showPage() {
        NBTTagList pages = this.book.text$getPages();
        this.shownPage = this.book.text$getPage();
        this.page.setValue(pages == null ? "" : pages.getStringTagAt(this.shownPage));
        this.updateButtons();
    }

    /** The game stops at 50 pages. */
    private void updateButtons() {
        this.book.text$updateButtons();
        if (this.shownPage >= PAGE_LIMIT - 1) this.button(FORWARD).visible = false;
    }

    private void setPage(String text) {
        this.book.text$getPages()
            .func_150304_a(this.shownPage, new NBTTagString(text));
        this.book.text$setChanged(true);
    }

    private void setTitle(String title) {
        this.book.text$setTitle(title);
        this.book.text$setChanged(true);
        this.updateButtons();
    }

    private TextEditor editor() {
        return !this.editable ? null : this.book.text$isSigning() ? this.title : this.page;
    }

    /** Next to the page, if there is room. */
    private boolean hasBar() {
        return this.editable && !this.book.text$isSigning() && this.left() >= MIN_BAR_WIDTH;
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        int pages = this.book.text$getPageCount();
        if (button.id == FORWARD && this.editable && this.shownPage == pages - 1 && pages < PAGE_LIMIT) {
            this.book.text$getPages()
                .appendTag(new NBTTagString(""));
            this.book.text$setPageCount(pages + 1);
            this.book.text$setChanged(true);
        }
        super.actionPerformed(button);
        if (this.shownPage == this.book.text$getPage()) this.updateButtons();
        else this.showPage();
    }

    @Override
    protected void keyTyped(char typed, int key) {
        if (this.hasBar() && this.bar.keyTyped(typed, key)) return;
        boolean signing = this.book.text$isSigning();
        if (key == Keyboard.KEY_ESCAPE) {
            this.mc.displayGuiScreen(null);
        } else if (!signing && (key == Keyboard.KEY_PRIOR || key == Keyboard.KEY_NEXT)) {
            GuiButton button = this.button(key == Keyboard.KEY_PRIOR ? BACK : FORWARD);
            if (button.visible) this.actionPerformed(button);
        } else if (signing && (key == Keyboard.KEY_RETURN || key == Keyboard.KEY_NUMPADENTER)) {
            if (this.button(FINALIZE).enabled) this.actionPerformed(this.button(FINALIZE));
        } else if (this.editable) {
            this.editor()
                .keyTyped(typed, key);
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) {
        super.mouseClicked(mouseX, mouseY, button);
        if (this.hasBar() && this.bar.click(mouseX, mouseY, button)) return;
        TextEditor editor = this.editor();
        if (button == 0 && editor != null) editor.click(mouseX, mouseY);
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int button, long time) {
        TextEditor editor = this.editor();
        if (button == 0 && editor != null) editor.drag(mouseX, mouseY);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.mc.getTextureManager()
            .bindTexture(TEXTURE);
        int left = this.left();
        this.drawTexturedModalRect(left, TOP, 0, 0, IMAGE_SIZE, IMAGE_SIZE);
        if (this.book.text$isSigning()) {
            this.drawCentered(I18n.format("book.editTitle"), 34);
            this.title.draw(true, mouseX, mouseY);
            this.drawCentered(
                EnumChatFormatting.DARK_GRAY + I18n.format("book.byAuthor", this.owner.getCommandSenderName()),
                60);
            this.fontRendererObj.drawSplitString(I18n.format("book.finalizeWarning"), left + 36, 82, TEXT_WIDTH, 0);
        } else {
            String number = I18n.format("book.pageIndicator", this.shownPage + 1, this.book.text$getPageCount());
            this.fontRendererObj
                .drawString(number, left + 148 - this.fontRendererObj.getStringWidth(number), TOP + 16, 0);
            this.page.draw(this.editable && !this.bar.isTyping(), mouseX, mouseY);
        }
        for (Object button : this.buttonList) ((GuiButton) button).drawButton(this.mc, mouseX, mouseY);
        if (!this.hasBar()) return;
        this.bar.draw(mouseX, mouseY);
        String tooltip = this.bar.getTooltip(mouseX, mouseY);
        if (tooltip != null) this.drawCreativeTabHoveringText(tooltip, mouseX, mouseY);
        GL11.glDisable(GL11.GL_LIGHTING);
    }

    private void drawCentered(String text, int y) {
        int x = this.left() + 36 + (TEXT_WIDTH - this.fontRendererObj.getStringWidth(text)) / 2;
        this.fontRendererObj.drawString(text, x, y, 0);
    }
}
