package com.marrybye.retromcrenewed.modules.emi.client.screen;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;

import com.google.common.collect.Lists;
import com.marrybye.retromcrenewed.api.emi.EmiScreenBoundsProvider;
import com.marrybye.retromcrenewed.api.emi.widget.Bounds;
import com.marrybye.retromcrenewed.mixins.early.emi.client.GuiContainerAccessor;

public class EmiScreenBase {

    private static final Map<Class<?>, List<EmiScreenBoundsProvider<?>>> PROVIDERS_BY_CLASS = new HashMap<>();
    private static final List<EmiScreenBoundsProvider<GuiScreen>> GENERIC_PROVIDERS = new ArrayList<>();

    private final GuiScreen screen;
    private final Bounds bounds;

    private static final EmiScreenBase EMPTY = new EmiScreenBase(null, Bounds.EMPTY);

    private EmiScreenBase(GuiScreen screen, Bounds bounds) {
        this.screen = screen;
        this.bounds = bounds;
    }

    public GuiScreen screen() {
        return screen;
    }

    public Bounds bounds() {
        return bounds;
    }

    public boolean isEmpty() {
        return screen == null;
    }

    public static EmiScreenBase getCurrent() {
        Minecraft client = Minecraft.getMinecraft();
        return of(client.currentScreen);
    }

    public static <T extends GuiScreen> void addScreenBoundsProvider(Class<T> clazz,
        EmiScreenBoundsProvider<T> provider) {
        PROVIDERS_BY_CLASS.computeIfAbsent(clazz, k -> Lists.newArrayList())
            .add(provider);
    }

    public static void addGenericScreenBoundsProvider(EmiScreenBoundsProvider<GuiScreen> provider) {
        GENERIC_PROVIDERS.add(provider);
    }

    public static void clearScreenBoundsProviders() {
        PROVIDERS_BY_CLASS.clear();
        GENERIC_PROVIDERS.clear();
    }

    public static EmiScreenBase of(GuiScreen screen) {
        if (screen == null) {
            return EMPTY;
        }

        Class<?> screenClass = screen.getClass();
        List<EmiScreenBoundsProvider<?>> classProviders = PROVIDERS_BY_CLASS.get(screenClass);
        if (classProviders != null) {
            for (EmiScreenBoundsProvider<?> provider : classProviders) {
                @SuppressWarnings("unchecked")
                Bounds bounds = ((EmiScreenBoundsProvider<GuiScreen>) provider).getBounds(screen);
                if (bounds != null && !bounds.empty()) {
                    return new EmiScreenBase(screen, bounds);
                }
            }
        }
        for (EmiScreenBoundsProvider<GuiScreen> provider : GENERIC_PROVIDERS) {
            Bounds bounds = provider.getBounds(screen);
            if (bounds != null && !bounds.empty()) {
                return new EmiScreenBase(screen, bounds);
            }
        }
        if (screen instanceof GuiContainer hs) {
            if (hs.inventorySlots.inventorySlots != null && !hs.inventorySlots.inventorySlots.isEmpty()) {
                int extra = 0;
                Bounds bounds = new Bounds(
                    ((GuiContainerAccessor) hs).getGuiLeft() - extra,
                    ((GuiContainerAccessor) hs).getGuiTop(),
                    ((GuiContainerAccessor) hs).getXSize() + extra,
                    ((GuiContainerAccessor) hs).getYSize());
                return new EmiScreenBase(screen, bounds);
            }
        } else if (screen instanceof RecipeScreen rs) {
            return new EmiScreenBase(rs, rs.getBounds());
        }
        return EMPTY;
    }
}
