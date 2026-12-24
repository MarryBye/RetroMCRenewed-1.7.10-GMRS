package com.marrybye.retromcrenewed.common.ui.config;

import com.marrybye.retromcrenewed.common.ui.widget.UiIcon;

/** Describes the options of one module. It is registered during preInit. */
public interface MbConfigScreenProvider {

    /** Id of the module, which keeps the ids of its categories apart from those of the other modules. */
    String getModule();

    String getTitleKey();

    UiIcon getIcon();

    void build(MbConfigScreenBuilder builder);
}
