package com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei;

public class LayoutManager {

    private static final LayoutManager INSTANCE = new LayoutManager();

    public static SearchField searchField = new SearchField();
    public static ItemQuantityField quantity = new ItemQuantityField();
    public static ItemPanel itemPanel = ItemPanels.itemPanel;
    public static BookmarkPanel bookmarkPanel = ItemPanels.bookmarkPanel;

    public static LayoutManager instance() {
        return INSTANCE;
    }
}
