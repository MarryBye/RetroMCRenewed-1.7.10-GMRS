package com.marrybye.retromcrenewed.modules.end.client;

import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderPlayerEvent;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.modules.end.item.ItemElytra;
import com.marrybye.retromcrenewed.modules.movement.IPlayerResizeable;
import com.marrybye.retromcrenewed.modules.movement.Pose;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/** WingsLayer of 26.4: the elytra on the back of players, with the texture of their cape if they have one. */
public final class WingsRenderer {

    private static final ResourceLocation TEXTURE = new ResourceLocation("retromcrenewed:textures/entity/elytra.png");
    private static final ResourceLocation GLINT = new ResourceLocation("textures/misc/enchanted_item_glint.png");
    private static final int CHEST = 2;
    private static final float PIXEL = 0.0625F;

    private final ModelElytra model = new ModelElytra();
    private final Map<EntityPlayer, WingsState> states = new WeakHashMap<>();

    private static ItemStack getWings(EntityPlayer player) {
        ItemStack worn = player.inventory.armorItemInSlot(CHEST);
        return worn != null && worn.getItem() instanceof ItemElytra ? worn : null;
    }

    private WingsState getState(EntityPlayer player) {
        return this.states.computeIfAbsent(player, key -> new WingsState());
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.player.worldObj.isRemote) this.getState(event.player)
            .tick(event.player);
    }

    @SubscribeEvent
    public void hideCape(RenderPlayerEvent.Specials.Pre event) {
        if (getWings(event.entityPlayer) != null) event.renderCape = false;
    }

    @SubscribeEvent
    public void draw(RenderPlayerEvent.Specials.Post event) {
        ItemStack wings = getWings(event.entityPlayer);
        if (wings == null) return;
        AbstractClientPlayer player = (AbstractClientPlayer) event.entityPlayer;
        TextureManager textures = Minecraft.getMinecraft()
            .getTextureManager();
        textures.bindTexture(player.func_152122_n() && !player.getHideCape() ? player.getLocationCape() : TEXTURE);
        GL11.glPushMatrix();
        GL11.glColor4f(1, 1, 1, 1);
        GL11.glTranslatef(0, 0, 0.125F);
        this.render(player, event.partialRenderTick);
        if (wings.hasEffect(0)) this.drawGlint(textures, player, event.partialRenderTick);
        GL11.glPopMatrix();
    }

    private void render(EntityPlayer player, float partialTicks) {
        WingsState state = this.getState(player);
        this.model.render(
            ((IPlayerResizeable) player).getPose() == Pose.CROUCHING,
            state.getAngle(0, partialTicks),
            state.getAngle(1, partialTicks),
            state.getAngle(2, partialTicks),
            PIXEL);
    }

    /** As RendererLivingEntity draws it on armour. */
    private void drawGlint(TextureManager textures, EntityPlayer player, float partialTicks) {
        float time = player.ticksExisted + partialTicks;
        textures.bindTexture(GLINT);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glDepthFunc(GL11.GL_EQUAL);
        GL11.glDepthMask(false);
        GL11.glDisable(GL11.GL_LIGHTING);
        OpenGlHelper.glBlendFunc(GL11.GL_SRC_COLOR, GL11.GL_ONE, 1, 0);
        GL11.glColor4f(0.38F, 0.19F, 0.608F, 1);
        for (int pass = 0; pass < 2; pass++) {
            GL11.glMatrixMode(GL11.GL_TEXTURE);
            GL11.glLoadIdentity();
            GL11.glScalef(1 / 3F, 1 / 3F, 1 / 3F);
            GL11.glRotatef(30 - pass * 60, 0, 0, 1);
            GL11.glTranslatef(0, time * (0.001F + pass * 0.003F) * 20, 0);
            GL11.glMatrixMode(GL11.GL_MODELVIEW);
            this.render(player, partialTicks);
        }
        GL11.glMatrixMode(GL11.GL_TEXTURE);
        GL11.glLoadIdentity();
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glColor4f(1, 1, 1, 1);
        OpenGlHelper.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);
        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glDepthMask(true);
        GL11.glDepthFunc(GL11.GL_LEQUAL);
        GL11.glDisable(GL11.GL_BLEND);
    }
}
