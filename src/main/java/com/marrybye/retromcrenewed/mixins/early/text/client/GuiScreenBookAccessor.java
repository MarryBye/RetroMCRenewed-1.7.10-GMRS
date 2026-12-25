package com.marrybye.retromcrenewed.mixins.early.text.client;

import net.minecraft.client.gui.GuiScreenBook;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagList;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(GuiScreenBook.class)
public interface GuiScreenBookAccessor {

    @Accessor("editingPlayer")
    EntityPlayer text$getOwner();

    @Accessor("bookObj")
    ItemStack text$getStack();

    @Accessor("bookIsUnsigned")
    boolean text$isEditable();

    @Accessor("bookPages")
    NBTTagList text$getPages();

    @Accessor("currPage")
    int text$getPage();

    @Accessor("bookTotalPages")
    int text$getPageCount();

    @Accessor("bookTotalPages")
    void text$setPageCount(int count);

    @Accessor("bookTitle")
    String text$getTitle();

    @Accessor("bookTitle")
    void text$setTitle(String title);

    @Accessor("field_146480_s")
    boolean text$isSigning();

    @Accessor("field_146481_r")
    void text$setChanged(boolean changed);

    @Invoker("updateButtons")
    void text$updateButtons();
}
