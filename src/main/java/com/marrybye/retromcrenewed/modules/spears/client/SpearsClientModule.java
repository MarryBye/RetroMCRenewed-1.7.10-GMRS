package com.marrybye.retromcrenewed.modules.spears.client;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.MinecraftForgeClient;

import com.marrybye.retromcrenewed.api.combat.ICombatPlayer;
import com.marrybye.retromcrenewed.common.client.animation.BipedAnimations;
import com.marrybye.retromcrenewed.common.entity.Offhand;
import com.marrybye.retromcrenewed.common.ui.config.MbUiRegistry;
import com.marrybye.retromcrenewed.common.ui.config.OptionGroup;
import com.marrybye.retromcrenewed.common.ui.config.OptionScreen;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcons;
import com.marrybye.retromcrenewed.modules.spears.ItemSpear;
import com.marrybye.retromcrenewed.modules.spears.Lunge;
import com.marrybye.retromcrenewed.modules.spears.SpearsConfig;
import com.marrybye.retromcrenewed.modules.spears.SpearsModule;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

public class SpearsClientModule extends SpearsModule {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        MbUiRegistry.register(OptionGroup.EQUIPMENT, new OptionScreen(SpearsConfig.FILE, UiIcons.DIAMOND_SWORD));
    }

    @Override
    public void init(FMLInitializationEvent event) {
        super.init(event);
        SpearRenderer renderer = new SpearRenderer();
        FMLCommonHandler.instance()
            .bus()
            .register(renderer);
        for (ItemSpear spear : new ItemSpear[] { wooden, stone, copper, iron, golden, diamond, netherite })
            MinecraftForgeClient.registerItemRenderer(spear, renderer);
        BipedAnimations.register(BipedAnimations.Order.HOLD_ITEM, new SpearAnimation());
    }

    @Override
    public void onLeftClick(EntityPlayer player) {
        ItemStack stack = player.getHeldItem();
        if (player.isUsingItem() || !(player instanceof ICombatPlayer combat) || combat.getCooledAttackStrength(0) < 1)
            return;
        this.sendStab();
        player.swingItem();
        combat.resetAttackCooldown();
        Lunge.pull(player, stack);
    }

    @Override
    public void onSpearEvent(int entityId, int event) {
        Entity entity = Minecraft.getMinecraft().theWorld == null ? null
            : Minecraft.getMinecraft().theWorld.getEntityByID(entityId);
        if (!(entity instanceof EntityLivingBase living)) return;
        if (event != HIT) {
            SpearUse.set(entity, event == START);
            return;
        }
        if (!SpearUse.hit(entity)) return;
        ItemStack used = entity instanceof EntityPlayer player ? Offhand.getUsedItem(player) : living.getHeldItem();
        ItemSpear spear = ItemSpear.of(used);
        if (spear != null)
            entity.worldObj.playSound(entity.posX, entity.posY, entity.posZ, spear.getSound("hit"), 1, 1, false);
    }
}
