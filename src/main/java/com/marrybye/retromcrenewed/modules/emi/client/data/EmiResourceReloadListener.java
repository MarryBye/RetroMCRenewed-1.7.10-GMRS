package com.marrybye.retromcrenewed.modules.emi.client.data;

import net.minecraft.util.ResourceLocation;

import com.marrybye.retromcrenewed.api.emi.shim.resource.ResourceReloader;

public interface EmiResourceReloadListener extends ResourceReloader {

    ResourceLocation getEmiId();
}
