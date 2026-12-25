package com.marrybye.retromcrenewed.mixins.early.menu.client;

import java.util.List;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiSelectWorld;
import net.minecraft.world.storage.SaveFormatComparator;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(GuiSelectWorld.class)
public interface GuiSelectWorldAccessor {

    @Accessor("field_146632_a")
    GuiScreen menu$getParent();

    @Accessor("field_146639_s")
    List<SaveFormatComparator> menu$getWorlds();

    @Accessor("field_146639_s")
    void menu$setWorlds(List<SaveFormatComparator> worlds);

    @Accessor("field_146640_r")
    int menu$getSelected();

    @Accessor("field_146640_r")
    void menu$setSelected(int index);
}
