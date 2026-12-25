package com.marrybye.retromcrenewed.modules.offhand.client;

import net.minecraft.block.Block;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.MinecraftForgeClient;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.common.client.render.HandMirror;
import com.marrybye.retromcrenewed.common.entity.Offhand;

/** The item in the left arm of a player: that of RenderPlayer.renderEquippedItems, mirrored. */
public final class OffhandLayer {

    private OffhandLayer() {}

    public static void render(RenderPlayer renderer, AbstractClientPlayer player) {
        if (Offhand.getItem(player) == null) return;
        Hands.draw(player, true, () -> {
            GL11.glPushMatrix();
            renderer.modelBipedMain.bipedLeftArm.postRender(0.0625F);
            HandMirror.begin();
            ItemStack stack = Offhand.getItem(player);
            // A cast rod is only a stick, unless the main hand has cast it.
            if (stack.getItem() == Items.fishing_rod && player.fishEntity != null && !hasRod(player))
                stack = new ItemStack(Items.stick);
            place(player, stack);
            draw(player, stack);
            HandMirror.end();
            GL11.glPopMatrix();
        });
    }

    public static boolean hasRod(AbstractClientPlayer player) {
        ItemStack main = Offhand.getMainItem(player);
        return main != null && main.getItem() == Items.fishing_rod;
    }

    private static void place(AbstractClientPlayer player, ItemStack stack) {
        Item item = stack.getItem();
        GL11.glTranslatef(-0.0625F, 0.4375F, 0.0625F);
        if (isBlock(stack)) {
            GL11.glTranslatef(0.0F, 0.1875F, -0.3125F);
            GL11.glRotatef(20.0F, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
            GL11.glScalef(-0.375F, -0.375F, 0.375F);
        } else if (item == Items.bow) {
            GL11.glTranslatef(0.0F, 0.125F, 0.3125F);
            GL11.glRotatef(-20.0F, 0.0F, 1.0F, 0.0F);
            turnTool();
        } else if (item.isFull3D()) {
            if (item.shouldRotateAroundWhenRendering()) {
                GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
                GL11.glTranslatef(0.0F, -0.125F, 0.0F);
            }
            if (player.getItemInUseCount() > 0 && stack.getItemUseAction() == EnumAction.block) {
                GL11.glTranslatef(0.05F, 0.0F, -0.1F);
                GL11.glRotatef(-50.0F, 0.0F, 1.0F, 0.0F);
                GL11.glRotatef(-10.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(-60.0F, 0.0F, 0.0F, 1.0F);
            }
            GL11.glTranslatef(0.0F, 0.1875F, 0.0F);
            turnTool();
        } else {
            GL11.glTranslatef(0.25F, 0.1875F, -0.1875F);
            GL11.glScalef(0.375F, 0.375F, 0.375F);
            GL11.glRotatef(60.0F, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(20.0F, 0.0F, 0.0F, 1.0F);
        }
    }

    private static boolean isBlock(ItemStack stack) {
        IItemRenderer custom = MinecraftForgeClient.getItemRenderer(stack, IItemRenderer.ItemRenderType.EQUIPPED);
        if (custom != null && custom.shouldUseRenderHelper(
            IItemRenderer.ItemRenderType.EQUIPPED,
            stack,
            IItemRenderer.ItemRendererHelper.BLOCK_3D)) return true;
        return stack.getItem() instanceof ItemBlock && RenderBlocks.renderItemIn3d(
            Block.getBlockFromItem(stack.getItem())
                .getRenderType());
    }

    private static void turnTool() {
        GL11.glScalef(0.625F, -0.625F, 0.625F);
        GL11.glRotatef(-100.0F, 1.0F, 0.0F, 0.0F);
        GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
    }

    private static void draw(AbstractClientPlayer player, ItemStack stack) {
        Item item = stack.getItem();
        ItemRenderer renderer = RenderManager.instance.itemRenderer;
        int passes = item.requiresMultipleRenderPasses() ? item.getRenderPasses(stack.getItemDamage()) : 1;
        for (int pass = 0; pass < passes; pass++) {
            int color = item.getColorFromItemStack(stack, pass);
            GL11.glColor4f((color >> 16 & 255) / 255.0F, (color >> 8 & 255) / 255.0F, (color & 255) / 255.0F, 1.0F);
            renderer.renderItem(player, stack, pass);
        }
    }
}
