package com.marrybye.retromcrenewed.modules.workstations.client.gui;

import java.util.Arrays;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.client.gui.GuiSprite;
import com.marrybye.retromcrenewed.modules.armorstand.client.StandPreview;
import com.marrybye.retromcrenewed.modules.workstations.container.ContainerSmithingTable;
import com.marrybye.retromcrenewed.modules.workstations.item.ItemSmithingTemplate;

/** SmithingScreen of 26.4: pictures and hints in the empty slots, a cross if nothing comes of the three items. */
public class GuiSmithingTable extends GuiStationContainer {

    private static final String[] NO_ICONS = {};
    private static final String[] TEMPLATES = { "smithing_template_armor_trim", "smithing_template_netherite_upgrade" };
    private static final int ICON_TICKS = 30;
    private static final float TRANSITION_TICKS = 4;
    private static final GuiSprite ERROR = GuiSprite.own("container/smithing/error", 28, 21, 0);
    private static final int ERROR_X = 65;
    private static final int ERROR_Y = 46;
    private static final int RESULT = 3;
    private static final int TOOLTIP_WIDTH = 115;

    private final ContainerSmithingTable table;
    private final StandPreview preview = new StandPreview(Minecraft.getMinecraft().theWorld);
    private int ticks;

    public GuiSmithingTable(ContainerSmithingTable table) {
        super(
            table,
            new ResourceLocation(RetroMCRenewed.MODID, "textures/gui/container/smithing.png"),
            "container.retromcrenewed.upgrade");
        this.table = table;
        this.titleX = 44;
        this.titleY = 15;
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
        ++this.ticks;
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        super.drawGuiContainerBackgroundLayer(partialTicks, mouseX, mouseY);
        ItemSmithingTemplate template = this.getTemplate();
        this.drawEmptySlot(0, TEMPLATES, partialTicks);
        this.drawEmptySlot(1, template != null ? template.baseIcons : NO_ICONS, partialTicks);
        this.drawEmptySlot(2, template != null ? template.additionIcons : NO_ICONS, partialTicks);
        if (this.table.hasRecipeError()) ERROR.draw(this.guiLeft + ERROR_X, this.guiTop + ERROR_Y, 28, 21);
        this.preview.setItem(
            this.table.getSlot(RESULT)
                .getStack());
        this.preview.draw(this.guiLeft + 141, this.guiTop + 75);
    }

    private ItemSmithingTemplate getTemplate() {
        ItemStack stack = this.table.getInput(0);
        return stack != null && stack.getItem() instanceof ItemSmithingTemplate template ? template : null;
    }

    private void drawEmptySlot(int index, String[] icons, float partialTicks) {
        Slot slot = this.table.getSlot(index);
        if (icons.length == 0 || slot.getHasStack()) return;
        int icon = this.ticks / ICON_TICKS;
        float alpha = icons.length == 1 || icon == 0 ? 1
            : Math.min(this.ticks % ICON_TICKS + partialTicks, TRANSITION_TICKS) / TRANSITION_TICKS;
        if (alpha < 1) this.drawIcon(slot, icons[(icon - 1) % icons.length], 1 - alpha);
        this.drawIcon(slot, icons[icon % icons.length], alpha);
    }

    private void drawIcon(Slot slot, String icon, float alpha) {
        this.mc.getTextureManager()
            .bindTexture(
                new ResourceLocation(RetroMCRenewed.MODID, "textures/gui/sprites/container/slot/" + icon + ".png"));
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glColor4f(1, 1, 1, alpha);
        func_146110_a(this.guiLeft + slot.xDisplayPosition, this.guiTop + slot.yDisplayPosition, 0, 0, 16, 16, 16, 16);
        GL11.glColor4f(1, 1, 1, 1);
        GL11.glDisable(GL11.GL_BLEND);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        super.drawScreen(mouseX, mouseY, partialTicks);
        String hint = this.getHint(mouseX - this.guiLeft, mouseY - this.guiTop);
        if (hint == null || this.mc.thePlayer.inventory.getItemStack() != null) return;
        List<String> lines = this.fontRendererObj.listFormattedStringToWidth(I18n.format(hint), TOOLTIP_WIDTH);
        this.func_146283_a(lines, mouseX, mouseY);
    }

    private String getHint(int x, int y) {
        if (this.table.hasRecipeError()) {
            return x >= ERROR_X && x < ERROR_X + 28 && y >= ERROR_Y && y < ERROR_Y + 21
                ? "container.retromcrenewed.upgrade.error_tooltip"
                : null;
        }
        ItemSmithingTemplate template = this.getTemplate();
        List<String> hints = Arrays.asList(
            "container.retromcrenewed.upgrade.missing_template_tooltip",
            template != null ? template.getBaseHint() : null,
            template != null ? template.getAdditionHint() : null);
        for (int i = 0; i < hints.size(); ++i) {
            Slot slot = this.table.getSlot(i);
            if (!slot.getHasStack() && x >= slot.xDisplayPosition - 1
                && x <= slot.xDisplayPosition + 16
                && y >= slot.yDisplayPosition - 1
                && y <= slot.yDisplayPosition + 16) return hints.get(i);
        }
        return null;
    }
}
