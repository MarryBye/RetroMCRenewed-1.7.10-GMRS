package com.marrybye.retromcrenewed.modules.emi.client.input;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;
import net.minecraft.util.StatCollector;

import com.marrybye.retromcrenewed.api.emi.EmiApi;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipe;
import com.marrybye.retromcrenewed.api.emi.shim.client.util.InputUtil;
import com.marrybye.retromcrenewed.api.emi.stack.EmiIngredient;
import com.marrybye.retromcrenewed.common.client.gui.tooltip.ControlHints;
import com.marrybye.retromcrenewed.common.client.gui.tooltip.ControlIcon;
import com.marrybye.retromcrenewed.common.client.input.gamepad.GamepadAction;
import com.marrybye.retromcrenewed.common.client.input.gamepad.GamepadButton;
import com.marrybye.retromcrenewed.common.client.input.gamepad.InputModeManager;
import com.marrybye.retromcrenewed.modules.emi.client.config.EmiConfig;
import com.marrybye.retromcrenewed.modules.emi.client.config.SidebarType;
import com.marrybye.retromcrenewed.modules.emi.client.runtime.EmiFavorites;

/** What the keys do with a stack in the lists and recipes of EMI. The first action that takes a key has it. */
public final class EmiHints {

    private final ControlHints hints = new ControlHints();
    private final Set<EmiBind.ModifiedKey> taken = new HashSet<>();

    private EmiHints() {}

    /** Beside the window. */
    public static ControlHints ofSidebar(EmiIngredient stack, SidebarType list, EmiRecipe recipe) {
        EmiHints of = new EmiHints();
        if (stack.isEmpty()) return of.hints;
        if (EmiConfig.editMode && list == SidebarType.INDEX) {
            of.add(EmiConfig.hideStack, "hide");
            of.add(EmiConfig.hideStackById, "hide_all");
        }
        if (recipe != null) {
            of.add(EmiConfig.craftOne, "craft_one");
            of.add(EmiConfig.craftAll, "craft_all");
        }
        if (EmiApi.isCheatMode() && stack.getEmiStacks()
            .size() == 1) {
            of.add(EmiConfig.cheatStackToInventory, "take_stack");
            of.add(EmiConfig.cheatOneToInventory, "take_one");
        }
        of.addPages();
        of.add(EmiConfig.favorite, list == SidebarType.FAVORITES ? "unfavorite" : "favorite");
        return of.hints;
    }

    /** @param recipe that gives the stack, or null */
    public static ControlHints ofRecipe(EmiIngredient stack, EmiRecipe recipe, boolean isChoosing) {
        EmiHints of = new EmiHints();
        if (stack.isEmpty()) return of.hints;
        if (recipe != null && recipe.supportsRecipeTree()) {
            if (isChoosing) of.add(EmiConfig.viewRecipes, "resolve");
            of.add(EmiConfig.defaultStack, "default");
        }
        of.addPages();
        if (EmiFavorites.canFavorite(stack, recipe)) of.add(EmiConfig.favorite, "favorite");
        return of.hints;
    }

    /** In the slots of a window the mouse moves items. */
    public static void describeSlot(GuiContainer gui, Slot slot, ControlHints hints) {
        hints.gamepad(GamepadAction.RECIPES, translate("recipes"));
        hints.gamepad(GamepadAction.USES, translate("uses"));
        if (InputModeManager.isGamepadMode()) return;
        addKey(hints, EmiConfig.viewRecipes, "recipes");
        addKey(hints, EmiConfig.viewUses, "uses");
    }

    private static void addKey(ControlHints hints, EmiBind bind, String action) {
        for (EmiBind.ModifiedKey key : bind.boundKeys) {
            if (key.isUnbound() || isMouse(key)) continue;
            hints.add(translate(action), getIcons(key));
            return;
        }
    }

    private void addPages() {
        add(EmiConfig.viewRecipes, "recipes");
        add(EmiConfig.viewUses, "uses");
    }

    private void add(EmiBind bind, String action) {
        EmiBind.ModifiedKey chosen = null;
        for (EmiBind.ModifiedKey key : bind.boundKeys) {
            if (key.isUnbound() || this.taken.contains(key)) continue;
            if (chosen == null || isMouse(key) && !isMouse(chosen)) chosen = key;
        }
        if (chosen == null) return;
        this.taken.addAll(bind.boundKeys);
        if (!InputModeManager.isGamepadMode()) this.hints.add(translate(action), getIcons(chosen));
        else if (isMouse(chosen) && chosen.modifiers() == 0) {
            // The gamepad has these two buttons of the mouse in every window.
            if (chosen.key()
                .getCode() == 0) this.hints.add(translate(action), ControlIcon.gamepad(GamepadButton.SOUTH));
            else if (chosen.key()
                .getCode() == 1) this.hints.add(translate(action), ControlIcon.gamepad(GamepadButton.NORTH));
        }
    }

    private static boolean isMouse(EmiBind.ModifiedKey key) {
        return key.key()
            .getCategory() == InputUtil.Type.MOUSE;
    }

    private static ControlIcon[] getIcons(EmiBind.ModifiedKey key) {
        List<ControlIcon> icons = new ArrayList<>();
        addModifier(icons, key, EmiInput.CONTROL_MASK, "control");
        addModifier(icons, key, EmiInput.ALT_MASK, "alt");
        addModifier(icons, key, EmiInput.SHIFT_MASK, "shift");
        icons.add(
            isMouse(key) ? ControlIcon.mouse(
                key.key()
                    .getCode())
                : ControlIcon.key(
                    key.key()
                        .getLocalizedText()
                        .asString()));
        return icons.toArray(new ControlIcon[0]);
    }

    private static void addModifier(List<ControlIcon> icons, EmiBind.ModifiedKey key, int mask, String name) {
        if ((key.modifiers() & mask) != 0)
            icons.add(ControlIcon.key(StatCollector.translateToLocal("key.keyboard." + name)));
    }

    private static String translate(String action) {
        return StatCollector.translateToLocal("retromcrenewed.emi.hint." + action);
    }
}
