package com.marrybye.retromcrenewed.common.client.render.look;

import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.ToDoubleFunction;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.common.client.model.PartModel;
import com.marrybye.retromcrenewed.common.client.render.layer.TextureLayer;
import com.marrybye.retromcrenewed.common.client.render.layer.TextureLayers;

/**
 * How a mob of 1.7.10 looks in 26.4: another model with its texture and layers. The renderer of the mob draws it
 * instead of its
 * own model, passes and equipment; everything else, such as the name and the red of a hurt mob, stays.
 *
 * @param <E> the kind of mob
 */
public final class MobLook<E extends EntityLivingBase> {

    private static final int GREATER = GL11.GL_GREATER;

    private final PartModel model;
    private final Function<? super E, ResourceLocation> texture;
    private final TextureLayers<E> layers = new TextureLayers<>();
    private ToDoubleFunction<? super E> brightness;
    private Consumer<? super E> equipment;

    public MobLook(PartModel model, Function<? super E, ResourceLocation> texture) {
        this.model = model;
        this.texture = texture;
    }

    public MobLook<E> add(TextureLayer<E> layer) {
        this.layers.add(layer);
        return this;
    }

    /** Darkens the body, for example of a wet wolf. 1 is normal. */
    public MobLook<E> brightness(ToDoubleFunction<? super E> brightness) {
        this.brightness = brightness;
        return this;
    }

    /** Draws what the mob holds or carries. The model still has its pose. */
    public MobLook<E> equipment(Consumer<? super E> equipment) {
        this.equipment = equipment;
        return this;
    }

    public PartModel getModel() {
        return this.model;
    }

    /** {@code RendererLivingEntity.renderModel}, then the layers. */
    @SuppressWarnings("unchecked")
    public void render(EntityLivingBase mob, float swing, float amount, float age, float yaw, float pitch,
        float scale) {
        E entity = (E) mob;
        Minecraft minecraft = Minecraft.getMinecraft();
        minecraft.getTextureManager()
            .bindTexture(this.texture.apply(entity));
        if (!entity.isInvisible()) {
            float light = this.brightness == null ? 1.0F : (float) this.brightness.applyAsDouble(entity);
            GL11.glColor4f(light, light, light, 1.0F);
            this.model.render(entity, swing, amount, age, yaw, pitch, scale);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.layers.render(this.model, entity, swing, amount, age, yaw, pitch, scale);
        } else if (!entity.isInvisibleToPlayer(minecraft.thePlayer)) {
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 0.15F);
            GL11.glDepthMask(false);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GL11.glAlphaFunc(GREATER, 0.003921569F);
            this.model.render(entity, swing, amount, age, yaw, pitch, scale);
            GL11.glDisable(GL11.GL_BLEND);
            GL11.glAlphaFunc(GREATER, 0.1F);
            GL11.glDepthMask(true);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        }
    }

    @SuppressWarnings("unchecked")
    public void renderEquipment(EntityLivingBase entity) {
        if (this.equipment != null) this.equipment.accept((E) entity);
    }
}
