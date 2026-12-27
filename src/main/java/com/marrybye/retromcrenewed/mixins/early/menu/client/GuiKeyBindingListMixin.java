package com.marrybye.retromcrenewed.mixins.early.menu.client;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiKeyBindingList;
import net.minecraft.client.gui.GuiListExtended;
import net.minecraft.client.gui.GuiSlot;
import net.minecraft.client.settings.KeyBinding;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.marrybye.retromcrenewed.modules.menu.client.MenuConfig;
import com.marrybye.retromcrenewed.modules.menu.client.screen.IFilterableKeyList;
import com.marrybye.retromcrenewed.modules.menu.client.screen.KeyBindFilter;
import com.marrybye.retromcrenewed.modules.menu.client.screen.KeyRows;

@Mixin(GuiKeyBindingList.class)
public abstract class GuiKeyBindingListMixin implements IFilterableKeyList {

    @Shadow
    @Final
    @Mutable
    private GuiListExtended.IGuiListEntry[] field_148190_m;

    @Unique
    private GuiListExtended.IGuiListEntry[] menu$allEntries;

    @Override
    public void menu$applyFilter(String query, KeyBindFilter.Mode mode) {
        if (this.menu$allEntries == null) {
            this.menu$allEntries = this.field_148190_m;
        }
        if (this.menu$allEntries == null) return;
        KeyBinding[] all = Minecraft.getMinecraft().gameSettings.keyBindings;
        List<GuiListExtended.IGuiListEntry> filtered = new ArrayList<>();
        GuiListExtended.IGuiListEntry pendingCategory = null;
        for (GuiListExtended.IGuiListEntry entry : this.menu$allEntries) {
            if (entry instanceof KeyEntryAccessor keyEntry) {
                if (KeyBindFilter.matches(query, mode, keyEntry.menu$getKey(), all)) {
                    if (pendingCategory != null) {
                        filtered.add(pendingCategory);
                        pendingCategory = null;
                    }
                    filtered.add(entry);
                }
            } else {
                pendingCategory = entry;
            }
        }
        this.field_148190_m = filtered.toArray(new GuiListExtended.IGuiListEntry[0]);
        GuiSlot slot = (GuiSlot) (Object) this;
        slot.scrollBy(-slot.getAmountScrolled());
    }

    @ModifyReturnValue(method = "getListWidth", at = @At("RETURN"))
    private int menu$widen(int width) {
        return MenuConfig.modernScreens ? KeyRows.WIDTH : width;
    }

    @ModifyReturnValue(method = "getScrollBarX", at = @At("RETURN"))
    private int menu$moveScrollbar(int x) {
        return MenuConfig.modernScreens ? ((GuiSlot) (Object) this).width / 2 + KeyRows.WIDTH / 2 + 8 : x;
    }
}
