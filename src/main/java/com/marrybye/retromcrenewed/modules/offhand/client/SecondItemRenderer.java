package com.marrybye.retromcrenewed.modules.offhand.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.renderer.ItemRenderer;

import com.marrybye.retromcrenewed.common.entity.Offhand;

/** Draws the second hand in first person. It is one more renderer, because it raises and lowers its own item. */
public final class SecondItemRenderer {

    private static ItemRenderer renderer;

    private SecondItemRenderer() {}

    public static ItemRenderer get() {
        if (renderer == null) renderer = new ItemRenderer(Minecraft.getMinecraft());
        return renderer;
    }

    public static boolean is(Object other) {
        return other == renderer;
    }

    public static void update() {
        EntityClientPlayerMP player = Minecraft.getMinecraft().thePlayer;
        if (player != null) Offhand.run(player, get()::updateEquippedItem);
    }
}
