package com.marrybye.retromcrenewed.modules.workstations.block;

import net.minecraft.client.renderer.texture.IIconRegister;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class BlockSmoker extends BlockFurnaceMachine {

    public BlockSmoker() {
        super(FurnaceKind.SMOKER, "smoker");
        this.setBlockName("retromcrenewed.smoker");
    }

    @SideOnly(Side.CLIENT)
    @Override
    protected void registerIconsInternal(IIconRegister register) {
        this.frontIcon = register.registerIcon("retromcrenewed:smoker_front");
        this.frontOnIcon = register.registerIcon("retromcrenewed:smoker_front_on");
        this.sideIcon = register.registerIcon("retromcrenewed:smoker_side");
        this.topIcon = register.registerIcon("retromcrenewed:smoker_top");
        this.bottomIcon = register.registerIcon("retromcrenewed:smoker_bottom");
    }
}
