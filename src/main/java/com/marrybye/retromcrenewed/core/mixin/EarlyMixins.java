package com.marrybye.retromcrenewed.core.mixin;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

/** Mixins into the game, Forge and core mods, below {@code mixins.early}. A new mixin has to be added here. */
public final class EarlyMixins {

    private static final String ANGELICA = "com.gtnewhorizons.angelica.loading.AngelicaTweaker";
    /** Not a core mod: RetroCore adds it while Angelica draws the texts. */
    public static final String FONT_OF_ANGELICA = "Angelica font renderer";
    /** Does the same to the spread of grass and mycelium. */
    private static final String HODGEPODGE = "com.mitchej123.hodgepodge.core.HodgepodgeCore";
    /** Replaces the movement of dropped items. */
    private static final String[] ITEM_PHYSIC = { "com.creativemd.itemphysic.asm.ItemPhysicEarlyMixins",
        "com.creativemd.itemphysic.ItemPatchingLoader" };

    private static final List<MixinSet> SETS = Arrays.asList(
        new MixinSet(
            "common",
            "AnvilChunkLoaderMixin TileEntityChestAccessor MapGenBaseAccessor MapGenStructureAccessor ClickActionAccessor ContainerMixin EntityArrowMixin EntityFireballMixin EntityThrowableMixin "
                + "EntityLivingAccessor EntityLivingBaseAccessor EntityLivingBaseMixin EntityMixin EntityTrackerAccessor "
                + "ItemBlockMixin ItemMonsterPlacerMixin ItemStackMixin NetherFortressMixin ShapeBlockMixin TileEntitySignMixin"),
        new MixinSet(
            "common.client",
            "CreativeTabsMixin DrawScreenEventAccessor EntityDiggingFXMixin GuiButtonMixin GuiContainerCreativeAccessor GuiContainerInvoker GuiContainerMixin GuiScreenAccessor GuiScreenMixin GuiScrollingListMixin GuiSlotAccessor GuiSlotMixin ItemShapePartMixin KeyBindingMixin MinecraftAccessor ModelBipedMixin MovementInputMixin "
                + "PlayerControllerMPMixin RenderGlobalMixin RendererLivingEntityMixin ShapeBlockMixin ShapeItemMixin TessellatorAccessor TessellatorMixin "
                + "TileEntitySignRendererMixin").clientOnly(),
        new MixinSet(
            "movement",
            "EntityLivingBaseMixin EntityMixin EntityPlayerMPMixin EntityPlayerMixin "
                + "EntityThrowableMixin NetHandlerPlayServerMixin"),
        new MixinSet(
            "movement.client",
            "EntityClientPlayerMPMixin EntityOtherPlayerMPMixin EntityPlayerSPMixin "
                + "EntityRendererMixin ModelBipedMixin PlayerControllerMPMixin "
                + "RenderPlayerMixin").clientOnly(),
        new MixinSet(
            "offhand",
            "C02PacketUseEntityMixin C08PacketPlayerBlockPlacementMixin ContainerMixin ContainerPlayerMixin EntityFishHookMixin "
                + "EntityLivingBaseMixin EntityPlayerMixin EntityPlayerMPMixin InventoryPlayerMixin ItemInWorldManagerMixin "
                + "NetHandlerPlayServerMixin"),
        new MixinSet(
            "offhand.client",
            "EntityOtherPlayerMPMixin EntityRendererMixin GuiContainerCreativeMixin GuiContainerMixin GuiInventoryMixin "
                + "ItemRendererAccessor ItemRendererMixin MinecraftMixin ModelBipedMixin NetHandlerPlayClientMixin "
                + "PlayerControllerMPMixin PlayerUseAccessor RenderFishMixin RenderPlayerMixin").clientOnly(),
        new MixinSet("neiplugins", "FMLModContainerMixin"),
        new MixinSet("carry", "NetHandlerPlayServerMixin"),
        new MixinSet("carry.client", "ItemRendererMixin MinecraftMixin").clientOnly(),
        new MixinSet(
            "waterlogging",
            "BlockFluidBaseMixin BlockDynamicLiquidMixin BlockFarmlandMixin BlockLiquidMixin BlockReedMixin "
                + "ChunkCacheAccessor ItemBucketMixin ItemInvoker WorldMixin"),
        new MixinSet(
            "waterlogging.client",
            "ActiveRenderInfoMixin BlockFluidlogRenderMixin RenderBlocksMixin TessellatorMixin").clientOnly(),
        new MixinSet(
            "ocean",
            "BiomeMixin BlockLiquidMixin BlockSpongeMixin ChunkMixin EntityBoatMixin EntityFishHookMixin "
                + "EntityItemFrameMixin EntitySquidMixin EntityTrackerEntryMixin EntityZombieMixin MapDataMixin "
                + "WorldChunkManagerMixin WorldGenLiquidsMixin"),
        new MixinSet("ocean", "BlockGrassMixin BlockMyceliumMixin").without(HODGEPODGE),
        new MixinSet("ocean", "EntityItemMixin").without(ITEM_PHYSIC),
        new MixinSet("ocean.client", "BiomeVertexBlenderMixin").clientOnly()
            .with(ANGELICA),
        new MixinSet(
            "ocean.client",
            "BlockLiquidClientMixin ChunkClientMixin FluidMixin ItemRendererMixin RenderBlockFluidMixin RenderBlocksMixin "
                + "RenderBoatMixin RenderItemFrameMixin").clientOnly(),
        new MixinSet(
            "animals",
            "BlockSaplingMixin ContainerHorseInventoryMixin EntityAITemptMixin EntityCreatureMixin EntityHorseAccessor "
                + "EntityHorseMixin EntityLeashKnotMixin EntityLivingMixin EntityPigMixin EntityWolfMixin ItemLeadMixin"),
        new MixinSet(
            "animals.client",
            "EntityPlayerSPMixin GuiScreenHorseInventoryMixin NetHandlerPlayClientMixin RenderLivingMixin")
                .clientOnly(),
        new MixinSet("accessories", "ContainerPlayerMixin InventoryPlayerMixin NetHandlerPlayServerMixin"),
        new MixinSet("accessories.client", "GuiContainerCreativeMixin RenderPlayerMixin").clientOnly(),
        new MixinSet("redstone", "BlockPistonBaseAccessor BlockPistonBaseMixin TileEntityPistonMixin WorldMixin"),
        new MixinSet("copper", "EntityLightningBoltMixin TileEntityChestMixin WorldServerMixin"),
        new MixinSet(
            "depths",
            "MineshaftCorridorMixin MineshaftCrossMixin MineshaftRoomAccessor StructureMineshaftStartMixin WorldGenLiquidsMixin"),
        new MixinSet(
            "nature",
            "BlockCactusMixin BlockCakeMixin EntityLivingBaseMixin GenLayerBiomeMixin GenLayerEdgeMixin ItemInWorldManagerMixin"),
        new MixinSet(
            "nature.client",
            "BlockLeavesMixin EntityRendererMixin InventoryPlayerMixin ItemRendererMixin PlayerControllerMPMixin")
                .clientOnly(),
        new MixinSet("pale", "GenLayerBiomeMixin"),
        new MixinSet("terrain", "BiomeMixin"),
        new MixinSet("camps.client", "MapInstanceMixin").clientOnly(),
        new MixinSet("caves.client", "ChunkMixin").clientOnly(),
        new MixinSet("wetlands.client", "RenderGlobalMixin").clientOnly(),
        new MixinSet(
            "commands",
            "C01PacketChatMessageMixin CommandHandlerAccessor CommandHandlerMixin ContainerChestMixin EntityLivingBaseMixin "
                + "EntityPlayerMixin EntityPlayerMPMixin EntityTrackerEntryMixin GameTypeMixin MapGenBaseMixin "
                + "NbtListAccessor NetHandlerPlayServerMixin S3CPacketUpdateScoreMixin WorldMixin"),
        new MixinSet(
            "commands.client",
            "ClientEntityPlayerMixin EntityRendererMixin GuiChatMixin GuiCommandBlockMixin MinecraftMixin PlayerControllerAccessor "
                + "PlayerControllerMPMixin SoundHandlerAccessor").clientOnly(),
        new MixinSet("mobs", "EntityLivingBaseMixin EntitySkeletonAccessor WorldServerMixin"),
        new MixinSet("mobs.client", "RenderMixin").clientOnly(),
        new MixinSet(
            "building",
            "EntityFallingBlockMixin EntityMixin EntityPlayerMixin ItemHoeMixin ItemShearsMixin MixinBlockFence MixinBlockWall MixinEntityAIDoorInteract MixinHydrogeniumPathFinder "
                + "MixinPathFinder MixinVillage MixinVillageCollection WorldMixin"),
        new MixinSet("building.client", "RenderGlobalMixin").clientOnly(),
        new MixinSet(
            "workstations",
            "AnvilOutputSlotMixin BlockEnchantmentTableMixin ContainerRepairMixin MixinItemMap"),
        new MixinSet(
            "combat",
            "MixinBlock MixinEnchantmentDamage MixinEnchantmentHelper MixinEnchantmentProtection "
                + "MixinEntityArrow MixinEntityLivingBase MixinEntityPlayer MixinEntityXPOrb "
                + "MixinExplosion MixinFoodStats MixinItemStack MixinItemSword MixinNetHandlerPlayServer"),
        new MixinSet("combat.client", "AccessorGuiIngame MixinItemRenderer MixinMinecraft MixinPlayerControllerMP")
            .clientOnly(),
        new MixinSet("spears", "EntityLivingBaseMixin EntityZombieMixin EnumEnchantmentTypeMixin"),
        new MixinSet("spears.client", "ItemRendererMixin ModelZombieMixin").clientOnly(),
        new MixinSet(
            "village",
            "AccessorEntityLiving AccessorEntityVillager AccessorMerchantRecipe "
                + "MixinChunkProviderServer MixinEntityPlayerMP MixinEntityVillager MixinEntityWitch "
                + "MixinEntityZombie MixinMapGenVillage MixinMerchantRecipe MixinMerchantRecipeList "
                + "MixinSlotMerchantResult"),
        new MixinSet("village.client", "AccessorGuiMerchant MixinNetHandlerPlayClient MixinPotion").clientOnly(),
        new MixinSet("foliage", "MixinBlock MixinBlockSnow"),
        new MixinSet(
            "weather",
            "MixinBiomeRain MixinBlockCollision MixinBlockMushroom "
                + "MixinBlockSnow MixinItemInWorldManager MixinWorld MixinWorldServer"),
        new MixinSet("weather.client", "MixinAngelicaBlender MixinAngelicaWeather").clientOnly()
            .with(ANGELICA),
        new MixinSet(
            "weather.client",
            "MixinBiomeGenBase MixinBlockDoublePlant MixinBlockFoliageOverrides MixinBlockGrass "
                + "MixinBlockLeaves MixinBlockPlantColor MixinBlockTallGrass MixinEntityRenderer "
                + "MixinGuiContainer MixinGuiIngameForge MixinGuiScreen MixinGuiTextField "
                + "MixinItemBlockPlacement MixinPlayerControllerMP MixinRenderBlocks "
                + "MixinRenderBlocksSnow MixinWorldChunkManager").clientOnly(),
        new MixinSet("cauldron", "BlockCauldronMixin WorldServerMixin"),
        new MixinSet("cauldron.client", "BlockCauldronMixin RenderBlocksMixin").clientOnly(),
        new MixinSet("inventory.client", "GuiContainerMixin GuiScreenMixin").clientOnly(),
        new MixinSet("tooltips.client", "GuiScreenMixin").clientOnly(),
        new MixinSet("music.client", "MusicTickerMixin").clientOnly(),
        new MixinSet("skins", "MixinS0CPacketSpawnPlayer MixinServerConfigurationManager"),
        new MixinSet("skins.client", "MixinRenderPlayer MixinSkinManager").clientOnly(),
        new MixinSet("ores", "MixinBlock MixinChunkProviderServer MixinWorld"),
        new MixinSet(
            "tweaks",
            "BlockBoundsAccessor MixinBlock MixinBlockCactus MixinBlockChest MixinBlockReed "
                + "MixinBlockTrapDoor MixinEnchantment MixinEntityBoat MixinEntityMinecart MixinEntityMinecartChest MixinEntityPlayerMP "
                + "MixinItemBed MixinItemDoor MixinPotionEffect MixinTileEntity "
                + "MixinTileEntityChest MixinWorldServer WorldServerInvoker"),
        new MixinSet(
            "tweaks.client",
            "MixinEntityClientPlayerMP MixinNetHandlerPlayClient MixinPotion MixinTileEntityChestRenderer")
                .clientOnly(),
        new MixinSet("emi", "InventoryCraftingAccessor ItemToolAccessor ShapedOreRecipeAccessor SlotCraftingAccessor"),
        new MixinSet(
            "emi.client",
            "GuiContainerAccessor GuiContainerCreativeMixin GuiContainerMixin GuiScreenMixin "
                + "NetHandlerPlayClientMixin PlayerControllerMPAccessor SlotCraftingMixin SoundHandlerMixin")
                    .clientOnly(),
        new MixinSet(
            "textures.client",
            "TextureManagerMixin GuiButtonExtMixin GuiButtonMixin GuiContainerMixin GuiMixin GuiScreenMixin GuiScrollingListMixin "
                + "GuiSlotMixin GuiTextFieldMixin ItemMonsterPlacerMixin LoadingScreenRendererMixin").clientOnly(),
        new MixinSet(
            "cursor.client",
            "GuiAchievementsMixin GuiButtonMixin GuiChatMixin GuiContainerCreativeMixin GuiScrollingListMixin "
                + "GuiSlotMixin GuiTextFieldMixin ResourcePackListEntryMixin TessellatorMixin").clientOnly(),
        new MixinSet("accessories.client", "DynamicLightsMixin InteractionHandMixin").clientOnly()
            .with(ANGELICA),
        new MixinSet("signs", "BlockSignMixin EntityPlayerMPMixin NetHandlerPlayServerMixin SignPacketMixin"),
        new MixinSet("signs.client", "GuiEditSignAccessor").clientOnly(),
        new MixinSet("text", "ItemWritableBookMixin"),
        new MixinSet(
            "text.client",
            "GuiButtonMixin GuiNewChatMixin GuiScreenBookAccessor GuiTextFieldMixin MinecraftMixin").clientOnly(),
        // Angelica may have a font renderer of its own.
        new MixinSet("text.client", "FontRendererMixin").clientOnly()
            .without(FONT_OF_ANGELICA),
        new MixinSet(
            "menu.client",
            "CategoryEntryMixin GuiControlsAccessor GuiControlsMixin GuiCreateWorldAccessor GuiCreateWorldMixin GuiKeyBindingListMixin "
                + "GuiMainMenuMixin GuiMultiplayerAccessor GuiRenameWorldAccessor GuiResourcePackListMixin GuiScreenInvoker "
                + "GuiScreenMixin GuiScreenResourcePacksAccessor GuiSelectWorldAccessor KeyEntryAccessor KeyEntryMixin "
                + "MinecraftMixin PlayerCountDataMixin ResourcePackListEntryDefaultMixin ResourcePackListEntryInvoker "
                + "ScreenTitleMixin ServerListEntryNormalMixin ServerStatusResponseMixin ThreadLanServerFindMixin")
                    .clientOnly(),
        new MixinSet(
            "potions",
            "EntityArrowMixin EntityLivingBaseMixin ItemBowMixin ItemPotionMixin NetHandlerPlayServerMixin "
                + "TileEntityBrewingStandMixin"),
        new MixinSet("potions.client", "ItemPotionMixin RenderArrowMixin").clientOnly(),
        new MixinSet("boats", "ItemBoatMixin"),
        new MixinSet("boats.client", "ItemRendererMixin MinecraftMixin").clientOnly(),
        new MixinSet(
            "nether",
            "BlockFireMixin BlockLiquidMixin BlockPortalMixin BlockSoulSandMixin ChunkProviderHellMixin MapGenNetherBridgeMixin "
                + "NetHandlerPlayServerMixin ServerConfigurationManagerMixin TeleporterMixin WorldMixin WorldProviderHellMixin"),
        new MixinSet("nether.client", "EntityRendererMixin WorldProviderHellMixin").clientOnly(),
        new MixinSet(
            "end",
            "BiomeEndDecoratorMixin ChunkProviderEndMixin EntityEnderCrystalMixin EntityEnderPearlMixin "
                + "EntityEndermanMixin EntityFireworkRocketMixin EntityItemMixin EntityListAccessor "
                + "EntityThrowableMixin ItemFireworkMixin ItemGlassBottleMixin RecipeFireworksMixin "
                + "WorldProviderEndMixin"),
        new MixinSet(
            "end.client",
            "EntityFireworkRocketMixin EntityRendererMixin ItemFireworkMixin ModelDragonMixin RenderEnderCrystalMixin "
                + "RenderGlobalMixin WorldProviderEndMixin").clientOnly(),
        new MixinSet("discs", "BlockJukeboxMixin"),
        new MixinSet(
            "chests",
            "DispenseMinecartMixin EntityMinecartChestMixin ItemMinecartMixin MinecartContainerAccessor"),
        new MixinSet("chests.client", "ChestHelperMixin").clientOnly(),
        new MixinSet("armorstand", "ArmoredMobMixin"),
        new MixinSet(
            "materials",
            "EntityHorseMixin EntityItemMixin EntityLivingBaseMixin ItemArmorMixin RecipeFireworksMixin RecipesArmorDyesMixin"),
        new MixinSet("materials.client", "EntityHorseMixin").clientOnly(),
        new MixinSet("trims.client", "ItemArmorMixin RenderBipedMixin RendererLivingEntityMixin").clientOnly(),
        new MixinSet(
            "hud.client",
            "GuiContainerMixin GuiIngameForgeMixin InventoryEffectRendererMixin ScreenShotHelperMixin").clientOnly());

    private EarlyMixins() {}

    public static List<String> select(boolean client, Set<String> loadedCoreMods) {
        return MixinSet.select(SETS, client, loadedCoreMods);
    }

    /** Every mixin, whatever its condition. */
    static List<String> all() {
        return MixinSet.all(SETS);
    }
}
