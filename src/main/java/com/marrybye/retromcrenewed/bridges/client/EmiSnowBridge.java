package com.marrybye.retromcrenewed.bridges.client;

import com.marrybye.retromcrenewed.api.emi.widget.Bounds;
import com.marrybye.retromcrenewed.bridges.IBridge;
import com.marrybye.retromcrenewed.modules.emi.client.screen.EmiScreenManager;
import com.marrybye.retromcrenewed.modules.weather.client.SnowGuiElements;
import com.marrybye.retromcrenewed.modules.weather.client.SnowGuiRect;

/** Snow also lies on the panels of EMI. */
public final class EmiSnowBridge implements IBridge {

    @Override
    public void connect() {
        SnowGuiElements.addSource((screen, areas) -> {
            for (Bounds panel : EmiScreenManager.getWindows(screen))
                areas.add(new SnowGuiRect(panel.x(), panel.y(), panel.width(), panel.height(), false));
        });
    }
}
