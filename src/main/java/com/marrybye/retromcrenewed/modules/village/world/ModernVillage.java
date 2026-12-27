package com.marrybye.retromcrenewed.modules.village.world;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagIntArray;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.structure.MapGenStructureIO;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureComponent;
import net.minecraft.world.gen.structure.StructureStart;
import net.minecraftforge.common.BiomeManager;

import com.marrybye.retromcrenewed.api.village.VillageStyle;
import com.marrybye.retromcrenewed.api.village.VillagerBiomeType;
import com.marrybye.retromcrenewed.common.world.structure.GroundPad;
import com.marrybye.retromcrenewed.common.world.structure.VillageGround;
import com.marrybye.retromcrenewed.modules.village.VillageConfig;

/** Village of 26.4 in the place of a village of 1.7.10. Must keep its public empty constructor for loading. */
public class ModernVillage extends StructureStart {

    private static final String NAME = "VTB_Village";
    private static final int INT_ARRAY = 11;
    /**
     * Not in 26.4: houses do not stand above each other here, so slopes leave room for fewer of them, and some
     * villages would have no work at all. Those are planned again.
     */
    private static final int MIN_WORKPLACES = 4;
    private static final int MAX_LAYOUTS = 6;

    private final List<GroundPad> pads = new ArrayList<GroundPad>();

    public ModernVillage() {}

    @SuppressWarnings("unchecked")
    public ModernVillage(World world, Random random, int chunkX, int chunkZ) {
        super(chunkX, chunkZ);
        int x = chunkX << 4;
        int z = chunkZ << 4;
        VillageStyle style = getStyle(world, x + 8, z + 8);
        VillageLayout layout = new VillageLayout(world, random, x, z, style);
        for (int i = 1; i < MAX_LAYOUTS && layout.getWorkplaces() < MIN_WORKPLACES; ++i) {
            VillageLayout other = new VillageLayout(world, random, x, z, style);
            if (other.getWorkplaces() > layout.getWorkplaces()) {
                layout = other;
            }
        }
        this.components.addAll(layout.getComponents());
        this.pads.addAll(layout.getPads());
        this.updateBoundingBox();
        // The slopes around the outermost houses.
        this.boundingBox.minX -= VillageGround.SLOPE;
        this.boundingBox.minZ -= VillageGround.SLOPE;
        this.boundingBox.maxX += VillageGround.SLOPE;
        this.boundingBox.maxZ += VillageGround.SLOPE;
    }

    public static void init() {
        MapGenStructureIO.registerStructure(ModernVillage.class, NAME);
        MapGenStructureIO.func_143031_a(VillagePiece.class, "VTB_VillagePiece");
        if (VillageConfig.enableModernVillages) {
            BiomeManager.addVillageBiome(BiomeGenBase.taiga, true);
            BiomeManager.addVillageBiome(BiomeGenBase.icePlains, true);
        }
    }

    private static VillageStyle getStyle(World world, int x, int z) {
        switch (VillagerBiomeType.fromBiome(
            world.getWorldChunkManager()
                .getBiomeGenAt(x, z))) {
            case DESERT:
                return VillageStyle.DESERT;
            case SAVANNA:
                return VillageStyle.SAVANNA;
            case SNOW:
                return VillageStyle.SNOWY;
            case TAIGA:
                return VillageStyle.TAIGA;
            default:
                return VillageStyle.PLAINS;
        }
    }

    @Override
    public void generateStructure(World world, Random random, StructureBoundingBox area) {
        VillageGround ground = new VillageGround(world, area, this.pads);
        for (Object value : this.components) {
            StructureComponent component = (StructureComponent) value;
            if (!component.getBoundingBox()
                .intersectsWith(area)) {
                continue;
            }
            if (component instanceof VillagePiece) {
                ((VillagePiece) component).place(world, random, area, ground);
            } else {
                component.addComponentParts(world, random, area);
            }
        }
    }

    @Override
    public void func_143022_a(NBTTagCompound tag) {
        super.func_143022_a(tag);
        NBTTagList list = new NBTTagList();
        for (GroundPad pad : this.pads) {
            list.appendTag(new NBTTagIntArray(pad.save()));
        }
        tag.setTag("Pads", list);
    }

    @Override
    public void func_143017_b(NBTTagCompound tag) {
        super.func_143017_b(tag);
        NBTTagList list = tag.getTagList("Pads", INT_ARRAY);
        for (int i = 0; i < list.tagCount(); ++i) {
            this.pads.add(new GroundPad(list.func_150306_c(i)));
        }
    }
}
