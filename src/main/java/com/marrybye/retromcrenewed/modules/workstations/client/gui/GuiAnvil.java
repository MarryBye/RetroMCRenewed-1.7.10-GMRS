package com.marrybye.retromcrenewed.modules.workstations.client.gui;

import java.util.List;
import java.util.Locale;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiRepair;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.ContainerRepair;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.common.client.gui.ItemIcon;
import com.marrybye.retromcrenewed.common.client.gui.Wheel;
import com.marrybye.retromcrenewed.common.client.gui.slots.SlotOutline;
import com.marrybye.retromcrenewed.common.client.gui.slots.WindowPanel;
import com.marrybye.retromcrenewed.common.client.input.gamepad.IGamepadSections;
import com.marrybye.retromcrenewed.common.item.ModernItems;
import com.marrybye.retromcrenewed.modules.workstations.anvil.AnvilWork;
import com.marrybye.retromcrenewed.modules.workstations.anvil.IAnvil;
import com.marrybye.retromcrenewed.modules.workstations.anvil.ItemRepairKit;
import com.marrybye.retromcrenewed.modules.workstations.anvil.RepairKit;
import com.marrybye.retromcrenewed.modules.workstations.network.PacketRepairPoints;
import com.marrybye.retromcrenewed.modules.workstations.network.WorkstationsNetwork;

/** The screen of the anvil with a tab for repairs and one for enchantments. It is still one of the game for others. */
public class GuiAnvil extends GuiRepair implements IGamepadSections {

    private static final ResourceLocation TEXTURE = new ResourceLocation("textures/gui/container/anvil.png");
    /** Room for the slider between the slots of the anvil and the inventory. */
    private static final int ADDED = 30;
    private static final int SPLIT = 70;
    private static final int VANILLA_HEIGHT = 166;
    private static final int PLAYER_SLOTS = 3;

    private static final int TAB_WIDTH = 26;
    private static final int TAB_HEIGHT = 26;
    private static final int TAB_TOP = 14;
    private static final int TAB_OVERLAP = 4;
    private static final int REPAIR = 0;
    private static final int ENCHANT = 1;

    private static final int LINE_WIDTH = 160;
    private static final int SLIDER_TOP = 68;
    private static final int COST_TOP = 91;
    private static final int TEXT = 0x404040;
    private static final int PROBLEM = 0xA02020;
    private static final int PAYABLE = 0x80FF20;
    private static final int UNPAYABLE = 0xFF6060;

    private static int lastTab;

    private final ContainerRepair container;
    private final IAnvil anvil;
    private final EntityPlayer player;
    private final Slot left;
    private final Slot right;
    private final Tab[] tabs = new Tab[2];
    private PointSlider slider;
    private int tab = lastTab;
    private ItemStack repaired;

    public GuiAnvil(InventoryPlayer inventory, World world, int x, int y, int z) {
        super(inventory, world, x, y, z);
        this.container = (ContainerRepair) this.inventorySlots;
        this.anvil = (IAnvil) this.inventorySlots;
        this.player = inventory.player;
        this.left = this.container.getSlot(0);
        this.right = this.container.getSlot(1);
        this.ySize = VANILLA_HEIGHT + ADDED;
        for (int i = PLAYER_SLOTS; i < this.container.inventorySlots.size(); i++)
            this.container.getSlot(i).yDisplayPosition += ADDED;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void initGui() {
        super.initGui();
        this.tabs[REPAIR] = new Tab(REPAIR, "repair", ModernItems.find(RepairKit.IRON.getItemName(), 1));
        this.tabs[ENCHANT] = new Tab(ENCHANT, "enchant", new ItemStack(Items.enchanted_book));
        for (Tab button : this.tabs) this.buttonList.add(button);
        this.slider = new PointSlider(2, this.guiLeft + 8, this.guiTop + SLIDER_TOP, LINE_WIDTH, this::choose);
        this.buttonList.add(this.slider);
        update();
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
        ItemStack now = this.left.getStack();
        if (now == null || this.repaired == null || now.getItem() != this.repaired.getItem()) choose(0);
        this.repaired = now;
        update();
    }

    /** What lies in the second slot decides, and the tab that was opened if there is nothing. */
    private void update() {
        if (this.right.getHasStack()) this.tab = ItemRepairKit.getKit(this.right.getStack()) != null ? REPAIR : ENCHANT;
        lastTab = this.tab;
        AnvilWork work = this.anvil.workstations$getWork();
        this.slider.visible = this.tab == REPAIR && work.mostPoints > 0;
        this.slider.show(work.points, work.mostPoints);
    }

    private void choose(int points) {
        if (points == this.anvil.workstations$getChosenPoints()) return;
        this.anvil.workstations$choosePoints(points);
        WorkstationsNetwork.INSTANCE.sendToServer(new PacketRepairPoints(points));
    }

    private void open(int chosen) {
        if (chosen == this.tab) return;
        // Something for the other mode goes back into the inventory, as with Shift.
        if (this.right.getHasStack()) handleMouseClick(this.right, this.right.slotNumber, 0, 1);
        this.tab = chosen;
        update();
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (button instanceof Tab) open(button.id);
    }

    @Override
    public void gamepadSwitchSection(int direction) {
        this.tabs[1 - this.tab].func_146113_a(this.mc.getSoundHandler());
        open(1 - this.tab);
    }

    @Override
    public void handleMouseInput() {
        super.handleMouseInput();
        int delta = Mouse.getEventDWheel();
        if (delta == 0 || !this.slider.visible || !this.slider.func_146115_a()) return;
        float steps = Wheel.steps(delta);
        this.slider.move(Math.round(steps) == 0 ? (int) Math.signum(steps) : Math.round(steps), isShiftKeyDown());
    }

    @Override
    protected void mouseMovedOrUp(int mouseX, int mouseY, int button) {
        super.mouseMovedOrUp(mouseX, mouseY, button);
        if (button >= 0) this.slider.stop();
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        for (Tab button : this.tabs) if (button.id != this.tab) button.drawBackground();
        this.mc.getTextureManager()
            .bindTexture(TEXTURE);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        int x = this.guiLeft;
        int y = this.guiTop;
        drawTexturedModalRect(x, y, 0, 0, this.xSize, SPLIT);
        // The part between the slots is the same in every row.
        for (int added = 0; added < ADDED; added += 10)
            drawTexturedModalRect(x, y + SPLIT + added, 0, SPLIT, this.xSize, 10);
        drawTexturedModalRect(x, y + SPLIT + ADDED, 0, SPLIT, this.xSize, VANILLA_HEIGHT - SPLIT);
        drawTexturedModalRect(x + 59, y + 20, 0, VANILLA_HEIGHT + (this.left.getHasStack() ? 0 : 16), 110, 16);
        boolean isEmpty = !this.container.getSlot(2)
            .getHasStack();
        if (this.left.getHasStack() && this.right.getHasStack() && isEmpty)
            drawTexturedModalRect(x + 99, y + 45, this.xSize, 0, 28, 21);
        this.tabs[this.tab].drawBackground();
        if (!this.right.getHasStack()) SlotOutline
            .draw(this.tabs[this.tab].icon, x + this.right.xDisplayPosition, y + this.right.yDisplayPosition);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_BLEND);
        this.fontRendererObj.drawString(I18n.format(this.tabs[this.tab].displayString), 60, 6, TEXT);
        this.fontRendererObj.drawString(I18n.format("container.inventory"), 8, this.ySize - 94, TEXT);
        if (!this.slider.visible) drawMessage();
        drawCost();
        for (Tab button : this.tabs) if (button.func_146115_a())
            drawCreativeTabHoveringText(I18n.format(button.displayString), mouseX - this.guiLeft, mouseY - this.guiTop);
        GL11.glEnable(GL11.GL_LIGHTING);
    }

    private void drawMessage() {
        AnvilWork work = this.anvil.workstations$getWork();
        String text = "";
        int color = PROBLEM;
        if (work.problem != AnvilWork.Problem.NONE) {
            RepairKit kit = work.level == null ? null : RepairKit.of(work.level);
            text = I18n.format(
                "container.retromcrenewed.anvil.problem." + work.problem.name()
                    .toLowerCase(Locale.ROOT),
                kit == null ? "" : lowerFirst(I18n.format("item.retromcrenewed." + kit.getItemName() + ".name")));
        } else if (!this.left.getHasStack() || !this.right.getHasStack()) {
            text = I18n
                .format("container.retromcrenewed.anvil." + (this.tab == REPAIR ? "repair" : "enchant") + ".hint");
            color = TEXT;
        }
        List<?> lines = this.fontRendererObj.listFormattedStringToWidth(text, LINE_WIDTH);
        for (int i = 0; i < Math.min(3, lines.size()); i++)
            this.fontRendererObj.drawString((String) lines.get(i), 8, SLIDER_TOP + 1 + i * 10, color);
    }

    private static String lowerFirst(String text) {
        return text.isEmpty() ? text
            : text.substring(0, 1)
                .toLowerCase() + text.substring(1);
    }

    private void drawCost() {
        Slot output = this.container.getSlot(2);
        if (this.container.maximumCost <= 0 || !output.getHasStack()) return;
        String text = I18n.format("container.retromcrenewed.anvil.cost", this.container.maximumCost);
        int width = this.fontRendererObj.getStringWidth(text);
        int x = this.xSize - 8 - width;
        drawRect(x - 3, COST_TOP - 2, this.xSize - 7, COST_TOP + 9, 0x60000000);
        this.fontRendererObj
            .drawStringWithShadow(text, x - 1, COST_TOP, output.canTakeStack(this.player) ? PAYABLE : UNPAYABLE);
    }

    /** Stands out of the window on the left. */
    private final class Tab extends GuiButton {

        final ItemStack icon;

        Tab(int id, String name, ItemStack icon) {
            super(
                id,
                GuiAnvil.this.guiLeft - TAB_WIDTH + TAB_OVERLAP,
                GuiAnvil.this.guiTop + TAB_TOP + id * (TAB_HEIGHT + 2),
                TAB_WIDTH - TAB_OVERLAP,
                TAB_HEIGHT,
                "container.retromcrenewed.anvil." + name);
            this.icon = icon;
        }

        void drawBackground() {
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            WindowPanel.draw(GuiAnvil.this, this.xPosition, this.yPosition, TAB_WIDTH + TAB_OVERLAP, TAB_HEIGHT);
            // The open one has no border to the window.
            if (GuiAnvil.this.tab == this.id) WindowPanel
                .drawSurface(GuiAnvil.this.guiLeft - 1, this.yPosition + 3, TAB_OVERLAP * 2 + 2, TAB_HEIGHT - 6);
        }

        @Override
        public void drawButton(Minecraft minecraft, int mouseX, int mouseY) {
            this.field_146123_n = mouseX >= this.xPosition && mouseX < this.xPosition + this.width
                && mouseY >= this.yPosition
                && mouseY < this.yPosition + this.height;
            ItemIcon.draw(this.icon, this.xPosition + 5, this.yPosition + 5);
            GL11.glDisable(GL11.GL_LIGHTING);
        }
    }
}
