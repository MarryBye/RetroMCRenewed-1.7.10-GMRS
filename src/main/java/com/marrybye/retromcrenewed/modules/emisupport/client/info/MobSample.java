package com.marrybye.retromcrenewed.modules.emisupport.client.info;

import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.monster.EntityMagmaCube;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import org.apache.logging.log4j.LogManager;

import com.marrybye.retromcrenewed.api.info.MobKinds;

/** One kind of mob that is in the game, of which new ones can be made. */
public final class MobSample {

    private final String entity;
    private final MobKinds.Kind kind;

    private MobSample(String entity, MobKinds.Kind kind) {
        this.entity = entity;
        this.kind = kind;
    }

    /** All mobs, always in the same order. */
    public static List<MobSample> getAll() {
        Map<String, Class<?>> types = new TreeMap<>();
        for (Object entry : EntityList.stringToClassMapping.entrySet()) {
            Map.Entry<?, ?> named = (Map.Entry<?, ?>) entry;
            Class<?> type = (Class<?>) named.getValue();
            boolean isMade = !Modifier.isAbstract(type.getModifiers()) && type != EntityLiving.class;
            // A mob that took the place of another one has the same name, one with two names only counts once.
            if (isMade && EntityLiving.class.isAssignableFrom(type)
                && named.getKey()
                    .equals(EntityList.classToStringMapping.get(type)))
                types.put((String) named.getKey(), type);
        }
        List<MobSample> samples = new ArrayList<>();
        types.forEach((name, type) -> {
            if (!MobKinds.isRandom(type)) samples.add(new MobSample(name, null));
            for (MobKinds.Kind kind : MobKinds.getAll())
                if (kind.getMob() == type) samples.add(new MobSample(name, kind));
        });
        return samples;
    }

    /** Whether it only differs from another sample by what was done to it. */
    public boolean isKind() {
        return this.kind != null;
    }

    public String getId() {
        return this.kind == null ? this.entity : this.entity + "/" + this.kind.getName();
    }

    /** Null if it cannot be made. */
    public EntityLiving create(World world) {
        try {
            Entity made = EntityList.createEntityByName(this.entity, world);
            if (!(made instanceof EntityLiving mob)) return null;
            // They begin with a random size, and most of the sizes drop nothing.
            if (mob instanceof EntitySlime) setSize(mob, mob instanceof EntityMagmaCube ? 1 : 0);
            if (this.kind != null) this.kind.apply(mob);
            return mob;
        } catch (RuntimeException | LinkageError e) {
            LogManager.getLogger("RetroMC Renewed")
                .debug("No information about {}", this.entity, e);
            return null;
        }
    }

    private static void setSize(EntityLiving slime, int size) {
        NBTTagCompound tag = new NBTTagCompound();
        slime.writeEntityToNBT(tag);
        tag.setInteger("Size", size);
        slime.readEntityFromNBT(tag);
    }

    public String getName() {
        EntityLiving mob = this.create(MobLoot.getWorld());
        return mob == null ? this.entity : this.getName(mob);
    }

    public String getName(EntityLiving mob) {
        return this.kind == null || this.kind.getNameKey() == null ? mob.getCommandSenderName()
            : StatCollector.translateToLocal(this.kind.getNameKey());
    }

    /** The spawn egg, or null. */
    public static ItemStack getEgg(EntityLiving mob) {
        try {
            ItemStack egg = mob.getPickedResult(null);
            return egg == null || egg.getItem() == null ? null : egg;
        } catch (RuntimeException e) {
            return null;
        }
    }
}
