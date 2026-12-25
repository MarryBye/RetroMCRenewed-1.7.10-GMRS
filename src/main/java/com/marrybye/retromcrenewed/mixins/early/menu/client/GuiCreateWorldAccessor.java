package com.marrybye.retromcrenewed.mixins.early.menu.client;

import net.minecraft.client.gui.GuiCreateWorld;
import net.minecraft.client.gui.GuiTextField;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(GuiCreateWorld.class)
public interface GuiCreateWorldAccessor {

    @Accessor("field_146333_g")
    GuiTextField menu$getName();

    @Accessor("field_146335_h")
    GuiTextField menu$getSeed();

    @Accessor("field_146336_i")
    String menu$getFolder();

    @Accessor("field_146342_r")
    String menu$getGameMode();

    @Accessor("field_146341_s")
    boolean menu$hasStructures();

    @Accessor("field_146340_t")
    boolean menu$areCommandsAllowed();

    @Accessor("field_146338_v")
    boolean menu$hasBonusChest();

    @Accessor("field_146337_w")
    boolean menu$isHardcore();

    @Accessor("field_146331_K")
    int menu$getWorldType();

    @Accessor("field_146344_y")
    void menu$setMoreOptions(boolean shown);
}
