package com.marrybye.retromcrenewed.common.client.model;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * A model of 26.4 from {@code models/entity}, where {@code tools/EntityModels.java} writes them. The parts have the
 * names of
 * 26.4 and start every frame in their place, as {@code EntityModel.setupAnim} does; {@link #pose} moves them from
 * there.
 */
public abstract class PartModel extends ModelBase {

    private static final float RADIANS = (float) Math.PI / 180.0F;

    /** Models are only drawn on one thread, and layers with a model of their own follow the one of the body. */
    private static float partialTicks;

    protected final Map<String, AnimatedPart> parts = new HashMap<>();
    private final AnimatedPart root;

    protected PartModel(String name) {
        JsonObject json = read(name);
        JsonArray size = json.getAsJsonArray("texture");
        this.textureWidth = size.get(0)
            .getAsInt();
        this.textureHeight = size.get(1)
            .getAsInt();
        this.root = build("root", json.getAsJsonObject("root"));
    }

    private static JsonObject read(String name) {
        String path = "/assets/retromcrenewed/models/entity/" + name + ".json";
        try (InputStream stream = PartModel.class.getResourceAsStream(path)) {
            return new JsonParser().parse(new InputStreamReader(stream, StandardCharsets.UTF_8))
                .getAsJsonObject();
        } catch (IOException e) {
            throw new IllegalStateException(path, e);
        }
    }

    private AnimatedPart build(String name, JsonObject json) {
        float[] pose = numbers(json.getAsJsonArray("pose"));
        AnimatedPart part = new AnimatedPart(this, 0, 0, pose[0], pose[1], pose[2]);
        part.rest(pose[3], pose[4], pose[5], pose[6]);
        if (json.has("cubes")) {
            for (JsonElement element : json.getAsJsonArray("cubes")) {
                float[] cube = numbers(element.getAsJsonArray());
                part.mirror = cube[11] != 0.0F;
                part.setTextureOffset((int) cube[0], (int) cube[1])
                    .addBox(cube[2], cube[3], cube[4], (int) cube[5], (int) cube[6], (int) cube[7], cube[8]);
            }
        }
        if (json.has("children")) {
            for (Map.Entry<String, JsonElement> child : json.getAsJsonObject("children")
                .entrySet()) {
                part.addChild(
                    build(
                        child.getKey(),
                        child.getValue()
                            .getAsJsonObject()));
            }
        }
        this.parts.put(name, part);
        return part;
    }

    private static float[] numbers(JsonArray array) {
        float[] numbers = new float[array.size()];
        for (int i = 0; i < numbers.length; i++) numbers[i] = array.get(i)
            .getAsFloat();
        return numbers;
    }

    public final AnimatedPart part(String name) {
        AnimatedPart part = this.parts.get(name);
        if (part == null) throw new IllegalArgumentException(name);
        return part;
    }

    protected static float getPartialTicks() {
        return partialTicks;
    }

    @Override
    public void setLivingAnimations(EntityLivingBase entity, float swing, float amount, float partial) {
        partialTicks = partial;
    }

    @Override
    public final void render(Entity entity, float swing, float amount, float age, float yaw, float pitch, float scale) {
        this.setRotationAngles(swing, amount, age, yaw, pitch, scale, entity);
        this.root.render(scale);
    }

    @Override
    public final void setRotationAngles(float swing, float amount, float age, float yaw, float pitch, float scale,
        Entity entity) {
        for (AnimatedPart part : this.parts.values()) part.reset();
        pose((EntityLivingBase) entity, swing, amount, age, yaw * RADIANS, pitch * RADIANS);
    }

    /**
     * {@code setupAnim} of 26.4.
     *
     * @param swing  its {@code walkAnimationPos}
     * @param amount its {@code walkAnimationSpeed}
     * @param age    the ticks of life, unless the renderer of 1.7.10 passes something else for this mob
     * @param yaw    of the head in radians, like {@code pitch}
     */
    protected abstract void pose(EntityLivingBase entity, float swing, float amount, float age, float yaw, float pitch);
}
