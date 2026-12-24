package com.marrybye.retromcrenewed.common.client.gui;

/** The parts of screens for which 1.7.10 has no texture of its own. The module "textures" turns them on and off. */
public final class ModernGui {

    public static final GuiSprite SLIDER = new GuiSprite("widget/slider", 200, 20, 1);
    public static final GuiSprite SLIDER_HANDLE = new GuiSprite("widget/slider_handle", 8, 20, 2, 3);
    public static final GuiSprite SLIDER_HANDLE_HIGHLIGHTED = new GuiSprite(
        "widget/slider_handle_highlighted",
        8,
        20,
        2,
        3);
    public static final GuiSprite TEXT_FIELD = new GuiSprite("widget/text_field", 200, 20, 1);
    public static final GuiSprite TEXT_FIELD_HIGHLIGHTED = new GuiSprite("widget/text_field_highlighted", 200, 20, 1);
    public static final GuiSprite SCROLLER = new GuiSprite("widget/scroller", 6, 32, 1);
    public static final GuiSprite SCROLLER_BACKGROUND = new GuiSprite("widget/scroller_background", 6, 32, 1);
    public static final GuiSprite SLOT_BACK = new GuiSprite("container/slot_highlight_back", 24, 24, 4);
    public static final GuiSprite SLOT_FRONT = new GuiSprite("container/slot_highlight_front", 24, 24, 4);

    private static boolean widgets;

    private ModernGui() {}

    /** Whether buttons have the texture of 26.4, so that everything else has to match them. */
    public static boolean hasWidgets() {
        return widgets;
    }

    public static void setWidgets(boolean modern) {
        widgets = modern;
    }

    public static void drawTextField(int x, int y, int width, int height, boolean focused) {
        (focused ? TEXT_FIELD_HIGHLIGHTED : TEXT_FIELD).draw(x, y, width, height);
    }

    public static void drawSliderHandle(int x, int y, int height, boolean highlighted) {
        (highlighted ? SLIDER_HANDLE_HIGHLIGHTED : SLIDER_HANDLE).draw(x, y, 8, height);
    }
}
