package com.marrybye.retromcrenewed.api.emi;

import java.util.function.Consumer;

import net.minecraft.client.gui.GuiScreen;

import com.marrybye.retromcrenewed.api.emi.widget.Bounds;

public interface EmiExclusionArea<T extends GuiScreen> {

    void addExclusionArea(T screen, Consumer<Bounds> consumer);
}
