package com.marrybye.retromcrenewed.common.shape;

import net.minecraft.nbt.NBTTagCompound;

/** The material of a tile entity. Keeps the name of a material whose mod is missing. */
final class MaterialTag {

    static final String KEY = "Material";

    private ShapeMaterial material = ShapeMaterials.getDefault();
    private String missing;

    ShapeMaterial get() {
        return this.material;
    }

    void set(ShapeMaterial material) {
        this.material = material;
        this.missing = null;
    }

    void read(NBTTagCompound tag) {
        String id = tag.getString(KEY);
        ShapeMaterial found = ShapeMaterials.byId(id);
        this.material = found != null ? found : ShapeMaterials.getDefault();
        this.missing = found != null || id.isEmpty() ? null : id;
    }

    void write(NBTTagCompound tag) {
        tag.setString(KEY, this.missing != null ? this.missing : this.material.getId());
    }
}
