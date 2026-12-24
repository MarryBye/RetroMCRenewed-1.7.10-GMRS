package com.marrybye.retromcrenewed.modules.workstations.block;

import net.minecraft.client.renderer.texture.IIconRegister;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class BlockBlastFurnace extends BlockFurnaceMachine {

    public BlockBlastFurnace() {
        super(FurnaceKind.BLAST_FURNACE, "blast_furnace");
        this.setBlockName("retromcrenewed.blast_furnace");
    }

    @SideOnly(Side.CLIENT)
    @Override
    protected void registerIconsInternal(IIconRegister register) {
        this.frontIcon = register.registerIcon("retromcrenewed:blast_furnace_front");
        this.frontOnIcon = register.registerIcon("retromcrenewed:blast_furnace_front_on");
        this.sideIcon = register.registerIcon("retromcrenewed:blast_furnace_side");
        this.topIcon = register.registerIcon("retromcrenewed:blast_furnace_top");
        this.bottomIcon = register.registerIcon("retromcrenewed:blast_furnace_top");
    }
}
