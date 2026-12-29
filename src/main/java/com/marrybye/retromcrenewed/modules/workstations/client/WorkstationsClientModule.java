package com.marrybye.retromcrenewed.modules.workstations.client;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiRepair;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.MinecraftForgeClient;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.common.MinecraftForge;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.client.render.GlowRenderer;
import com.marrybye.retromcrenewed.common.ui.config.MbUiRegistry;
import com.marrybye.retromcrenewed.common.ui.config.OptionGroup;
import com.marrybye.retromcrenewed.common.ui.config.OptionScreen;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcons;
import com.marrybye.retromcrenewed.modules.workstations.WorkstationBlocks;
import com.marrybye.retromcrenewed.modules.workstations.WorkstationGuis;
import com.marrybye.retromcrenewed.modules.workstations.WorkstationsConfig;
import com.marrybye.retromcrenewed.modules.workstations.WorkstationsModule;
import com.marrybye.retromcrenewed.modules.workstations.anvil.IAnvil;
import com.marrybye.retromcrenewed.modules.workstations.block.BlockBell;
import com.marrybye.retromcrenewed.modules.workstations.block.BlockComposter;
import com.marrybye.retromcrenewed.modules.workstations.block.BlockStonecutter;
import com.marrybye.retromcrenewed.modules.workstations.block.TileEntityBarrel;
import com.marrybye.retromcrenewed.modules.workstations.block.TileEntityBell;
import com.marrybye.retromcrenewed.modules.workstations.block.TileEntityGrindstone;
import com.marrybye.retromcrenewed.modules.workstations.block.TileEntityLectern;
import com.marrybye.retromcrenewed.modules.workstations.block.TileEntityMachineFurnace;
import com.marrybye.retromcrenewed.modules.workstations.client.gui.GuiAnvil;
import com.marrybye.retromcrenewed.modules.workstations.client.gui.GuiBarrel;
import com.marrybye.retromcrenewed.modules.workstations.client.gui.GuiEnchantingTable;
import com.marrybye.retromcrenewed.modules.workstations.client.gui.GuiFletchingTable;
import com.marrybye.retromcrenewed.modules.workstations.client.gui.GuiGrindstone;
import com.marrybye.retromcrenewed.modules.workstations.client.gui.GuiLoom;
import com.marrybye.retromcrenewed.modules.workstations.client.gui.GuiMachineFurnace;
import com.marrybye.retromcrenewed.modules.workstations.client.gui.GuiPocketWorkbench;
import com.marrybye.retromcrenewed.modules.workstations.client.gui.GuiSmithingTable;
import com.marrybye.retromcrenewed.modules.workstations.client.gui.GuiStationContainer;
import com.marrybye.retromcrenewed.modules.workstations.client.gui.GuiStonecutter;
import com.marrybye.retromcrenewed.modules.workstations.client.render.BellBlockRenderer;
import com.marrybye.retromcrenewed.modules.workstations.client.render.ComposterBlockRenderer;
import com.marrybye.retromcrenewed.modules.workstations.client.render.ItemRenderComposter;
import com.marrybye.retromcrenewed.modules.workstations.client.render.ItemRenderGrindstone;
import com.marrybye.retromcrenewed.modules.workstations.client.render.ItemRenderLectern;
import com.marrybye.retromcrenewed.modules.workstations.client.render.ItemRenderRepairKit;
import com.marrybye.retromcrenewed.modules.workstations.client.render.ItemRenderStonecutter;
import com.marrybye.retromcrenewed.modules.workstations.client.render.StonecutterBlockRenderer;
import com.marrybye.retromcrenewed.modules.workstations.client.render.TileEntityBellRenderer;
import com.marrybye.retromcrenewed.modules.workstations.client.render.TileEntityGrindstoneRenderer;
import com.marrybye.retromcrenewed.modules.workstations.client.render.TileEntityLecternRenderer;
import com.marrybye.retromcrenewed.modules.workstations.container.ContainerCartographyTable;
import com.marrybye.retromcrenewed.modules.workstations.container.ContainerEnchantingTable;
import com.marrybye.retromcrenewed.modules.workstations.container.ContainerFletchingTable;
import com.marrybye.retromcrenewed.modules.workstations.container.ContainerSmithingTable;
import com.marrybye.retromcrenewed.modules.workstations.container.ContainerStonecutter;
import com.marrybye.retromcrenewed.modules.workstations.network.PacketGlow;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

public class WorkstationsClientModule extends WorkstationsModule {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        MinecraftForge.EVENT_BUS.register(this);
        MbUiRegistry.register(OptionGroup.BLOCKS, new OptionScreen(WorkstationsConfig.FILE, UiIcons.CRAFTING_TABLE));
    }

    @Override
    public void init(FMLInitializationEvent event) {
        super.init(event);
        GlowRenderer.INSTANCE.init();
        MinecraftForgeClient.registerItemRenderer(repairKit, new ItemRenderRepairKit());
        if (WorkstationBlocks.lectern != null) {
            TileEntityLecternRenderer renderer = new TileEntityLecternRenderer();
            ClientRegistry.bindTileEntitySpecialRenderer(TileEntityLectern.class, renderer);
            registerItem(WorkstationBlocks.lectern, new ItemRenderLectern(renderer));
        }
        if (WorkstationBlocks.grindstone != null) {
            TileEntityGrindstoneRenderer renderer = new TileEntityGrindstoneRenderer();
            ClientRegistry.bindTileEntitySpecialRenderer(TileEntityGrindstone.class, renderer);
            registerItem(WorkstationBlocks.grindstone, new ItemRenderGrindstone(renderer));
        }
        if (WorkstationBlocks.bell != null) {
            BlockBell.renderId = RenderingRegistry.getNextAvailableRenderId();
            RenderingRegistry.registerBlockHandler(new BellBlockRenderer());
            ClientRegistry.bindTileEntitySpecialRenderer(TileEntityBell.class, new TileEntityBellRenderer());
        }
        if (WorkstationBlocks.composter != null) {
            BlockComposter.renderId = RenderingRegistry.getNextAvailableRenderId();
            RenderingRegistry.registerBlockHandler(new ComposterBlockRenderer());
            registerItem(WorkstationBlocks.composter, new ItemRenderComposter());
        }
        if (WorkstationBlocks.stonecutter != null) {
            BlockStonecutter.renderId = RenderingRegistry.getNextAvailableRenderId();
            RenderingRegistry.registerBlockHandler(new StonecutterBlockRenderer());
            registerItem(WorkstationBlocks.stonecutter, new ItemRenderStonecutter());
        }
    }

    @SubscribeEvent
    public void onOpen(GuiOpenEvent event) {
        if (!WorkstationsConfig.modernAnvil || event.gui == null || event.gui.getClass() != GuiRepair.class) return;
        int[] place = ((IAnvil) ((GuiRepair) event.gui).inventorySlots).workstations$getPlace();
        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        event.gui = new GuiAnvil(player.inventory, player.worldObj, place[0], place[1], place[2]);
    }

    private static void registerItem(Block block, IItemRenderer renderer) {
        Item item = Item.getItemFromBlock(block);
        if (item != null) MinecraftForgeClient.registerItemRenderer(item, renderer);
    }

    @Override
    public void handleGlow(PacketGlow message) {
        World world = Minecraft.getMinecraft().theWorld;
        if (world != null) GlowRenderer.INSTANCE.add(world, message.getEntityIds(), message.getTicks());
    }

    @Override
    public Object createClientGui(int id, EntityPlayer player, World world, int x, int y, int z) {
        TileEntity tile = world.getTileEntity(x, y, z);
        switch (id) {
            case WorkstationGuis.GUI_GRINDSTONE:
                return new GuiGrindstone(player.inventory, world, x, y, z);
            case WorkstationGuis.GUI_BLAST_FURNACE:
            case WorkstationGuis.GUI_SMOKER:
                return tile instanceof TileEntityMachineFurnace furnace
                    ? new GuiMachineFurnace(player.inventory, furnace)
                    : null;
            case WorkstationGuis.GUI_BARREL:
                return tile instanceof TileEntityBarrel barrel ? new GuiBarrel(player.inventory, barrel, x, y, z)
                    : null;
            case WorkstationGuis.GUI_STONECUTTER:
                return new GuiStonecutter(new ContainerStonecutter(player.inventory, world, x, y, z));
            case WorkstationGuis.GUI_CARTOGRAPHY_TABLE:
                return station(
                    new ContainerCartographyTable(player.inventory, world, x, y, z),
                    "cartography_table",
                    "cartography_table");
            case WorkstationGuis.GUI_LOOM:
                return new GuiLoom(player.inventory, world, x, y, z);
            case WorkstationGuis.GUI_SMITHING_TABLE:
                return new GuiSmithingTable(new ContainerSmithingTable(player.inventory, world, x, y, z));
            case WorkstationGuis.GUI_FLETCHING_TABLE:
                return new GuiFletchingTable(new ContainerFletchingTable(player.inventory, world, x, y, z));
            case WorkstationGuis.GUI_ENCHANTING_TABLE:
                return new GuiEnchantingTable(new ContainerEnchantingTable(player.inventory, world, x, y, z));
            case WorkstationGuis.GUI_POCKET:
                return new GuiPocketWorkbench(player);
            case WorkstationGuis.GUI_POCKET + 1:
            case WorkstationGuis.GUI_POCKET + 2:
                return new GuiStonecutter((ContainerStonecutter) WorkstationGuis.createPocket(id, player, x, y, z));
            default:
                return null;
        }
    }

    private static GuiStationContainer station(Container container, String texture, String name) {
        return new GuiStationContainer(
            container,
            new ResourceLocation(RetroMCRenewed.MODID, "textures/gui/container/" + texture + ".png"),
            "container.retromcrenewed." + name);
    }
}
