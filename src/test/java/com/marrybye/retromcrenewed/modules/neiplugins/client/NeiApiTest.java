package com.marrybye.retromcrenewed.modules.neiplugins.client;

import static org.junit.Assert.assertEquals;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashSet;
import java.util.Set;

import org.junit.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.FieldVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

/**
 * Mods call these parts of Not Enough Items from their own screens, not only from plugins. A missing one crashes the
 * game, but only once such a screen is open. The names are read from the files, the classes need a running game.
 */
public class NeiApiTest {

    private static final String OURS = "com/marrybye/retromcrenewed/modules/neiplugins/client/original/";

    @Test
    public void screensOfModularUiFindWhatTheyCall() throws IOException {
        assertHas(
            "nei/guihook/GuiContainerManager",
            "renderToolTips(II)V",
            "drawHandlers",
            "inputHandlers",
            "instanceTooltipHandlers",
            "shouldShowTooltip(Lnet/minecraft/client/gui/inventory/GuiContainer;)Z",
            "applyItemCountDetails(Ljava/util/List;Lnet/minecraft/item/ItemStack;)V",
            "fluidAmountDetails(Lnet/minecraftforge/fluids/FluidStack;)Ljava/lang/String;",
            "drawPagedTooltip(Lnet/minecraft/client/gui/FontRenderer;IILjava/util/List;)V");
        assertHas("nei/LayoutManager", "searchField", "quantity", "itemPanel", "bookmarkPanel");
        assertHas("nei/SearchField", "handleKeyPress(IC)Z", "setFocus(Z)V");
        assertHas("nei/ItemQuantityField", "handleKeyPress(IC)Z", "setFocus(Z)V");
        assertHas("nei/ItemPanels", "itemPanel", "bookmarkPanel");
        assertHas("nei/PanelWidget", "draggedStack");
        assertHas("lib/render/FontUtils", "fontRenderer");
    }

    @Test
    public void otherModsFindWhatTheyCall() throws IOException {
        assertHas("nei/NEIClientConfig", "ignorePotionOverlap()Z", "isBookmarkPanelHidden()Z");
        assertHas("nei/api/API", "hideItem(Ljava/lang/String;)V");
        assertHas("nei/LayoutManager", "instance()L" + OURS + "nei/LayoutManager;");
    }

    private static void assertHas(String name, String... members) throws IOException {
        Set<String> missing = new HashSet<>();
        for (String member : members) missing.add(member);
        try (InputStream file = NeiApiTest.class.getResourceAsStream("/" + OURS + name + ".class")) {
            new ClassReader(file).accept(new ClassVisitor(Opcodes.ASM5) {

                @Override
                public MethodVisitor visitMethod(int access, String method, String desc, String signature,
                    String[] exceptions) {
                    missing.remove(method + desc);
                    return null;
                }

                @Override
                public FieldVisitor visitField(int access, String field, String desc, String signature, Object value) {
                    missing.remove(field);
                    return null;
                }
            }, 0);
        }
        assertEquals(name, new HashSet<String>(), missing);
    }
}
