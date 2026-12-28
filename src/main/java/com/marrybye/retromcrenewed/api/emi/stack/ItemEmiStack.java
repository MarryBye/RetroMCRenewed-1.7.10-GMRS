package com.marrybye.retromcrenewed.api.emi.stack;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;

import com.google.common.collect.Lists;
import com.marrybye.retromcrenewed.api.emi.render.EmiRender;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.DrawContext;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.tooltip.OrderedTextTooltipComponent;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.tooltip.TooltipComponent;
import com.marrybye.retromcrenewed.api.emi.shim.client.item.TooltipType;
import com.marrybye.retromcrenewed.api.emi.shim.client.render.VertexConsumerProvider;
import com.marrybye.retromcrenewed.api.emi.shim.client.renderer.GlStateManager;
import com.marrybye.retromcrenewed.api.emi.shim.item.ItemStacks;
import com.marrybye.retromcrenewed.api.emi.shim.registry.tag.ItemKey;
import com.marrybye.retromcrenewed.api.emi.shim.text.Text;
import com.marrybye.retromcrenewed.api.emi.shim.util.Formatting;
import com.marrybye.retromcrenewed.modules.emi.client.EmiPort;
import com.marrybye.retromcrenewed.modules.emi.client.EmiRenderHelper;
import com.marrybye.retromcrenewed.modules.emi.client.EmiUtil;
import com.marrybye.retromcrenewed.modules.emi.client.RetroEMI;
import com.marrybye.retromcrenewed.modules.emi.client.config.EmiConfig;
import com.marrybye.retromcrenewed.modules.emi.client.platform.EmiAgnos;
import com.marrybye.retromcrenewed.modules.emi.client.registry.EmiStackTooltips;
import com.marrybye.retromcrenewed.modules.emi.client.runtime.EmiDrawContext;
import com.marrybye.retromcrenewed.modules.emi.client.screen.StackBatcher.Batchable;
import com.marrybye.retromcrenewed.modules.emi.client.screen.tooltip.EmiTextTooltipWrapper;
import com.marrybye.retromcrenewed.modules.emi.client.search.EmiSearch;

public class ItemEmiStack extends EmiStack implements Batchable {

    private final Item item;
    private final int subtype;
    private final NBTTagCompound nbt;

    private boolean unbatchable;

    public ItemEmiStack(ItemStack stack) {
        this(stack, stack.stackSize);
    }

    public ItemEmiStack(ItemStack stack, long amount) {
        this(stack.getItem(), stack.getTagCompound(), amount, stack.getItemDamage());
    }

    public ItemEmiStack(Item item, NBTTagCompound components, long amount, int subtype) {
        this.item = item;
        this.nbt = components;
        this.subtype = subtype;
        this.amount = amount;
    }

    @Override
    public ItemStack getItemStack() {
        ItemStack stack = new ItemStack(this.item, (int) this.amount, this.subtype);
        if (this.nbt != null) {
            stack.setTagCompound(this.nbt);
        }
        return stack;
    }

    @Override
    public EmiStack copy() {
        EmiStack e = new ItemEmiStack(item, nbt, amount, subtype);
        e.setChance(chance);
        e.setRemainder(getRemainder().copy());
        e.comparison = comparison;
        return e;
    }

    @Override
    public boolean isEmpty() {
        return amount == 0 || ItemStacks.isEmpty(getItemStack());
    }

    @Override
    public NBTTagCompound getNbt() {
        return nbt;
    }

    @Override
    public Object getKey() {
        return new ItemKey(item, subtype);
    }

    @Override
    public ResourceLocation getId() {
        return EmiPort.id(
            EmiPort.getItemRegistry()
                .getNameForObject(item));
    }

    @Override
    public int hashCode() {
        if (item == null) {
            return 0;
        }
        final int prime = 31;
        int result = 1;
        result = prime * result + Item.getIdFromItem(item);
        result = prime * result + getSubtype();
        return result;
    }

    @Override
    public void render(DrawContext draw, int x, int y, float delta, int flags) {
        EmiDrawContext context = EmiDrawContext.wrap(draw);
        ItemStack stack = getItemStack();
        if ((flags & RENDER_ICON) != 0) {
            GlStateManager.enableRescaleNormal();
            context.enableDepthTest();
            RenderHelper.enableGUIStandardItemLighting();
            if (stack.getItemDamage() == 32767) stack.setItemDamage(0);
            draw.drawItem(stack, x, y);
            draw.drawItemInSlot(Minecraft.getMinecraft().fontRenderer, stack, x, y);
            RenderHelper.disableStandardItemLighting();
        }
        if ((flags & RENDER_AMOUNT) != 0) {
            String count = "";
            if (amount != 1) {
                count += amount;
            }
            EmiRenderHelper.renderAmount(context, x, y, EmiPort.literal(count));
        }
        if ((flags & RENDER_REMAINDER) != 0) {
            EmiRender.renderRemainderIcon(this, context.raw(), x, y);
        }
    }

    @Override
    public boolean isSideLit() {
        return RetroEMI.isSideLit(getItemStack());
    }

    @Override
    public boolean isUnbatchable() {
        ItemStack stack = getItemStack();
        return unbatchable || stack.hasEffect() || stack.isItemDamaged();
    }

    @Override
    public void setUnbatchable() {
        this.unbatchable = true;
    }

    @Override
    public void renderForBatch(VertexConsumerProvider vcp, DrawContext draw, int x, int y, int z, float delta) {}

    @Override
    public List<Text> getTooltipText() {
        return RetroEMI.getItemToolTip(getItemStack(), TooltipType.BASIC);
    }

    @Override
    public List<TooltipComponent> getTooltip() {
        ItemStack stack = getItemStack();
        List<TooltipComponent> list = Lists.newArrayList();
        if (!isEmpty()) {
            list.addAll(EmiAgnos.getItemTooltip(stack));
            if (!list.isEmpty() && list.get(0) instanceof OrderedTextTooltipComponent ottc) {
                list.set(0, new EmiTextTooltipWrapper(this, ottc));
            }
            if (EmiConfig.appendItemModId && EmiConfig.appendModId
                && Thread.currentThread() != EmiSearch.searchThread) {
                String namespace = EmiPort.id(
                    EmiPort.getItemRegistry()
                        .getNameForObject(stack.getItem()))
                    .getResourceDomain();
                String mod = EmiUtil.getModName(namespace);
                list.add(TooltipComponent.of(EmiPort.literal(mod, Formatting.BLUE, Formatting.ITALIC)));
            }
            if (Thread.currentThread() != EmiSearch.searchThread) list.addAll(EmiStackTooltips.get(this));
            list.addAll(super.getTooltip());
        }
        return list;
    }

    @Override
    public Text getName() {
        if (isEmpty()) {
            return EmiPort.literal("");
        }
        return Text.literal(getItemStack().getDisplayName());
    }

    @Override
    public int getSubtype() {
        return this.subtype;
    }

    static class ItemEntry {
    }
}
