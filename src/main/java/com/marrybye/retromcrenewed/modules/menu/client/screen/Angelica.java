package com.marrybye.retromcrenewed.modules.menu.client.screen;

import java.lang.reflect.AccessibleObject;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import net.minecraft.client.gui.GuiScreen;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.marrybye.retromcrenewed.modules.menu.client.MenuConfig;

/** The classes of Angelica behind its settings. Its options keep doing their work, only the screens are others. */
final class Angelica {

    private static final Logger LOG = LogManager.getLogger("Angelica settings");
    private static final String VIDEO = "me.flashyreese.mods.reeses_sodium_options.client.gui.ReeseSodiumVideoOptionsScreen";
    private static final String SHADERS = "net.coderbot.iris.gui.screen.ShaderPackScreen";
    private static final String FONTS = "com.gtnewhorizons.angelica.client.gui.FontConfigScreen";
    private static final String OPTIONS = "me.jellysquid.mods.sodium.client.gui.options.";

    private static Angelica instance;
    private static boolean failed;

    final Field pages = field(VIDEO, "pages");
    final Field videoParent = field(VIDEO, "prevScreen");
    final Method applyChanges = method(VIDEO, "applyChanges");
    final Field fontRenderer = field("com.gtnewhorizons.angelica.config.AngelicaConfig", "enableFontRenderer");

    final Method pageName = method(OPTIONS + "OptionPage", "getName");
    final Method pageOptions = method(OPTIONS + "OptionPage", "getOptions");
    final Method name = method(OPTIONS + "Option", "getName");
    final Method tooltip = method(OPTIONS + "Option", "getTooltip");
    final Method impact = method(OPTIONS + "Option", "getImpact");
    final Method impactText = method(OPTIONS + "OptionImpact", "toDisplayString");
    final Method control = method(OPTIONS + "Option", "getControl");
    final Method getValue = method(OPTIONS + "Option", "getValue");
    final Method setValue = method(OPTIONS + "Option", "setValue", Object.class);
    final Method isAvailable = method(OPTIONS + "Option", "isAvailable");
    final Method flags = method(OPTIONS + "Option", "getFlags");

    final Class<?> tickBox = Class.forName(OPTIONS + "control.TickBoxControl");
    final Class<?> cycling = Class.forName(OPTIONS + "control.CyclingControl");
    final Field cyclingValues = field(OPTIONS + "control.CyclingControl", "allowedValues");
    final Field cyclingNames = field(OPTIONS + "control.CyclingControl", "names");
    final Class<?> slider = Class.forName(OPTIONS + "control.SliderControl");
    final Field sliderMin = field(OPTIONS + "control.SliderControl", "min");
    final Field sliderMax = field(OPTIONS + "control.SliderControl", "max");
    final Field sliderStep = field(OPTIONS + "control.SliderControl", "interval");
    final Field sliderFormat = field(OPTIONS + "control.SliderControl", "mode");
    final Method format = method(OPTIONS + "control.ControlValueFormatter", "format", int.class);
    final Class<?> link = Class.forName(OPTIONS + "ButtonOption");
    final Method linkLabel = method(OPTIONS + "ButtonOption", "label");
    final Method linkClickable = method(OPTIONS + "ButtonOption", "clickable");
    final Method linkOpen = method(OPTIONS + "ButtonOption", "invoke");

    final Field shadersParent = field(SHADERS, "parent");
    final Field shaderSettingsOpen = field(SHADERS, "optionMenuOpen");
    final Field shadersPossible = field("net.coderbot.iris.Iris", "enabled");
    final Method shaderConfig = method("net.coderbot.iris.Iris", "getIrisConfig");
    final Method shaderFolder = method("net.coderbot.iris.Iris", "getShaderpacksDirectory");
    final Method shaderFolders = method("net.coderbot.iris.Iris", "getShaderpacksDirectoryManager");
    final Method shaderPacks = method("net.coderbot.iris.shaderpack.discovery.ShaderpackDirectoryManager", "enumerate");
    final Method reloadShaders = method("net.coderbot.iris.Iris", "reload");
    final Method setSaveCompiled = method("net.coderbot.iris.Iris", "setSaveCompiledShaders", boolean.class);
    final Method packName = method("net.coderbot.iris.config.IrisConfig", "getShaderPackName");
    final Method setPackName = method("net.coderbot.iris.config.IrisConfig", "setShaderPackName", String.class);
    final Method areEnabled = method("net.coderbot.iris.config.IrisConfig", "areShadersEnabled");
    final Method setEnabled = method("net.coderbot.iris.config.IrisConfig", "setShadersEnabled", boolean.class);
    final Method saveConfig = method("net.coderbot.iris.config.IrisConfig", "save");
    final Method savesCompiled = method("net.coderbot.iris.config.IrisConfig", "shouldSaveCompiledShaders");
    final Method inScreenshots = method(
        "net.coderbot.iris.config.IrisConfig",
        "shouldEmbedShaderSettingsInScreenshots");
    final Method setInScreenshots = method(
        "net.coderbot.iris.config.IrisConfig",
        "setShaderSettingsInScreenshots",
        boolean.class);

    private Angelica() throws ReflectiveOperationException {}

    private static Field field(String type, String name) throws ReflectiveOperationException {
        return open(
            Class.forName(type)
                .getDeclaredField(name));
    }

    private static Method method(String type, String name, Class<?>... parameters) throws ReflectiveOperationException {
        return open(
            Class.forName(type)
                .getDeclaredMethod(name, parameters));
    }

    private static <T extends AccessibleObject> T open(T member) {
        member.setAccessible(true);
        return member;
    }

    /** Returns the screen that is shown instead of one of Angelica. */
    static GuiScreen replace(GuiScreen screen) {
        if (screen == null || failed || !MenuConfig.modernScreens || MenuConfig.angelicaScreens) return screen;
        String type = screen.getClass()
            .getName();
        if (!type.equals(VIDEO) && !type.equals(SHADERS)) return screen;
        try {
            if (instance == null) instance = new Angelica();
            if (type.equals(VIDEO)) return new AngelicaVideoScreen(instance, screen);
            return instance.shaderSettingsOpen.getBoolean(screen) ? screen
                : new ShaderPacksScreen(instance, (GuiScreen) instance.shadersParent.get(screen));
        } catch (ReflectiveOperationException | LinkageError e) {
            fail(e);
            return screen;
        }
    }

    static void fail(Throwable e) {
        failed = true;
        LOG.warn("This version of Angelica has other settings, its own screens are used", e);
    }

    /** For methods of which it is known that they exist. What goes wrong inside of them is Angelica's own error. */
    static Object call(Method method, Object target, Object... arguments) {
        try {
            return method.invoke(target, arguments);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    static Object get(Field field, Object target) {
        try {
            return field.get(target);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    private static GuiScreen create(String type, GuiScreen parent) throws ReflectiveOperationException {
        return (GuiScreen) Class.forName(type)
            .getConstructor(GuiScreen.class)
            .newInstance(parent);
    }

    static GuiScreen fontScreen(GuiScreen parent) {
        try {
            return create(FONTS, parent);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /** The settings of one pack are a menu that the pack itself describes, so that stays the one of Angelica. */
    GuiScreen shaderSettings(GuiScreen parent) {
        try {
            GuiScreen screen = create(SHADERS, parent);
            this.shaderSettingsOpen.setBoolean(screen, true);
            return screen;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
