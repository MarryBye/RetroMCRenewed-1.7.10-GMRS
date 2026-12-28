package com.marrybye.retromcrenewed.api.info;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

import net.minecraft.entity.EntityLivingBase;

/** Mobs that share one class but not their drops, such as skeletons and wither skeletons. */
public final class MobKinds {

    /** One of these mobs. */
    public static final class Kind {

        private final Class<? extends EntityLivingBase> mob;
        private final String name;
        private final String nameKey;
        private final Consumer<EntityLivingBase> change;

        private Kind(Class<? extends EntityLivingBase> mob, String name, String nameKey,
            Consumer<EntityLivingBase> change) {
            this.mob = mob;
            this.name = name;
            this.nameKey = nameKey;
            this.change = change;
        }

        public Class<? extends EntityLivingBase> getMob() {
            return this.mob;
        }

        public String getName() {
            return this.name;
        }

        /** Null if the mob knows its name by itself. */
        public String getNameKey() {
            return this.nameKey;
        }

        /** Makes a new mob of the class one of this kind. */
        public void apply(EntityLivingBase mob) {
            this.change.accept(mob);
        }
    }

    private static final List<Kind> KINDS = new ArrayList<>();

    private static final Set<Class<?>> WITHOUT_BASE = new HashSet<>();

    private MobKinds() {}

    /**
     * What the constructor of the class makes is a kind of its own and does not have to be added.
     *
     * @param name    unique for this class, for ids
     * @param nameKey key of the name in the language files, or null if the mob says it itself
     * @param change  makes a new mob one of this kind
     */
    public static void add(Class<? extends EntityLivingBase> mob, String name, String nameKey,
        Consumer<EntityLivingBase> change) {
        KINDS.add(new Kind(mob, name, nameKey, change));
    }

    /** New mobs of this class are of a random kind, so only the kinds that were added count. */
    public static void setRandom(Class<? extends EntityLivingBase> mob) {
        WITHOUT_BASE.add(mob);
    }

    public static boolean isRandom(Class<?> mob) {
        return WITHOUT_BASE.contains(mob);
    }

    public static List<Kind> getAll() {
        return new ArrayList<>(KINDS);
    }
}
