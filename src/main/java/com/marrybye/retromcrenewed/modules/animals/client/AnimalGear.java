package com.marrybye.retromcrenewed.modules.animals.client;

import java.util.function.Function;

import net.minecraft.client.renderer.entity.RenderHorse;
import net.minecraft.client.renderer.entity.RenderWolf;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.client.model.PartModel;
import com.marrybye.retromcrenewed.common.client.render.layer.TextureLayer;
import com.marrybye.retromcrenewed.common.client.render.layer.TextureLayers;
import com.marrybye.retromcrenewed.common.client.render.look.MobLooks;
import com.marrybye.retromcrenewed.common.mount.MountChest;
import com.marrybye.retromcrenewed.common.util.DyeColors;
import com.marrybye.retromcrenewed.modules.animals.AnimalItems;
import com.marrybye.retromcrenewed.modules.animals.WolfArmor;
import com.marrybye.retromcrenewed.modules.animals.entity.EntityCamel;
import com.marrybye.retromcrenewed.modules.animals.entity.IBaggedHorse;
import com.marrybye.retromcrenewed.modules.animals.item.ItemWolfArmor;

/** What horses, camels and wolves wear. */
final class AnimalGear {

    private static final ResourceLocation[] CRACKS = { null, texture("wolf/wolf_armor_crackiness_low"),
        texture("wolf/wolf_armor_crackiness_medium"), texture("wolf/wolf_armor_crackiness_high") };

    private AnimalGear() {}

    static void register() {
        MobLooks.addLayers(
            RenderHorse.class,
            createBags(new EquineBags(), (EntityHorse horse) -> getBags(((IBaggedHorse) horse).animals$getBags())));
        MobLooks.addLayers(
            RenderCamel.class,
            createBags(new CamelModel("camel_saddlebags"), (EntityCamel camel) -> getBags(camel.getMountChest())));
        MobLooks.addLayers(RenderWolf.class, createArmor());
    }

    private static ResourceLocation texture(String name) {
        return new ResourceLocation(RetroMCRenewed.MODID, "textures/entity/" + name + ".png");
    }

    /** Null if the animal carries none, or a chest from before there were bags. */
    private static ItemStack getBags(MountChest chest) {
        ItemStack bags = chest == null ? null : chest.getChest();
        return bags != null && bags.getItem() == AnimalItems.saddlebags ? bags : null;
    }

    private static <E extends EntityLivingBase> TextureLayers<E> createBags(PartModel model,
        Function<E, ItemStack> bags) {
        return new TextureLayers<E>().add(
            TextureLayer.<E>of(texture("equipment/saddlebags"))
                .model(model)
                .when(animal -> !animal.isChild() && bags.apply(animal) != null))
            .add(
                TextureLayer.<E>of(texture("equipment/saddlebags_cloth"))
                    .model(model)
                    .when(animal -> !animal.isChild() && bags.apply(animal) != null)
                    .tint(
                        animal -> DyeColors.getTint(
                            bags.apply(animal)
                                .getItemDamage()))
                    .blended());
    }

    private static ItemStack getArmor(EntityWolf wolf) {
        return wolf.isChild() ? null : WolfArmor.get(wolf);
    }

    /** WolfArmorLayer: the armor, its dyed parts and the cracks. */
    private static TextureLayers<EntityWolf> createArmor() {
        WolfArmorModel model = new WolfArmorModel();
        return new TextureLayers<EntityWolf>()
            .add(
                TextureLayer.<EntityWolf>of(texture("equipment/wolf_body/armadillo_scute"))
                    .model(model)
                    .when(wolf -> getArmor(wolf) != null)
                    .glint(wolf -> getArmor(wolf).isItemEnchanted()))
            .add(
                TextureLayer.<EntityWolf>of(texture("equipment/wolf_body/armadillo_scute_overlay"))
                    .model(model)
                    .when(wolf -> getArmor(wolf) != null && ItemWolfArmor.getColor(getArmor(wolf)) >= 0)
                    .tint(wolf -> ItemWolfArmor.getColor(getArmor(wolf)))
                    .blended())
            .add(
                TextureLayer.<EntityWolf>of(wolf -> CRACKS[WolfArmor.getCracks(getArmor(wolf))])
                    .model(model)
                    .when(wolf -> getArmor(wolf) != null)
                    .blended());
    }
}
