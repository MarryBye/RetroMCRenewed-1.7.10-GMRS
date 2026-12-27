package com.marrybye.retromcrenewed.bridges.client;

import com.marrybye.retromcrenewed.bridges.EndNetherBridge;
import com.marrybye.retromcrenewed.modules.end.client.MobHeadRenderer;
import com.marrybye.retromcrenewed.modules.nether.client.model.ModelPiglinHead;

/** The head of a piglin is drawn with the model of the mob. */
public final class EndNetherClientBridge extends EndNetherBridge {

    @Override
    public void connect() {
        super.connect();
        MobHeadRenderer.setPiglin(new ModelPiglinHead()::render);
    }
}
