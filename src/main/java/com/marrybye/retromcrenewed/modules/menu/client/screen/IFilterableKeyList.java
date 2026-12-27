package com.marrybye.retromcrenewed.modules.menu.client.screen;

/** Implemented by {@code GuiKeyBindingListMixin} to filter keybind entries live. */
public interface IFilterableKeyList {

    void menu$applyFilter(String query, KeyBindFilter.Mode mode);
}
