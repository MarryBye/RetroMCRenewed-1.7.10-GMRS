package com.marrybye.retromcrenewed.modules.mobs;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;

import javax.imageio.ImageIO;

import net.minecraft.entity.monster.EntityCaveSpider;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.entity.monster.EntitySpider;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.util.ResourceLocation;

import org.junit.After;
import org.junit.Test;

import com.marrybye.retromcrenewed.modules.mobs.client.render.EntityTextures;
import com.marrybye.retromcrenewed.modules.mobs.entity.BiomeCreeper;
import com.marrybye.retromcrenewed.modules.mobs.entity.BiomeEnderman;
import com.marrybye.retromcrenewed.modules.mobs.entity.BiomeSpider;
import com.marrybye.retromcrenewed.modules.mobs.entity.BiomeZombie;
import com.marrybye.retromcrenewed.modules.mobs.entity.EntityLooks;

public class VanillaMobVariantsTest {

    @After
    public void cleanup() {
        EntityTextures.clear();
        MobsConfig.vanillaMobVariants = true;
    }

    @Test
    public void allFifteenVariantTexturesExistAndDiffer() throws IOException {
        String[] families = { "zombie/zombie_variant_", "zombie/zombie_baby_variant_", "spider/spider_variant_",
            "creeper/creeper_variant_", "enderman/enderman_variant_" };
        for (String prefix : families) {
            int[][] pixels = new int[3][];
            for (int v = 1; v <= 3; v++) {
                File file = new File("src/main/resources/assets/retromcrenewed/textures/entity/" + prefix + v + ".png");
                assertTrue("Missing mob variant texture: " + file.getPath(), file.isFile());
                BufferedImage img = ImageIO.read(file);
                assertNotNull("Unreadable PNG: " + file.getPath(), img);
                pixels[v - 1] = img.getRGB(0, 0, img.getWidth(), img.getHeight(), null, 0, img.getWidth());
            }
            assertFalse("Variants 1 and 2 must differ for " + prefix, Arrays.equals(pixels[0], pixels[1]));
            assertFalse("Variants 2 and 3 must differ for " + prefix, Arrays.equals(pixels[1], pixels[2]));
            assertFalse("Variants 1 and 3 must differ for " + prefix, Arrays.equals(pixels[0], pixels[2]));
        }
    }

    @Test
    public void onlyExactVanillaMobsGetVariantsAndBiomeMobsAreUnaffected() {
        EntityZombie vanillaZombie = new EntityZombie(null);
        assertTrue(EntityLooks.isVanillaVariant(vanillaZombie));

        EntityZombie villagerZombie = new EntityZombie(null);
        villagerZombie.setVillager(true);
        assertFalse("Villager zombies must keep villager texture", EntityLooks.isVanillaVariant(villagerZombie));

        assertTrue(EntityLooks.isVanillaVariant(new EntitySpider(null)));
        assertTrue(EntityLooks.isVanillaVariant(new EntityCreeper(null)));
        // EntityEnderman.<clinit> indexes Blocks without Bootstrap in headless JUnit, so check by class.
        assertTrue(EntityLooks.isVanillaVariantClass(EntityEnderman.class));

        // Subclasses and biome mobs must NEVER be treated as vanilla variants
        assertFalse(EntityLooks.isVanillaVariant(new EntityPigZombie(null)));
        assertFalse(EntityLooks.isVanillaVariant(new EntityCaveSpider(null)));
        assertFalse(EntityLooks.isVanillaVariant(new BiomeZombie.Husk(null)));
        assertFalse(EntityLooks.isVanillaVariant(new BiomeSpider.Dune(null)));
        assertFalse(EntityLooks.isVanillaVariant(new BiomeCreeper.Sand(null)));
        assertFalse(EntityLooks.isVanillaVariantClass(BiomeEnderman.Sand.class));
    }

    @Test
    public void entityTexturesSwapsVanillaMobsByLookAndRespectsConfig() {
        EntityZombie zombie = new EntityZombie(null);
        ResourceLocation vanilla = new ResourceLocation("textures/entity/zombie/zombie.png");

        // Look 0 -> vanilla
        assertEquals(vanilla, EntityTextures.replace(zombie, vanilla));

        // Looks 1..3 -> our three Jappa variants
        for (int look = 1; look <= 3; look++) {
            EntityTextures.receive(zombie.getEntityId(), look);
            ResourceLocation swapped = EntityTextures.replace(zombie, vanilla);
            assertNotEquals(vanilla, swapped);
            assertEquals("retromcrenewed:textures/entity/zombie/zombie_variant_" + look + ".png", swapped.toString());
        }

        // Config off -> vanilla
        MobsConfig.vanillaMobVariants = false;
        assertEquals(vanilla, EntityTextures.replace(zombie, vanilla));

        // Biome mob with same look id -> never touched by vanilla mob variant table
        MobsConfig.vanillaMobVariants = true;
        BiomeZombie.Husk husk = new BiomeZombie.Husk(null);
        EntityTextures.receive(husk.getEntityId(), 2);
        assertEquals(vanilla, EntityTextures.replace(husk, vanilla));
    }
}
