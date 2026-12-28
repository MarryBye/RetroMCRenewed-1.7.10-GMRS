package com.marrybye.retromcrenewed.api.emi.shim.client.render;

public interface VertexConsumerProvider {

    VertexConsumer getBuffer(RenderLayer layer);
}
