package com.marrybye.retromcrenewed.modules.combat.client.renderer;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import com.marrybye.retromcrenewed.common.client.render.layer.TextureLayer;
import com.marrybye.retromcrenewed.common.compat.BackhandCompat;
import com.marrybye.retromcrenewed.common.util.DyeColors;
import com.marrybye.retromcrenewed.modules.banners.BannerData;
import com.marrybye.retromcrenewed.modules.banners.BannerPattern;
import com.marrybye.retromcrenewed.modules.combat.client.ClientShieldRenderHandler;
import com.marrybye.retromcrenewed.modules.combat.client.model.ModelShield;
import com.marrybye.retromcrenewed.modules.combat.compat.TwoHandedCompat;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class ShieldItemRenderer implements IItemRenderer {

    private static final ResourceLocation SHIELD_BASE_TEXTURE = new ResourceLocation(
        "retromcrenewed",
        "textures/entity/shield_base.png");
    private static final ResourceLocation SHIELD_NOPATTERN_TEXTURE = new ResourceLocation(
        "retromcrenewed",
        "textures/entity/shield_base_nopattern.png");
    private static final ResourceLocation PATTERN_BASE = patternTexture("base");
    /** The banner patterns cut to the shape of the shield, in the order of the enum. */
    private static final ResourceLocation[] PATTERNS = Arrays.stream(BannerPattern.values())
        .map(pattern -> patternTexture(pattern.getAssetName()))
        .toArray(ResourceLocation[]::new);

    private static final class AnimState {

        private float progress;
        private long lastTime;
    }

    private final ModelShield model = new ModelShield();
    private final Map<Integer, AnimState> tuckProgressByKey = new HashMap<>();
    private final Map<Integer, AnimState> blockProgressByKey = new HashMap<>();

    private static final java.nio.FloatBuffer COLOR_BUFFER = net.minecraft.client.renderer.GLAllocation
        .createDirectFloatBuffer(16);

    private static java.nio.FloatBuffer colorBuffer(float r, float g, float b, float a) {
        COLOR_BUFFER.clear();
        COLOR_BUFFER.put(r)
            .put(g)
            .put(b)
            .put(a);
        COLOR_BUFFER.flip();
        return COLOR_BUFFER;
    }

    private static void enableShieldGuiLighting() {
        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glEnable(GL11.GL_LIGHT0);
        GL11.glDisable(GL11.GL_LIGHT1);
        GL11.glEnable(GL11.GL_COLOR_MATERIAL);
        GL11.glColorMaterial(GL11.GL_FRONT_AND_BACK, GL11.GL_AMBIENT_AND_DIFFUSE);

        // Directional front-light (from camera/viewer) matching Minecraft's "gui_light": "front"
        GL11.glLight(GL11.GL_LIGHT0, GL11.GL_POSITION, colorBuffer(-0.2F, -0.3F, 1.0F, 0.0F));
        GL11.glLight(GL11.GL_LIGHT0, GL11.GL_DIFFUSE, colorBuffer(0.35F, 0.35F, 0.35F, 1.0F));
        GL11.glLight(GL11.GL_LIGHT0, GL11.GL_AMBIENT, colorBuffer(0.0F, 0.0F, 0.0F, 1.0F));
        GL11.glLight(GL11.GL_LIGHT0, GL11.GL_SPECULAR, colorBuffer(0.0F, 0.0F, 0.0F, 1.0F));

        GL11.glShadeModel(GL11.GL_FLAT);
        // High ambient light (0.8) ensures vivid textures and prevents dark shadows
        GL11.glLightModel(GL11.GL_LIGHT_MODEL_AMBIENT, colorBuffer(0.8F, 0.8F, 0.8F, 1.0F));
    }

    @Override
    public boolean handleRenderType(ItemStack item, ItemRenderType type) {
        return type == ItemRenderType.EQUIPPED || type == ItemRenderType.EQUIPPED_FIRST_PERSON
            || type == ItemRenderType.ENTITY
            || type == ItemRenderType.INVENTORY;
    }

    @Override
    public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
        if (type == ItemRenderType.ENTITY) {
            return helper == ItemRendererHelper.ENTITY_ROTATION || helper == ItemRendererHelper.ENTITY_BOBBING;
        }
        if (type == ItemRenderType.EQUIPPED || type == ItemRenderType.EQUIPPED_FIRST_PERSON) {
            return helper == ItemRendererHelper.EQUIPPED_BLOCK;
        }
        return false;
    }

    private static ResourceLocation patternTexture(String name) {
        return new ResourceLocation("retromcrenewed", "textures/entity/shield_patterns/" + name + ".png");
    }

    private void renderPattern(ResourceLocation texture, int color, float offset) {
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(texture);
        TextureLayer.color(DyeColors.getTint(color));
        GL11.glPolygonOffset(offset, offset);
        this.model.renderPlate();
    }

    private void renderShieldModel(ItemStack item) {
        boolean decorated = BannerData.isDecorated(item);
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(decorated ? SHIELD_BASE_TEXTURE : SHIELD_NOPATTERN_TEXTURE);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.model.render();
        if (!decorated) return;
        GL11.glEnable(GL11.GL_POLYGON_OFFSET_FILL);
        this.renderPattern(PATTERN_BASE, BannerData.getDecorationColor(item), -1.0F);
        for (BannerData.Layer layer : BannerData.getLayers(item)) {
            this.renderPattern(PATTERNS[layer.pattern.ordinal()], layer.color, -2.0F);
        }
        GL11.glDisable(GL11.GL_POLYGON_OFFSET_FILL);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private float advanceProgress(Map<Integer, AnimState> map, int key, boolean targetOn, float durationSeconds) {
        long now = Minecraft.getSystemTime();
        AnimState state = map.get(key);
        long elapsedMillis = 0L;
        if (state == null) {
            state = new AnimState();
            state.progress = 0.0F;
            state.lastTime = now;
        } else {
            elapsedMillis = now - state.lastTime;
            state.lastTime = now;
            if (elapsedMillis < 0L) {
                elapsedMillis = 0L;
            }
            if (elapsedMillis > 250L) {
                elapsedMillis = 120L;
            }
        }
        float current = state.progress;
        float target = targetOn ? 1.0F : 0.0F;
        float step = (elapsedMillis / 1000.0F) / durationSeconds;
        if (current < target) {
            current = Math.min(target, current + step);
        } else if (current > target) {
            current = Math.max(target, current - step);
        }
        if (current <= 0.0001F && !targetOn) {
            map.remove(key);
            return 0.0F;
        }
        state.progress = current;
        map.put(key, state);
        if (map.size() > 2048) {
            map.clear();
            map.put(key, state);
        }
        return current;
    }

    /** The tuck progress of the offhand shield: 1 when a two-handed or ranged weapon hides it. */
    private float advanceTuck(EntityPlayer player) {
        boolean tucked = TwoHandedCompat.shouldTuckAwayShield(player, TwoHandedCompat.getMainHandItem(player));
        return advanceProgress(this.tuckProgressByKey, player.getEntityId(), tucked, 0.2F);
    }

    /**
     * Applies a display transform of the 26.4 shield models and the axis flip of its special renderer. The left hand
     * mirrors the horizontal translation and the Y and Z rotations, as in 26.4 {@code ItemTransform.apply}.
     */
    private static void applyDisplay(boolean leftHand, float rotX, float rotY, float rotZ, float x, float y, float z,
        float scale) {
        float side = leftHand ? -1.0F : 1.0F;
        GL11.glTranslatef(side * x / 16.0F, y / 16.0F, z / 16.0F);
        GL11.glRotatef(rotX, 1.0F, 0.0F, 0.0F);
        GL11.glRotatef(side * rotY, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(side * rotZ, 0.0F, 0.0F, 1.0F);
        GL11.glScalef(scale, scale, scale);
        GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
        GL11.glScalef(1.0F, -1.0F, -1.0F);
    }

    /** Backhand offsets the mirrored offhand by twice the depth of the arm pivot, which moves while attacking. */
    private static float getOffhandDepthOffset(EntityPlayer player) {
        Render render = RenderManager.instance.getEntityRenderObject(player);
        return render instanceof RenderPlayer
            ? ((RenderPlayer) render).modelBipedMain.bipedLeftArm.rotationPointZ * 2.0F / 16.0F
            : 0.0F;
    }

    private void renderFirstPerson(ItemStack item, EntityPlayer player) {
        // Backhand selects the offhand slot while it draws the offhand item.
        boolean offhand = BackhandCompat.isUsingOffhand(player);
        float tuck = offhand ? advanceTuck(player) : 0.0F;
        if (tuck >= 0.999F) {
            return;
        }
        boolean blocking = ClientShieldRenderHandler.getRaisedShieldHand(player) == (offhand ? 2 : 1);
        int key = (player != null ? player.getEntityId() : 0) * 2 + (offhand ? 1 : 0);
        float block = advanceProgress(this.blockProgressByKey, key, blocking, 0.15F);

        // Undo the scale and rotation of ItemRenderer to return to the arm transform, which equals the one of 26.4.
        GL11.glScalef(1.0F / 0.4F, 1.0F / 0.4F, 1.0F / 0.4F);
        GL11.glRotatef(-45.0F, 0.0F, 1.0F, 0.0F);
        if (offhand) {
            GL11.glScalef(-1.0F, 1.0F, 1.0F);
        }
        GL11.glTranslatef(0.0F, -tuck, 0.0F);
        // firstperson_righthand and firstperson_lefthand of item/shield and item/shield_blocking
        applyDisplay(
            offhand,
            0.0F,
            180.0F,
            lerp(5.0F, -5.0F, block),
            offhand ? lerp(10.0F, 5.0F, block) : lerp(-10.0F, -15.0F, block),
            offhand ? lerp(0.0F, 5.0F, block) : lerp(1.75F, 3.25F, block),
            lerp(-10.0F, -11.0F, block),
            1.25F);
        this.renderShieldModel(item);
    }

    private void renderThirdPerson(ItemStack item, EntityPlayer player) {
        boolean offhand = TwoHandedCompat.isOffhand(player, item);
        if (offhand && advanceTuck(player) >= 0.999F) {
            return;
        }
        // Undo the flat item transform of RenderPlayer and RenderBiped to return to the pivot of the arm.
        GL11.glRotatef(-20.0F, 0.0F, 0.0F, 1.0F);
        GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
        GL11.glRotatef(-60.0F, 0.0F, 0.0F, 1.0F);
        GL11.glScalef(1.0F / 0.375F, 1.0F / 0.375F, 1.0F / 0.375F);
        GL11.glTranslatef(-0.1875F, -0.625F, 0.125F);
        if (offhand) {
            GL11.glTranslatef(0.0F, 0.0F, getOffhandDepthOffset(player));
            GL11.glScalef(-1.0F, 1.0F, 1.0F);
        }

        // 26.4 ItemInHandLayer
        GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.0F);
        GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
        GL11.glTranslatef((offhand ? -1.0F : 1.0F) / 16.0F, 2.0F / 16.0F, -10.0F / 16.0F);

        // thirdperson_righthand and thirdperson_lefthand of item/shield_blocking and item/shield
        if (ClientShieldRenderHandler.getRaisedShieldHand(player) == (offhand ? 2 : 1)) {
            applyDisplay(
                offhand,
                45.0F,
                155.0F,
                0.0F,
                offhand ? 11.51F : -3.49F,
                offhand ? 7.0F : 11.0F,
                offhand ? 2.5F : -2.0F,
                1.0F);
        } else {
            applyDisplay(offhand, 0.0F, 90.0F, 0.0F, 10.0F, 6.0F, offhand ? 12.0F : -4.0F, 1.0F);
        }
        this.renderShieldModel(item);
    }

    private static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    @Override
    public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
        if (type == ItemRenderType.INVENTORY) {
            GL11.glPushAttrib(
                GL11.GL_ENABLE_BIT | GL11.GL_LIGHTING_BIT
                    | GL11.GL_COLOR_BUFFER_BIT
                    | GL11.GL_DEPTH_BUFFER_BIT
                    | GL11.GL_CURRENT_BIT);
            GL11.glPushMatrix();
            try {
                GL11.glEnable(GL11.GL_ALPHA_TEST);
                GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);
                GL11.glEnable(GL11.GL_BLEND);
                OpenGlHelper.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);

                GL11.glEnable(GL11.GL_DEPTH_TEST);
                GL11.glDisable(GL11.GL_CULL_FACE);
                GL11.glEnable(GL12.GL_RESCALE_NORMAL);

                // Front GUI lighting so the shield is properly bright and not obscured by dark shadows
                enableShieldGuiLighting();
                GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);

                // Centered in 16x16 inventory slot
                GL11.glTranslatef(7.5F, 7.5F, 50.0F);
                GL11.glScalef(10.8F, 10.8F, 10.8F);

                // Mojang authentic GUI display rotation for 2D GUI coordinates:
                GL11.glRotatef(-15.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(-25.0F, 0.0F, 1.0F, 0.0F);
                GL11.glRotatef(5.0F, 0.0F, 0.0F, 1.0F);
                GL11.glScalef(1.0F, 1.0F, -1.0F);

                this.renderShieldModel(item);
            } finally {
                GL11.glPopMatrix();
                GL11.glPopAttrib();
                RenderHelper.enableGUIStandardItemLighting();
            }
            return;
        }

        GL11.glPushAttrib(
            GL11.GL_ENABLE_BIT | GL11.GL_LIGHTING_BIT
                | GL11.GL_COLOR_BUFFER_BIT
                | GL11.GL_DEPTH_BUFFER_BIT
                | GL11.GL_CURRENT_BIT);
        GL11.glPushMatrix();
        try {
            GL11.glEnable(GL11.GL_ALPHA_TEST);
            GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);
            GL11.glEnable(GL11.GL_BLEND);
            OpenGlHelper.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);

            if (type == ItemRenderType.EQUIPPED || type == ItemRenderType.EQUIPPED_FIRST_PERSON) {
                // Backhand draws the offhand mirrored, with the opposite face winding.
                GL11.glDisable(GL11.GL_CULL_FACE);
                // Undo Forge EQUIPPED_BLOCK translation
                GL11.glTranslatef(0.5F, 0.5F, 0.5F);
                EntityPlayer player = data.length > 1 && data[1] instanceof EntityPlayer ? (EntityPlayer) data[1]
                    : null;
                if (type == ItemRenderType.EQUIPPED) {
                    this.renderThirdPerson(item, player);
                } else {
                    this.renderFirstPerson(item, player);
                }
            } else if (type == ItemRenderType.ENTITY) {
                GL11.glTranslatef(0.0F, 0.35F, 0.0F);
                GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
                GL11.glScalef(0.8F, 0.8F, 0.8F);
                this.renderShieldModel(item);
            }
        } finally {
            GL11.glPopMatrix();
            GL11.glPopAttrib();
        }
    }
}
