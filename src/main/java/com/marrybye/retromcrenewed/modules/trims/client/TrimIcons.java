package com.marrybye.retromcrenewed.modules.trims.client;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraftforge.client.event.TextureStitchEvent;

import com.marrybye.retromcrenewed.common.client.render.PaintedSprite;
import com.marrybye.retromcrenewed.modules.trims.ArmorTrim;
import com.marrybye.retromcrenewed.modules.trims.TrimMaterial;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.ReflectionHelper;

/** The trim on the icon of a piece of armour, one more pass of the item. */
public final class TrimIcons {

    private static final int ITEMS = 1;
    /** In the order of {@link ItemArmor#armorType}. */
    private static final String[] PIECES = { "helmet", "chestplate", "leggings", "boots" };
    private static final String EMPTY = "empty";

    private static final Method PASSES = ReflectionHelper
        .findMethod(Item.class, null, new String[] { "func_77623_v", "requiresMultipleRenderPasses" });

    private static final Map<String, IIcon> ICONS = new HashMap<>();

    /** A null piece is an empty picture for armour without a trim. */
    private static final class Sprite extends PaintedSprite {

        private final String piece;
        private final String palette;

        private Sprite(String name, String piece, String palette) {
            super(name, false);
            this.piece = piece;
            this.palette = palette;
        }

        @Override
        protected BufferedImage paint(IResourceManager manager) throws IOException {
            return this.piece == null ? new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB)
                : TrimTextures.paint(manager, "items/" + this.piece + "_trim", this.palette);
        }
    }

    @SubscribeEvent
    public void onStitch(TextureStitchEvent.Pre event) {
        if (event.map.getTextureType() != ITEMS) return;
        add(event.map, EMPTY, null, null);
        for (String piece : PIECES) {
            for (TrimMaterial material : TrimMaterial.values()) {
                String palette = TrimTextures.getPalette(material, false);
                add(event.map, piece + "_" + palette, piece, palette);
                if (!material.isMetal()) continue;
                palette = TrimTextures.getPalette(material, true);
                add(event.map, piece + "_" + palette, piece, palette);
            }
        }
    }

    private static void add(TextureMap map, String key, String piece, String palette) {
        String name = "retromcrenewed:trims/" + key;
        map.setTextureEntry(name, new Sprite(name, piece, palette));
        ICONS.put(key, map.getTextureExtry(name));
    }

    /** Whether the armour of a mod has the two passes of leather armour without being of leather. */
    public static boolean hasOwnPasses(Class<?> armor) {
        try {
            return armor.getMethod(PASSES.getName())
                .getDeclaringClass() != ItemArmor.class;
        } catch (NoSuchMethodException e) {
            return false;
        }
    }

    public static IIcon get(ItemStack stack) {
        ArmorTrim trim = ArmorTrim.of(stack);
        ItemArmor armor = (ItemArmor) stack.getItem();
        if (trim == null || armor.armorType < 0 || armor.armorType >= PIECES.length) return ICONS.get(EMPTY);
        String palette = TrimTextures.getPalette(trim.material, trim.material.isDarkerOn(armor.getArmorMaterial()));
        return ICONS.get(PIECES[armor.armorType] + "_" + palette);
    }
}
