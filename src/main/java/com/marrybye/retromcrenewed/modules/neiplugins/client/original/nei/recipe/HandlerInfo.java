package com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.recipe;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.drawable.DrawableResource;

/** How the page of a handler looks. */
public class HandlerInfo {

    public static final int DEFAULT_HEIGHT = 65;
    public static final int DEFAULT_WIDTH = 166;

    /** By the name of the page or of the class of its handler. */
    public static final Map<String, HandlerInfo> INFOS = new HashMap<>();

    private final String handler;
    private final String modName;
    private final String modId;
    private int height = DEFAULT_HEIGHT;
    private int width = DEFAULT_WIDTH;
    private int shiftY;
    private ItemStack stack;
    private DrawableResource image;

    private HandlerInfo(String handler, String modName, String modId) {
        this.handler = handler;
        this.modName = modName;
        this.modId = modId;
    }

    public String getHandlerName() {
        return this.handler;
    }

    public String getModName() {
        return this.modName;
    }

    public String getModId() {
        return this.modId;
    }

    public int getHeight() {
        return this.height;
    }

    public int getWidth() {
        return this.width;
    }

    public int getYShift() {
        return this.shiftY;
    }

    public ItemStack getItemStack() {
        return this.stack;
    }

    public DrawableResource getImage() {
        return this.image;
    }

    public static class Builder {

        private final HandlerInfo info;

        public Builder(String handler, String modName, String modId) {
            this.info = new HandlerInfo(handler, modName, modId);
        }

        public Builder(Class<?> handler, String modName, String modId) {
            this(handler.getName(), modName, modId);
        }

        public Builder setHeight(int height) {
            this.info.height = height;
            return this;
        }

        public Builder setWidth(int width) {
            this.info.width = width;
            return this;
        }

        public Builder setShiftY(int shift) {
            this.info.shiftY = shift;
            return this;
        }

        public Builder setDisplayStack(ItemStack stack) {
            this.info.stack = stack;
            return this;
        }

        public Builder setDisplayImage(DrawableResource image) {
            this.info.image = image;
            return this;
        }

        // What follows belongs to parts of its screen that EMI does in its own way.

        public Builder setMaxRecipesPerPage(int count) {
            return this;
        }

        public Builder setMultipleWidgetsAllowed(boolean allowed) {
            return this;
        }

        public Builder setShowBadge(boolean shown) {
            return this;
        }

        public Builder setShowFavoritesButton(boolean shown) {
            return this;
        }

        public Builder setShowOverlayButton(boolean shown) {
            return this;
        }

        public HandlerInfo build() {
            return this.info;
        }
    }
}
