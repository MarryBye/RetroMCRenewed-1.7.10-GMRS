package com.marrybye.retromcrenewed.bridges.mods;

import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.bridges.IBridge;
import com.marrybye.retromcrenewed.modules.ocean.OceanConfig;
import com.marrybye.retromcrenewed.modules.ocean.OceanModule;

/** Crystals of Applied Energistics 2 grow at the bottom of water, so they do not float. */
public final class AppliedEnergisticsBridge implements IBridge {

    @Override
    public void connect() {
        try {
            Class<?> crystal = Class.forName("appeng.api.implementations.items.IGrowableCrystal");
            OceanModule.setSinking(item -> {
                ItemStack stack = item.getEntityItem();
                return OceanConfig.ae2Integration && stack != null && crystal.isInstance(stack.getItem());
            });
        } catch (ClassNotFoundException e) {
            OceanModule.LOG.warn("Applied Energistics 2 has changed, its crystals float", e);
        }
    }
}
