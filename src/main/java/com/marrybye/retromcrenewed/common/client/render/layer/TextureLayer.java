package com.marrybye.retromcrenewed.common.client.render.layer;

import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

/**
 * One texture over the body of a mob: clothes, a pattern, glowing eyes. It has the shape of the body unless it gets a
 * {@link #model} of its own.
 *
 * @param <E> the kind of mob
 */
public final class TextureLayer<E extends EntityLivingBase> {

    private static final float FULL_LIGHT = 240.0F;

    private final Function<? super E, ResourceLocation> texture;
    private Predicate<? super E> condition = entity -> true;
    private Consumer<? super E> preparation = entity -> {};
    private ToIntFunction<? super E> tint;
    private Predicate<? super E> glint = entity -> false;
    private ModelBase model;
    private boolean glowing;
    private boolean blended;

    private TextureLayer(Function<? super E, ResourceLocation> texture) {
        this.texture = texture;
    }

    /** @param texture gives null for a mob without this layer */
    public static <E extends EntityLivingBase> TextureLayer<E> of(Function<? super E, ResourceLocation> texture) {
        return new TextureLayer<>(texture);
    }

    public static <E extends EntityLivingBase> TextureLayer<E> of(ResourceLocation texture) {
        return new TextureLayer<>(entity -> texture);
    }

    /** Draws another model than that of the body, which takes over the pose of the body. */
    public TextureLayer<E> model(ModelBase model) {
        this.model = model;
        return this;
    }

    public TextureLayer<E> when(Predicate<? super E> condition) {
        this.condition = condition;
        return this;
    }

    /** Called right before the layer is drawn, for example to hide a part of its model. */
    public TextureLayer<E> prepare(Consumer<? super E> preparation) {
        this.preparation = preparation;
        return this;
    }

    /** Multiplies the texture with a colour, 0xRRGGBB. */
    public TextureLayer<E> tint(ToIntFunction<? super E> tint) {
        this.tint = tint;
        return this;
    }

    /** The glint of enchanted things. */
    public TextureLayer<E> glint(Predicate<? super E> glint) {
        this.glint = glint;
        return this;
    }

    /** Full light and no shading. */
    public TextureLayer<E> glowing() {
        this.glowing = true;
        return this;
    }

    /** Half-transparent pixels let the layers below show through. */
    public TextureLayer<E> blended() {
        this.blended = true;
        return this;
    }

    public static void color(int rgb) {
        GL11.glColor4f((rgb >> 16 & 255) / 255.0F, (rgb >> 8 & 255) / 255.0F, (rgb & 255) / 255.0F, 1.0F);
    }

    /** @return the model of its own that was drawn and still needs the colour of a hurt mob, or null */
    ModelBase render(ModelBase body, E entity, float limbSwing, float limbAmount, float age, float headYaw,
        float headPitch, float scale) {
        ResourceLocation location = this.condition.test(entity) ? this.texture.apply(entity) : null;
        if (location == null) return null;
        ModelBase shape = this.model == null ? body : this.model;
        if (shape != body) copyPose(body, shape);
        this.preparation.accept(entity);
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(location);
        if (this.tint == null) GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        else color(this.tint.applyAsInt(entity));

        float lightX = OpenGlHelper.lastBrightnessX;
        float lightY = OpenGlHelper.lastBrightnessY;
        if (this.glowing) {
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, FULL_LIGHT, FULL_LIGHT);
            GL11.glDisable(GL11.GL_LIGHTING);
        }
        // With Angelica the same shape does not get exactly the same depth again, and the body would shine through.
        boolean raised = this.blended || shape == body;
        if (raised) {
            GL11.glEnable(GL11.GL_POLYGON_OFFSET_FILL);
            GL11.glPolygonOffset(-1.0F, -2.0F);
        }
        if (this.blended) {
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        }
        shape.render(entity, limbSwing, limbAmount, age, headYaw, headPitch, scale);
        if (this.glint.test(entity)) {
            GlintLayer.render(shape, entity, limbSwing, limbAmount, age, headYaw, headPitch, scale);
        }
        if (raised) {
            // Its pixels lie in front of the body, so the colour of a hurt mob needs the same offset.
            HurtLayer.render(shape, entity, limbSwing, limbAmount, age, headYaw, headPitch, scale);
            GL11.glPolygonOffset(0.0F, 0.0F);
            GL11.glDisable(GL11.GL_POLYGON_OFFSET_FILL);
        }
        if (this.blended) GL11.glDisable(GL11.GL_BLEND);
        if (this.glowing) {
            GL11.glEnable(GL11.GL_LIGHTING);
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lightX, lightY);
        }
        if (this.tint != null) GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        return raised ? null : shape;
    }

    private static void copyPose(ModelBase from, ModelBase to) {
        to.onGround = from.onGround;
        to.isRiding = from.isRiding;
        to.isChild = from.isChild;
        if (from instanceof ModelBiped source && to instanceof ModelBiped target) {
            target.heldItemRight = source.heldItemRight;
        }
    }
}
