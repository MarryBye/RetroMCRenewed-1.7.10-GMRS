package com.marrybye.retromcrenewed.common.client.shape;

import net.minecraftforge.common.MinecraftForge;

import com.marrybye.retromcrenewed.common.shape.TileEntityShapeSign;

import cpw.mods.fml.client.registry.ClientRegistry;

public final class ShapeClient {

    private ShapeClient() {}

    public static void init() {
        MinecraftForge.EVENT_BUS.register(new ShapeIcons());
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntityShapeSign.class, new ShapeSignRenderer());
    }
}
