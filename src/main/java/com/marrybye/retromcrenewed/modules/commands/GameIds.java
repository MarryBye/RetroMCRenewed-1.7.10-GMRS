package com.marrybye.retromcrenewed.modules.commands;

import java.lang.reflect.Modifier;
import java.util.Map;
import java.util.TreeMap;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.world.biome.BiomeGenBase;

import com.marrybye.retromcrenewed.common.registry.IdTable;

/** Modern names of the entities, effects, enchantments and biomes of 1.7.10 and of mods. */
public final class GameIds {

    public static final String PLAYER = "minecraft:player";

    private static final String[] ENTITIES = { "XPOrb", "experience_orb", "ThrownEnderpearl", "ender_pearl",
        "EyeOfEnderSignal", "eye_of_ender", "ThrownPotion", "potion", "ThrownExpBottle", "experience_bottle",
        "PrimedTnt", "tnt", "FallingSand", "falling_block", "FireworksRocketEntity", "firework_rocket",
        "MinecartRideable", "minecart", "MinecartChest", "chest_minecart", "MinecartFurnace", "furnace_minecart",
        "MinecartTNT", "tnt_minecart", "MinecartHopper", "hopper_minecart", "MinecartSpawner", "spawner_minecart",
        "MinecartCommandBlock", "command_block_minecart", "PigZombie", "zombified_piglin", "LavaSlime", "magma_cube",
        "WitherBoss", "wither", "MushroomCow", "mooshroom", "SnowMan", "snow_golem", "Ozelot", "ocelot",
        "VillagerGolem", "iron_golem", "EntityHorse", "horse", "EnderCrystal", "end_crystal" };

    private static final String[] EFFECTS = { "moveSpeed", "speed", "moveSlowdown", "slowness", "digSpeed", "haste",
        "digSlowDown", "mining_fatigue", "damageBoost", "strength", "heal", "instant_health", "harm", "instant_damage",
        "jump", "jump_boost", "confusion", "nausea" };

    private static final String[] ENCHANTMENTS = { "0", "protection", "1", "fire_protection", "2", "feather_falling",
        "3", "blast_protection", "4", "projectile_protection", "5", "respiration", "6", "aqua_affinity", "7", "thorns",
        "16", "sharpness", "17", "smite", "18", "bane_of_arthropods", "19", "knockback", "20", "fire_aspect", "21",
        "looting", "32", "efficiency", "33", "silk_touch", "34", "unbreaking", "35", "fortune", "48", "power", "49",
        "punch", "50", "flame", "51", "infinity", "61", "luck_of_the_sea", "62", "lure" };

    private static IdTable<Class<?>> entities;
    private static IdTable<Potion> effects;
    private static IdTable<Enchantment> enchantments;
    private static IdTable<BiomeGenBase> biomes;

    private GameIds() {}

    private static String find(String[] table, String key) {
        for (int i = 0; i < table.length; i += 2) if (table[i].equals(key)) return "minecraft:" + table[i + 1];
        return null;
    }

    /** Everything that can be summoned. */
    public static IdTable<Class<?>> entities() {
        if (entities == null) {
            entities = new IdTable<>();
            Map<String, Class<?>> oldNames = new TreeMap<>();
            for (Object entry : new TreeMap<>(EntityList.stringToClassMapping).entrySet()) {
                String name = (String) ((Map.Entry<?, ?>) entry).getKey();
                Class<?> type = (Class<?>) ((Map.Entry<?, ?>) entry).getValue();
                if (Modifier.isAbstract(type.getModifiers())) continue;
                // Names of old worlds lead to the same class; they are understood, but not suggested.
                Object ownName = EntityList.classToStringMapping.get(type);
                if (ownName != null && !ownName.equals(name)) {
                    oldNames.put(name, type);
                    continue;
                }
                String id = find(ENTITIES, name);
                // Mods register "modid.Name".
                int dot = name.indexOf('.');
                if (id == null && dot > 0) id = name.substring(0, dot) + ':' + name.substring(dot + 1);
                if (id == null) id = "minecraft:" + IdTable.snakeCase(name);
                entities.add(id, type, name);
            }
            oldNames.forEach(entities::addOldName);
            entities.add("minecraft:lightning_bolt", EntityLightningBolt.class, "LightningBolt");
        }
        return entities;
    }

    public static String entity(Entity entity) {
        if (entity instanceof EntityPlayer) return PLAYER;
        String id = entities().id(entity.getClass());
        return id != null ? id
            : IdTable.snakeCase(
                entity.getClass()
                    .getSimpleName());
    }

    public static IdTable<Potion> effects() {
        if (effects == null) {
            effects = new IdTable<>();
            for (Potion potion : Potion.potionTypes) {
                if (potion == null) continue;
                String name = potion.getName()
                    .replaceFirst("^potion\\.", "");
                String id = find(EFFECTS, name);
                boolean vanilla = potion.getClass()
                    .getName()
                    .startsWith("net.minecraft.");
                if (id == null) id = (vanilla ? "minecraft:" : "") + IdTable.snakeCase(name);
                effects.add(id, potion, name, String.valueOf(potion.id));
            }
        }
        return effects;
    }

    public static IdTable<Enchantment> enchantments() {
        if (enchantments == null) {
            enchantments = new IdTable<>();
            for (Enchantment enchantment : Enchantment.enchantmentsList) {
                if (enchantment == null) continue;
                String number = String.valueOf(enchantment.effectId);
                String name = enchantment.getName()
                    .replaceFirst("^enchantment\\.", "");
                boolean vanilla = enchantment.getClass()
                    .getName()
                    .startsWith("net.minecraft.");
                String id = vanilla ? find(ENCHANTMENTS, number) : null;
                enchantments.add(id != null ? id : IdTable.snakeCase(name), enchantment, name, number);
            }
        }
        return enchantments;
    }

    public static IdTable<BiomeGenBase> biomes() {
        if (biomes == null) {
            biomes = new IdTable<>();
            for (BiomeGenBase biome : BiomeGenBase.getBiomeGenArray()) {
                if (biome == null || biome.biomeName == null) continue;
                boolean vanilla = biome.getClass()
                    .getName()
                    .startsWith("net.minecraft.");
                biomes.add(
                    (vanilla ? "minecraft:" : "") + IdTable.snakeCase(biome.biomeName),
                    biome,
                    biome.biomeName,
                    String.valueOf(biome.biomeID));
            }
        }
        return biomes;
    }
}
