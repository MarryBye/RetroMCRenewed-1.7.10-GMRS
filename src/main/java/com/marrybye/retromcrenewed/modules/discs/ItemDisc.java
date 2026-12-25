package com.marrybye.retromcrenewed.modules.discs;

import net.minecraft.item.ItemRecord;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** A music disc of a newer version. */
public class ItemDisc extends ItemRecord {

    /** What a comparator beside the jukebox gets. */
    public final int signal;

    ItemDisc(String song, int signal) {
        super(song);
        this.signal = signal;
        this.setUnlocalizedName("record");
        this.setTextureName("retromcrenewed:music_disc_" + song);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public String getRecordNameLocal() {
        return StatCollector.translateToLocal("jukebox_song.retromcrenewed." + this.recordName);
    }

    @Override
    public ResourceLocation getRecordResource(String name) {
        return new ResourceLocation("retromcrenewed", "music_disc." + this.recordName);
    }
}
