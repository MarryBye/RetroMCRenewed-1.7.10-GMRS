package com.marrybye.retromcrenewed.common.compat;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.common.util.ModuleLogger;

import cpw.mods.fml.common.Loader;

/** The off hand of the Backhand mod. Without that mod there is no off hand and every method does nothing. */
public final class BackhandCompat {

    /** The members of Backhand that are used. They are looked up once, when the mod is there. */
    private static final class Api {

        private final Class<?> player = Class.forName("xonin.backhand.api.core.IBackhandPlayer");
        private final Class<?> utils = Class.forName("xonin.backhand.api.core.BackhandUtils");
        private final Method getItem = this.utils.getMethod("getOffhandItem", EntityPlayer.class);
        private final Method setItem = this.utils
            .getMethod("setPlayerOffhandItem", EntityPlayer.class, ItemStack.class);
        private final Method isUsing = this.utils.getMethod("isUsingOffhand", EntityPlayer.class);
        private final Method getMainItem = this.player.getMethod("getMainhandItem");
        private final Method getSlot = this.utils.getMethod("getOffhandSlot", EntityPlayer.class);

        private Api() throws ReflectiveOperationException {}
    }

    /** Options of the slot in the HUD, which only exist on a client. */
    private static final class Hud {

        private final Class<?> config = Class.forName("xonin.backhand.utils.BackhandConfigClient");
        private final Field xOffset = this.config.getField("offhandHotbarSlotXOffset");
        private final Field yOffset = this.config.getField("offhandHotbarSlotYOffset");
        private final Field shownWhenEmpty = this.config.getField("RenderOffhandHotbarSlotWhenEmpty");

        private Hud() throws ReflectiveOperationException {}
    }

    private static final class ApiHolder {

        private static final Api API = load(Api::new);
    }

    private static final class HudHolder {

        private static final Hud HUD = load(Hud::new);
    }

    private interface Factory<T> {

        T create() throws ReflectiveOperationException;
    }

    private static final ModuleLogger LOG = new ModuleLogger("backhand", () -> false);
    private static final boolean LOADED = Loader.isModLoaded("backhand");

    private BackhandCompat() {}

    private static <T> T load(Factory<T> factory) {
        if (!LOADED) return null;
        try {
            return factory.create();
        } catch (ReflectiveOperationException | LinkageError e) {
            LOG.warn("Backhand has changed, its off hand is not supported", e);
            return null;
        }
    }

    public static boolean isLoaded() {
        return ApiHolder.API != null;
    }

    @SuppressWarnings("unchecked")
    private static <T> T call(Method method, T fallback, Object... args) {
        try {
            return (T) method.invoke(null, args);
        } catch (ReflectiveOperationException e) {
            return fallback;
        }
    }

    public static ItemStack getOffhandItem(EntityPlayer player) {
        return player == null || !isLoaded() ? null : call(ApiHolder.API.getItem, null, player);
    }

    public static void setOffhandItem(EntityPlayer player, ItemStack stack) {
        if (player != null && isLoaded()) call(ApiHolder.API.setItem, null, player, stack);
    }

    /** The item of the main hand, also while the off hand is used in its place. */
    public static ItemStack getMainhandItem(EntityPlayer player) {
        if (!isLoaded() || !ApiHolder.API.player.isInstance(player)) return null;
        try {
            return (ItemStack) ApiHolder.API.getMainItem.invoke(player);
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }

    /** Whether the action that runs right now uses the off hand. */
    public static boolean isUsingOffhand(EntityPlayer player) {
        return player != null && isLoaded() && call(ApiHolder.API.isUsing, false, player);
    }

    /** Index of the off hand in the inventory, or -1. */
    public static int getOffhandSlot(EntityPlayer player) {
        return player == null || !isLoaded() ? -1 : call(ApiHolder.API.getSlot, -1, player);
    }

    /** Whether the HUD draws the slot of the off hand for this player. */
    public static boolean isHotbarSlotShown(EntityPlayer player) {
        return HudHolder.HUD != null && (getOffhandItem(player) != null || read(HudHolder.HUD.shownWhenEmpty, false));
    }

    public static int getOffhandHotbarXOffset() {
        return HudHolder.HUD == null ? 0 : read(HudHolder.HUD.xOffset, 0);
    }

    public static int getOffhandHotbarYOffset() {
        return HudHolder.HUD == null ? 0 : read(HudHolder.HUD.yOffset, 0);
    }

    @SuppressWarnings("unchecked")
    private static <T> T read(Field field, T fallback) {
        try {
            return (T) field.get(null);
        } catch (IllegalAccessException e) {
            return fallback;
        }
    }
}
