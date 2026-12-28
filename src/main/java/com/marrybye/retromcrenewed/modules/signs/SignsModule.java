package com.marrybye.retromcrenewed.modules.signs;

import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import com.marrybye.retromcrenewed.common.block.ModernBlocks;
import com.marrybye.retromcrenewed.common.item.ModernItems;
import com.marrybye.retromcrenewed.common.shape.Shape;
import com.marrybye.retromcrenewed.common.shape.ShapeMaterial;
import com.marrybye.retromcrenewed.common.shape.ShapeMaterials;
import com.marrybye.retromcrenewed.common.sign.SignKind;
import com.marrybye.retromcrenewed.core.Module;

import cpw.mods.fml.common.event.FMLLoadCompleteEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.registry.GameRegistry;

/** Signs of 26.4: text on both sides that can be changed later, dyes, wax, and hanging signs. */
public class SignsModule extends Module {

    /** How the trunk without bark ends, by the kind of plant. */
    private static final String[] TRUNKS = { "_log", "_stem", "_block" };

    private static SignsModule instance;

    public SignsModule() {
        super("signs");
        instance = this;
    }

    public static SignsModule get() {
        return instance;
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        SignsConfig.FILE.load(event.getModConfigurationDirectory());
        ModernBlocks.addShape(ShapeMaterials.add("oak", Blocks.planks, 0), Shape.HANGING_SIGN);
        SignsNetwork.init();
    }

    @Override
    public void loadComplete(FMLLoadCompleteEvent event) {
        // The woods of other mods are only known now.
        ItemStack chain = ModernItems.find("iron_chain", 1);
        if (chain == null) return;
        for (ShapeMaterial material : ShapeMaterials.getAll()) {
            if (!material.has(Shape.HANGING_SIGN)) continue;
            ItemStack trunk = findTrunk(material.name);
            // Nobody knows the stripped trunks of other mods. A trunk is four planks, so these give less.
            ItemStack wood = trunk != null ? trunk : material.getFull(1);
            GameRegistry.addRecipe(
                ShapeMaterials.follow(material.getStack(Shape.HANGING_SIGN, trunk != null ? 6 : 2), material),
                "X X",
                "###",
                "###",
                'X',
                chain,
                '#',
                wood);
        }
    }

    private static ItemStack findTrunk(String wood) {
        for (String ending : TRUNKS) {
            String name = "stripped_" + wood + ending;
            ItemStack trunk = ModernBlocks.isOwn(name) ? ModernBlocks.getStack(name, 1) : ModernItems.find(name, 1);
            if (trunk != null) return trunk;
        }
        return null;
    }

    /** The server lets the player edit a side of a sign, which the client perhaps does not know yet. */
    public void openScreen(int x, int y, int z, SignKind kind, int side, NBTTagCompound tag) {}
}
