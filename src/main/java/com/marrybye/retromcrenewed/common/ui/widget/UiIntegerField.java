package com.marrybye.retromcrenewed.common.ui.widget;

/**
 * Convenience numeric field restricted to whole numbers.
 */
public final class UiIntegerField extends UiNumberField {

    public UiIntegerField() {
        setAllowDecimals(false);
    }
}
