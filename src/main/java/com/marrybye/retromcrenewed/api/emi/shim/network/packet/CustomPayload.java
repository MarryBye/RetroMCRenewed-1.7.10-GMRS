package com.marrybye.retromcrenewed.api.emi.shim.network.packet;

import net.minecraft.util.ResourceLocation;

import cpw.mods.fml.common.network.simpleimpl.IMessage;

public interface CustomPayload extends IMessage {

    ResourceLocation getId();
}
