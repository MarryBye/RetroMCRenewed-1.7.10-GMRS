package com.marrybye.retromcrenewed.modules.offhand.client;

import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.common.client.render.HandMirror;
import com.marrybye.retromcrenewed.common.client.render.HeldItemLayer;
import com.marrybye.retromcrenewed.common.entity.Offhand;

/** The item in the left arm of a player: that of RenderPlayer.renderEquippedItems, mirrored. */
public final class OffhandLayer {

    private OffhandLayer() {}

    public static void render(RenderPlayer renderer, AbstractClientPlayer player) {
        if (Offhand.getItem(player) == null || Hands.isBlocked(player, true) || Offhand.isTaken(player, true)) return;
        Hands.draw(player, true, () -> {
            GL11.glPushMatrix();
            renderer.modelBipedMain.bipedLeftArm.postRender(0.0625F);
            HandMirror.begin();
            ItemStack stack = Offhand.getItem(player);
            // A cast rod is only a stick, unless the main hand has cast it.
            if (stack.getItem() == Items.fishing_rod && player.fishEntity != null && !hasRod(player))
                stack = new ItemStack(Items.stick);
            HeldItemLayer.draw(player, stack, player.getItemInUseCount() > 0);
            HandMirror.end();
            GL11.glPopMatrix();
        });
    }

    public static boolean hasRod(AbstractClientPlayer player) {
        ItemStack main = Offhand.getMainItem(player);
        return main != null && main.getItem() == Items.fishing_rod;
    }
}
