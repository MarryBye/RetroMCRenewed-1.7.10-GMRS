# AGENTS.md

Instructions for everyone, human or AI, who changes the code of RetroMC Renewed.

## What this is

One modular Minecraft 1.7.10 mod, merged from nine mods. New features are ports of modern Minecraft; the reference is
**26.4** (decompiled under `ref/src/`, `ref/assets/`, `ref/data/`). Keep behaviour, numbers and textures as they are
there unless 1.7.10 makes it impossible, and say so in a comment when they differ.

Workspace agent skills live in `.agents/skills/`:
- `workspace-boundaries` — strict workspace isolation (never search or modify other mod folders on disk without explicit user permission; connect external dependencies strictly via JitPack/Maven; keep all test clients inside `run/`).
- `automated-testing` — mandatory fast automated unit/regression tests for every feature, port, bug fix, and untested area touched (worldgen, biomes, spawn rates/caps, structures, blocks, bags/containers, GUIs, entities, mob AI).
- `ingame-testing` — mandatory in-game verification (client startup, dedicated server startup, 2+ player multiplayer sync, scripted test scenarios and screenshot analysis) using `run/client` and `run/server` inside this workspace.
- `porting-parity` — mandatory source-level parity verification against `ref/src/` (Minecraft 26.4) or original mod sources before and after implementing any port.
- `mod-release-workflow` — release only on explicit user request; semantic version auto-bump (`MAJOR.MINOR.PATCH`), tagging, and GitHub Release artifact naming (`<MODNAME>-<MODVERSION>-1.7.10-GMRS{,-dev,-api,-source}.jar`) via GitHub Actions.
- `gamepad-testing` — mandatory check of every new or changed screen, container and control with a gamepad (Xbox, PlayStation, Steam Deck), besides keyboard and mouse.

Before a task, read the whole `SKILL.md` of every skill that applies to it, not only the line above; `workspace-boundaries`
always applies. `.claude/skills/` only holds pointers with the same names and descriptions, so that Claude Code finds the
skills. Change a skill only in `.agents/skills/`. Whoever adds, renames or removes one, or changes its description, updates
its pointer and this list as well.

## Rules

1. **No dependencies** besides Minecraft 1.7.10, Forge 10.13.4.1614 and UniMixins 0.3.2. Not as an optional one either:
   other mods are reached by reflection, `compat.OtherMod`, or mixins with `@Pseudo` and `targets = "..."`.
2. **Modules know as little of each other as possible.** What several need goes to `common`. A module calls another one
   directly only where the table below allows it, because it really builds upon its content; a single item of it is found
   by its name with `item.ModernItems`. All modules always exist, so never check whether one "is installed". Where two
   modules have to work together, but neither builds upon the other, or where another mod is involved, there is a bridge.
3. **Never rename what is saved in worlds**: block, item and entity names, tile entity ids (`vtb_*`,
   `snowfall.snow_cover`, `oceansandcaves:potent_sulfur`, ...), NBT keys, structure ids and the names of world data. Old
   prefixes in them are intended. If a rename is unavoidable, extend `core/LegacyIds`.
4. **Save block ids.** The game has 4096 of them for all mods, and it has to run without mods that raise the limit. A new
   block that only looks different never gets an id of its own:
   - stairs, slabs, walls, fences, gates, doors, trapdoors, buttons, plates and signs are a `ShapeMaterial`;
   - decorative full stones are `BlockCubes`, pillars are variants of one `BlockPillar`;
   - other families use the metadata, or a tile entity if that is not enough (beds, shulker boxes).

   An own id is for blocks that do something, or that world generation compares by identity. Whoever merges blocks that
   exist in worlds adds the old names to `MergedBlocks`.

   Items share ids as well: things that differ only in name and picture are one `ItemVariants` with the damage value, and
   new ones go to the end. Its `add` puts the old name into `MergedBlocks` by itself.
5. **No client classes in common code.** A dedicated server crashes when it loads one.
6. There is no integration with Et Futurum Requiem and Neorism for now. Do not add one without being asked. The other way
   round, Neorism and Thaumic Yule are built against this mod: see [Mods that use this one](#mods-that-use-this-one).
7. `docs/` is reference material for ports. `docs/legacy-mods/` (clones of the old mods) and `ref/` (Mojang jars) are not
   committed.

`ArchitectureTest`, `ServerSideTest` and `MixinListsTest` check 1, 2, 5 and the mixin lists. `ServerSideTest` finds calls of
methods that Minecraft marks as client only, which compile and work in single player but fail on a dedicated server.

## Old worlds

`src/migrator` is a program of its own, built as `-migrator.jar`. It converts worlds without the game, runs on Java 8 and uses
nothing of the mod. What it knows is in `src/migrator/resources/migration.txt`. `core/MigrationTable` writes this file whenever
`runClient` or `runServer` starts, from `LegacyIds`, `LegacyNames` and `MergedBlocks`; commit it together with the change.
The game itself converts old chunks as well, but does nothing in worlds that have no old blocks.

## Commands

```bash
./gradlew compileJava      # quick check
./gradlew spotlessApply    # format; the build fails on unformatted code
./gradlew test             # architecture, mixin lists, unit tests
./gradlew build            # everything, jars in build/libs
./gradlew runClient        # the game
./gradlew runServer        # needs run/server/eula.txt, which the developer accepts personally
```

Do not build, or start `runClient`, with changed code while `runServer` is running: the server reads its classes and assets
from the jar that the build replaces, and then fails to find them.

Modern Java syntax (Jabel) compiles to Java 8 bytecode: `var`, `instanceof` patterns, switch expressions and text blocks
work, but classes and methods newer than Java 8 do not exist at run time. Wildcard imports are forbidden.

## Structure

Everything is below `src/main/java/com/marrybye/retromcrenewed`:

| Package | Content |
| --- | --- |
| `RetroMCRenewed` | The `@Mod` class; passes the Forge events on to the modules |
| `core` | Module base class and order, core mod, mixin lists, names of old worlds. Knows all modules |
| `common` | Systems that several modules share. Knows no module |
| `bridges` | What connects two modules, or this mod with others. Only `core` knows it |
| `modules/<module>` | One feature area. Client code is in `modules/<module>/client` |
| `mixins/early/<module>` | Mixins into Minecraft and Forge, and into other core mods |
| `mixins/late/<module>` | Mixins into ordinary mods |
| `api` | For other mods. Changes must stay compatible |

Mixin packages contain only mixins and accessors; the logic belongs to the module. Assets of all modules are in
`assets/retromcrenewed`.

### Which module may use which

Modules that are not listed use none. `variants` comes after every module that adds stones or woods.

| Module | May use |
| --- | --- |
| `boats` | `waterlogging` |
| `movement` | `waterlogging` |
| `ocean` | `potions`, `waterlogging` |
| `wetlands` | `ocean` |
| `caves` | `ocean`, `waterlogging`, `wetlands` |
| `mobs` | `caves`, `ocean`, `wetlands` |
| `workstations` | `armorstand`, `banners` |
| `animals` | `potions` |
| `copper` | `building` |
| `combat` | `banners` |
| `spears` | `combat` |
| `village` | `animals`, `banners`, `ocean`, `potions`, `workstations` |
| `nether` | `building`, `ocean`, `spears`, `village`, `waterlogging` |
| `nature` | `animals`, `building`, `caves`, `waterlogging`, `wetlands` |
| `pale` | `animals`, `building`, `nature` |
| `accessories` | `nature`, `potions` |
| `end` | `building`, `movement`, `potions`, `village` |
| `chests` | `copper`, `end` |
| `weather` | `waterlogging` |
| `cauldron` | `potions` |
| `depths` | `building`, `caves` |
| `camps` | `animals`, `building`, `copper`, `nature`, `ocean`, `pale`, `village` |
| `terrain` | `nature`, `pale`, `wetlands` |
| `neiplugins` | `emi` |
| `emisupport` | `accessories`, `animals`, `banners`, `copper`, `emi`, `end`, `hud`, `potions`, `redstone`, `survey`, `village`, `workstations` |

There are no cycles. When a lower module has to react to a higher one, turn the dependency around: a listener or an
interface in the lower module (`TileEntityBell.setListener`, `FluidlogManager.setBlockChangeListener`,
`IDrowningZombie`) or a registry in `common`. Extend the table here **and** in `ArchitectureTest` only when a module
really builds upon the content of another.

`text`, `cursor`, `tooltips`, `menu`, `hud`, `music`, `textures`, `emisupport` and `neiplugins` exist only on the client. They have no common class (the limit of book
pages is a common mixin of `text`), and only
`ClientModuleManager` adds them.

### Bridges

A bridge is one small class in `bridges` that knows both sides, so that neither of them knows the other. It implements
`IBridge`: `connect` runs at the end of preInit, `init` after the modules, `complete` when all mods are loaded. A module
offers something general for it (`OceanModule.setSinking`, `OreMachines.add`, `SnowGuiElements.addSource`) and works
without it. Write one only for a use that exists.

| Bridge | Where |
| --- | --- |
| Between two modules | `bridges`, listed in `ModuleManager.addBridges`; for the client `bridges/client` and `ClientModuleManager` |
| To another mod | `bridges/mods` and `bridges/mods/client`, listed in `ModBridges` and `ClientModBridges`, which only load the class if the mod is there |
| Machines of other mods that process ores | `bridges/mods/machines`, an `ores.IOreMachine` each |
| Options of other mods that collide with ours | `bridges/mods/options`, one class for each mod, called by `ModOptions` |

The classes in `options` run before the game and must not touch its classes. They change options only in memory, never
the config of the other mod. Every mod reads its config at another time: look at the classes of the real mod (`javap`) for
the names and the moment, and start the game with it. CoreTweaks has nothing that collides.

Whether another mod is there is only asked with `compat.OtherMod`. Mixins into other mods stay in `mixins/late`.

### Shared systems in `common`

Look here before writing something new. If two modules need the same thing, it moves here.

| Task | Use |
| --- | --- |
| Stairs, slab, wall, fence, door, sign... of any material | `shape.ShapeMaterials`, `shape.ShapeMaterial.add`; in recipes and structures `ModernBlocks.find` |
| All recipes of the furnace, each once | `recipe.SmeltingRecipes` |
| Recipes of the stonecutter and the sawmill | `recipe.CuttingRecipes`; shapes and patterns are there by themselves, see `modules.variants` |
| Bricks, tiles and other patterns of a material | `shape.ShapePattern`, painted by `client.shape.ShapeTexture` |
| Decorative full block | `block.BlockCubes` |
| What an axe makes of a log and a shovel of soil | `block.ToolWork` |
| Old name of a block that shares its id now | `registry.MergedBlocks`, used by old worlds and commands |
| Sound that depends on the place, or splinters | `shape.IPlacedSound`, `block.IPlacedLook` |
| Tile entity of a block that is already gone, for its drops | `block.BrokenTiles` |
| Items in a block that clients see | `block.TileEntityItems` |
| Front of a block in two bits of the metadata, the place on it that was clicked | `block.HorizontalFacing` |
| What a cauldron holds, and filling it | `block.Cauldrons` |
| A container that must not be sorted | `inventory.IFixedOrder` |
| Whether something small can hang below a block or stand on it: the middle of its face is enough | `block.CenterSupport` |
| A block that notices arrows and other projectiles | `block.IProjectileTarget` |
| A block that throws back what falls on it | `block.IBouncyBlock` |
| Pose of a player or another biped | `client.animation.BipedAnimation`, registered in `BipedAnimations` with an `Order` |
| Another texture over a mob: clothes, patterns, glowing eyes | `client.render.layer.TextureLayer` and `TextureLayers` |
| Another model of 26.4 for a mob of 1.7.10 | `client.render.look.MobLook`, registered in `MobLooks` for the class of the renderer; our own renderers are a `MobLooks.Source`. The renderer, its events and the layers of other mods stay |
| Something over a mob whatever model it has: gear of horses and wolves | `MobLooks.addLayers` |
| Model of a mob from the files of 26.4 | `client.model.PartModel` reads `models/entity/*.json`, written by `tools/EntityModels.java` |
| Children of zombies: pose, armour, held item | `client.model.BabyHumanoidModel`, `client.render.look.BabyEquipment` |
| Second skin layer of one body part | `client.render.layer.OverlayPart` |
| Held item placed as in 26.4 | `client.render.HeldItemTransforms` |
| JSON model of a block | `client.model.BlockModels` with `IModelBlock`; for models that depend on the place, with tints and glowing faces, `PlacedModels` with `IPlacedModel` |
| Plants of 26.4 on certain ground | `block.BlockModernPlant`; the ground is in `modules.nature.Soils` |
| Curves for animations | `client.animation.Ease` |
| Keyframe animations of a mob | `client.model.Keyframes`, `AnimatedPart` |
| Particles | `client.particle`; dripping liquids `DripParticle`, flames `FlameParticle` |
| Whether a mob is jumping, and other hidden things of `EntityLivingBase` | `mixins.early.common.EntityLivingAccessor` |
| Parts of screens that 1.7.10 has no texture for | `client.gui.ModernGui`, if `hasWidgets()` |
| A hint with the key or button that is set | `client.gui.ControlHint`; beside the tooltip of an item `client.gui.slots.SlotHints` |
| What the use key does with the thing in front of the player, above the hotbar | `client.gui.UseHints`; blocks and mobs, also those of other mods, are lines in `interactions.json` of the assets |
| Tooltips, also with pictures; the pictures of keys | `client.gui.tooltip.Tooltips` with `ITooltipPart`; `ControlIcon` |
| Pictures of mouse buttons, the wheel and buttons of the gamepad inside of a text, never words for them | `client.gui.tooltip.IconText` with `{mouse.right}`; tooltips and screens of options draw them by themselves |
| Whether a key is held in a screen, names of mouse buttons | `client.input.KeyBindingExt.isHeld`, `client.input.KeyModifier.getKeyName` |
| A button of the gamepad for slots, a slider or sections of a screen | `client.input.gamepad.GamepadGuiNavigator.setSlotAction`, `IGamepadSlider`, `IGamepadSections` |
| Things in a screen that are no buttons, for the gamepad; a part beside every screen | `client.input.gamepad.IGamepadTargets`; `IGamepadArea`, added with `GamepadGuiNavigator.addArea` |
| Heights of ores, drops, homes and loot for players to read | `api.info`, see below |
| Whether a button is a slider, and is dragged | `client.gui.Sliders` |
| Mouse cursor over something in a screen | `client.gui.Cursors.request` while it is drawn; buttons and fields already do it |
| What a screen really draws: parts outside of its window, buttons and tanks inside | `client.gui.DrawnAreas`; EMI and the buttons of the bags make room for them |
| Screens whose mod draws and clicks everything itself (ModularUI) | `client.gui.SelfDrawnScreens`; whatever is beside every container has to be a `Guest` there as well |
| Background behind a screen | `client.gui.IWindowScreen` for windows; never darken it in the screen itself |
| Items of other mods whose renderer fails or leaves the state of OpenGL changed | `client.render.ItemGuard` |
| Drawing only inside of a part of the screen | `client.gui.Clip` |
| How far the mouse wheel has turned, also with lwjgl3ify, and lists that it scrolls | `client.gui.Wheel` |
| Lines above and below the list of a screen | `client.gui.MenuTextures` |
| A window of any size with slots | `client.gui.slots.WindowPanel` |
| Sprite of 26.4 that is stretched, also from our own assets | `client.gui.GuiSprite` |
| Colours of dyes, the colour of a dye item | `util.DyeColors` |
| Something of 26.4 in the chests of 1.7.10, also of fortresses | `world.ChestLoot` |
| Another kind of work for the smithing table | `recipe.SmithingRecipe`, `item.ItemSmithingTemplate` |
| An icon that is painted from others | `client.render.PaintedSprite` |
| World generation in the overworld | `world.WorldFeatures.add(stage, feature)` |
| Biome ids | `world.BiomeIds` |
| Biome of a column of a chunk, also with more than 256 ids | `world.ChunkBiomes` |
| The noise of 26.4 | `world.NormalNoise` |
| Commands: parsing, trees, suggestions | `brigadier`, a copy of Mojang's library |
| Structures that `/locate` finds | `world.StructurePlaces`; subclasses of `MapGenStructure` are found without it |
| Text with a style and colour for every letter, also colours outside of the palette | `text.StyledText`, `text.TextStyle` |
| Text with `&` that other mods must not read as a colour, the colour at the end of a text | `text.FormatCodes` |
| Several lines of text that can be edited, with styles, selection and undo | `client.text.TextEditor`; its buttons are a `FormatBar` |
| The font of 26.4 | `client.text.ModernFont`; letters are drawn together by `GlyphBatch` |
| Text, dye, glow and wax on both sides of any sign | `sign.SignData`, `sign.SignKind`, drawn by `client.sign.SignTexts` |
| Texts with the keys of 26.4, the click action that copies | `chat.Texts`, `chat.ClickActions` |
| The second hand of players: its item, whether it is used, doing something with it, an item from elsewhere that takes its place | `entity.Offhand`; drawing it: `client.render.HandMirror` |
| Spectator mode | `entity.GameModes` |
| Mobs of water and lava, places and caps of 26.4 for mobs that appear by themselves | `spawn.SpawnRules`, run by `spawn.NaturalSpawner`; the lists stay those of the biomes |
| Looks of a mob that are saved and synchronised | `entity.EntityLook` |
| Entities, GUIs, spawn eggs | `registry.ModEntityRegistry`, `registry.ModGuis`, `item.SpawnEggs` |
| Icon of a spawn egg from 26.4 | `item.SpawnEggIcons` |
| A weapon with its own left click, or one that is used without slowing down | `modules.combat.IPiercingWeapon`, `item.IFreeUse` |
| Both hands taken by something else than items | `entity.Offhand.addTaken` |
| What tools are made of, copper and netherite as a material | `item.Materials` |
| Pairs of chests | `chest.ChestRules`, `chest.IPairedChest` |
| Seats for several riders on one entity | `entity.EntitySeat`, `entity.ISeatVehicle` |
| Items that fire does not destroy | `item.FireproofItems` |
| Whether an item has an ore dictionary name | `item.OreNames` |
| Ids of new effects | `registry.PotionIds` |
| Outline of glowing entities | `entity.Glowing`, `client.render.GlowRenderer` |
| An item in the hand or on the head of an entity that is no mob | `client.render.HeldItemLayer`, `HeadItemLayer` |
| Bed as an item | `client.render.BedItemRenderer` |
| Item that holds others: a slot for each opens beside it while the mouse is over it | `slots.IItemWithSlots`, `HeldSlots`; other panels beside slots are `client.gui.slots.SlotPanels` |
| The slots of the inventory of the player in any container, also of other mods | `slots.PlayerSlots` |
| Buttons of a worn item that open something else, like the stations in the satchel | `slots.StorageSpec.actions` with `StorageAction` |
| An item that holds others and cannot be put into another one | `item.IStorageItem` |
| Grey outline of the item that belongs into an empty slot | `client.gui.slots.SlotOutline` |
| Throwing away what is below the mouse, out of slots and items that hold others | `client.gui.slots.SlotDrop` |
| Leashes: what can be leashed, ends that hold others, the rope | `leash.ILeashable`, `leash.Leashes`, `client.render.LeashRenderer` |
| Mount whose rider can sprint | `entity.ISprintingMount` |
| Mount with a chest beside its inventory | `mount.IChestMount`, `mount.MountChest`, `mount.MountGuis`; drawn by `client.mount.ChestOnMount` |
| Chest of any size and its screen, the tiers of larger chests | `inventory.ContainerWideChest.open`, `inventory.ChestTier` |
| Chest with another texture, as block and item | `client.render.ChestSkinRenderer` |
| Messages | `network.ModuleChannel` |
| Files that are made again or change while playing, never below `config` | `config.CacheFiles` |
| Options and their screen | `config.Option`, `config.OptionFile`, `ui.config.OptionScreen`; options that are kept elsewhere, choices and keys: `ui.config.MbConfigScreenProvider`, as `EmiOptions` |
| Widgets for screens | `ui.widget`; those that hold others extend `UiContainer`, colours and sizes are in `UiTheme` |
| Items in screens and on the HUD | `client.gui.ItemIcon` |
| Boxes, outlines and surfaces in screens | `client.gui.Bevel` |
| Our items and blocks by their name of 26.4, also from a module further up (loot) | `item.ModernItems` |
| Names like `minecraft:stone` in texts; names of 26.4 for things that have none in 1.7.10 | `registry.Ids`, `registry.IdTable` |
| What the composter accepts | `recipe.Compostables` |
| Flowers that attract bees | `block.BeeFlowers.add` |
| What pistons do with a block | `block.IPistonBlock` |
| Directions and ground of structures | `world.structure` |
| Whether another mod is there | `compat.OtherMod` |
| Fields and methods of classes of other mods | `compat.Reading` |
| Shaders of other mods | `client.render.ShaderHooks` |
| Another place where bows find arrows | `modules.potions.Arrows.setStore` |
| Maps that the cartography table accepts | `item.ICartographyMap` |

Biomes that another mod puts over a few blocks, like the nodes of Thaumcraft, keep the weather of the land around them:
`modules.weather.world.ChangedBiomes`. A bridge adds them there.

What animals follow is `modules.animals.Temptation`.

Doors get their sounds from
`modules.building.DoorSounds`, falling leaves with pictures of their own from `NatureClientModule.addLeaf`, copper of all ages is a `modules.copper.CopperFamily`.

Accessories of other mods use the API of Baubles. Our own version of it is in `modules.accessories.baubles.original`;
`core/BaublesFallback` gives its classes the package `baubles` while the game loads them, and only if Baubles itself is not
installed. Its public names and signatures must stay as they are there. A place for one more item of ours is a value at the
end of `WornSlot`.

The buttons of worn bags are in every container, whatever mod it is from: `InventoryTabs` finds the inventory of the player and a free place above
it, otherwise beside the window. Nothing has to be registered for a new screen.

`PocketStation` opens a station without a block; what may be built into the satchel is said by `bridges.SatchelStationsBridge`.

Items that hold others can remember their kinds: `StorageSpec.chosenKinds` and `IItemWithSlots.getKept`. Worn things that drop
at death remember their owner and place in a tag of their own (`modules.accessories.LostItems`).

`modules.carry.CarryRules` decides what can be carried; other mods use `api.carry.CarriableBlocks`.

The anvil keeps the container and the class of the screen of the game, because other mods look for them. Its rules are in
`modules.workstations.anvil.AnvilWork`, the least repair kit for an item in `RepairLevels`; other mods use
`api.repair.RepairableItems`. `bridges.mods.FilledItems` lists items whose damage is fuel, paint or ink: no kit fills them.

Aspects of Thaumcraft are in `bridges.mods.thaumcraft.MaterialAspects`. Never ask Thaumcraft for aspects before all mods are
loaded, it keeps the answer.

`modules.emi` is EMI, the viewer of recipes, with its API in `api.emi`. It knows nothing of our content, and no module knows
it. `modules.emisupport` tells it everything: one class for each kind of information, each with an option in
`EmiSupportConfig`, run by `SupportPlugin`. A new station gets its recipes in `StationSupport`; ordinary crafting recipes
appear by themselves. EMI for other mods goes there as well, never into the module of the content.

`modules.neiplugins` runs the plugins that other mods have for Not Enough Items while that mod is not installed, and shows their
recipes in EMI. Mods that demand Not Enough Items start without it (`FMLModContainerMixin`). `core/ApiFallback` gives our own version of its API, `modules.neiplugins.client.original`, the package
`codechicken`; only names and signatures come from there. So look at what such a plugin already shows before writing anything
for a mod. A class that is missing in the API is added there. Recipes of a class that nobody knows are read by
`EmiReadRecipe`, which checks its guess with `matches`. A place of a screen that opens recipes is
`EmiRegistry.addRecipeArea`. A plugin that a better page of ours replaces is turned off with `NeiPluginsClientModule.skip`.

What EMI cannot read from another mod and what needs no code is a file for this mod (`<mod>` in lower case), read by `ModFiles`;
resource packs can add more. `multiblocks/<mod>.json` has its structures, `ways/<mod>.json` the ways to get something that are no
recipe: `in` is used up, `with` is only needed, `out` is the result, and `way.<mod>.<name>` in the language files says more.
Look into the classes of the mod for every way, never guess. What still has no page gets one from `UnknownSupport` that says so.
If the mod has a text about it itself, `text` is its key.
Machines that are built with StructureLib, as those of GregTech, need no file: `bridges.mods.client.structurelib` lets each of them build itself
in an empty world. Pages that need code are bridges: `bridges.mods.client.thaumcraft`, `TinkersPages`, `BotaniaPages`, `WitcheryPages`. They read the classes of the mod with
`compat.Reading`. Text below the name of any item in EMI comes from `EmiRegistry.addStackTooltip`. Recipes that are higher than
the window are scrolled by themselves.

Modules declare what cannot be read from the game in `api.info`, which knows nothing of EMI either: `OreDeposits`,
`MobDrops` (which also drops the items), `MobKinds`, `MobSpawns`, `LootSources` and `Multiblocks`: whatever is built out of
several blocks gets a `Multiblock` there, and EMI shows it in three dimensions. The generator should read its numbers from
the same place as the declaration, as `NetherFeatures.Vein` does. Ores need no declaration to be found: `modules.survey`
counts them in the chunks of the server, whatever mod they are from (and remembers the biomes of all other blocks), and `OreDeposits` is only shown until it has counted
enough and for the size of veins. What mobs drop by `dropFewItems` and `dropRareDrop`, wear,
and the spawn lists of biomes are found without it, so prefer these.

Banner patterns are in `modules.banners`: `BannerPattern` lists them, `BannerData` reads and writes them on banners and
on every item that shows one.

## How to

**Add a module**
1. `modules/<name>/<Name>Module` extends `Module`; `modules/<name>/client/<Name>ClientModule` extends it.
2. Add it to `ModuleManager` and `ClientModuleManager`, after the modules that it uses.
3. Add it to the table above, to `ArchitectureTest` and to the README.

The common class registers content; the client class overrides methods, calls `super` and adds renderers and screens.
Where common code needs the client, the module has a method that does nothing on a server and that the client class
overrides (`WaterloggingModule.getClientWorld`).

**Shapes of other mods.** `modules.variants` completes the stones and woods of other mods. What a mod has itself is found by
`ForeignParts`, by recipe and by English name (`PartNames`), and is never made a second time: the sawmill and the stonecutter give
the item of the mod. `ShapeMaterial.has` is false for such a shape, but parts of it in old worlds stay (`isDrawn`).

**Add an option.** A `public static` field with `@Option(comment = "...")` in the config class of the module, plus
`config.retromcrenewed.<module>.<field>` and its `.tooltip` in every language file. File and screen follow by themselves.
Modules with an older config class (`synchronizeConfiguration`) have a `...ConfigProvider` for the screen; use `Option` in
new code.

The screen is a tree: `OptionGroup`, module, category; every level shows all options below it. The group is given to
`MbUiRegistry.register`; options with `category = "ids"` go to the group of ids by themselves.

**Add a mixin.** Put it below `mixins/early/<module>` or `mixins/late/<module>`, client ones in `client`, and list it in
`EarlyMixins` or `LateMixins`. Prefix added members with the module (`weather$melt`). Prefer MixinExtras
(`@WrapOperation`, `@ModifyExpressionValue`) to `@Redirect` and `@Overwrite`, so that other mods can change the same
place. If two modules need the same accessor, it goes to `mixins/early/common`.

**Add a block, item or mob.** Register it in `preInit` with a new name; texts go to `en_US`, `ru_RU` and `zh_CN`. Put it
into the vanilla creative tab where 1.7.10 has similar things. The only tab of the mod, RetroMC Chipped, lists what is made
of the stones and woods of other mods (`modules.variants.client.ChippedTab`) and only exists together with them. Its place in the tab is a line
in `assets/retromcrenewed/creative/order.txt`, next to the things it belongs to; without one it comes last. Mobs use
`ModEntityRegistry`. Append new messages and mobs at the end of the lists of their module: their numbers follow the
order.

**Add a key.** It belongs into a category of the game, gets a `KeyConflictContext` if it is for screens, and a
`GamepadAction` beside it. Texts never name a key; they ask for the one that is set.

**Add a command.** Write it with Brigadier in `modules/commands/command` and list it in `AllCommands`. Every root becomes
an ordinary `ICommand` (`ModernCommand`), so events, permissions and other mods see it as usual. A command of another mod
with the same name stays. Texts use the keys of 26.4 through `Texts.tr`, which adds `retromcrenewed.`; `LanguageTest` finds
the ones that are missing. New argument types go to the end of `ArgumentTypes`. Clickable text comes from
`api.chat.ClickableText`.

**Add a menu background.** Six pictures `panorama_0..5.png` in `textures/gui/panorama/<version>` and a value in
`MenuBackground`.

**Add world generation.** `WorldFeatures.add` in `init`. Use the random you get and stay within the 2x2 chunks that are
being populated, otherwise generation cascades.

The `terrain` module calculates its landscapes from the files of Tectonic in `worldgen/terrain`. They are unchanged copies; do
not edit them, and keep `LICENSE-Tectonic.txt` beside them. The world types `TCRW` and `TCRW_LARGE`, the seeds of the noises
and the file with the settings of a world keep the names of Tectonic Continents. `TerrainParityTest` and `TerrainWorldTest`
check the results.

Biomes of new worlds of these types are regions (`RegionBiomeLayer`, `RegionPlaces`), older worlds keep `ClimateBiomeLayer`;
`biomes.layout` in the settings of the world tells them apart. A new biome needs a place in `RegionPlaces`. `BiomeLayoutTest`
measures the layout and paints it into `build/biome-maps`.

**Port a feature of 26.4**
1. Read the original classes and data, and note the numbers.
2. Look for a module that it belongs to and for systems in `common` that it can use.
3. Port it with an option to turn it off if it changes vanilla behaviour.
4. Add tests for logic without the game, then try it in the game: first and third person, multiplayer, after reloading
   the world.

## Mods that use this one

Thaumic Yule and Neorism need RetroMC Renewed and are compiled against its release on GitHub. Besides `api` they use
`common.ui.config`, `common.ui.screen` and `common.ui.widget`. Keep the public names and signatures there as they are, or change
both mods as well: a missing class or method only shows when their screens open.

## Style

- Simple, short code. No interfaces, options or abstractions for things that may be needed one day.
- Comments explain why, or which part of 26.4 the code follows. They are in English, like all names.
- Common and client code are separate classes; `@SideOnly` is for exceptions.
- Look up reflection once, keep the result, and turn the integration off with one warning when it fails.
- Config files are only read while the game starts or when the player changes an option.
- Commits: `feat:`, `fix:`, `refactor:`, `docs:`, `chore:` and one topic each.

## Textures

`tools/*.java` draw or recolour the original textures. Run them from the project folder, for example
`java tools/MobTextures.java`; without changes they write the same files again. Do not edit their results by hand. The
numbers of ore patterns are saved in the configs of players, so new ones go to the end of the list in `OrePatterns`.

Save textures from 26.4 with an alpha channel (RGBA) or a palette. Java 8 loses the transparency of grey and RGB files
with a `tRNS` chunk and draws it black. Java also brightens the pixels of grey files, both in the game and in
`BufferedImage.getRGB`; convert them from their raster. `TextureFormatTest` finds them. It also finds
block and item textures with several frames that lack their `.mcmeta` file.

`tools/EntityModels.java` writes the shapes of mobs of 26.4 into `models/entity`. It runs with the classes of 26.4 and their
libraries on the class path; the names are those of `ModelLayers`. A layer with the same shape as the body gets no model of
its own: two copies of one shape flicker.

`tools/SawmillTextures.java` makes the sawmill out of the stonecutter.

`tools/ChestTextures.java <26.4 client.jar>` paints the chests of gold, iron, diamond and netherite and the templates for them
from the copper chest, and the satchels of these tiers with their templates.

`tools/HorseArmorTextures.java <1.7.10 client.jar> <26.4 client.jar>` gives the horse armour of 1.7.10 the colours of
copper and netherite.

`tools/AccessoryTextures.java <arrow.png>` draws what 26.4 has no texture for: belt, quiver and the eye next to a slot.

`tools/SaddlebagTextures.java` draws saddlebags: the icon and the sheet for horses and camels, each with the cloth that is dyed.

`tools/RawBlockPatterns.java <26.4 client.jar>` paints the patterns of raw ore blocks, `tools/SpawnEggs.java` the spawn eggs that 26.4
does not have, `tools/CampTextures.java <26.4 client.jar>` cushions, the straw bed, the explorer maps and their marks.

`tools/RepairKitTextures.java` draws the repair kits and the sheet of their model.

`tools/ModernTextures.java` copies the textures of 26.4 for the content of 1.7.10 into `resources/modern_textures`, a
resource pack that the `textures` module turns on, and the font and the spawn eggs into the assets of the mod. For
screens it puts the sprites of 26.4 into the sheets of 1.7.10. It needs both game jars:
`java tools/ModernTextures.java <1.7.10 client.jar> <26.4 client.jar>`. Textures that only our own content uses stay in
`assets/retromcrenewed`.

## Sounds

Music, records and all other sounds of 10 KB and more are not the files of 26.4, but smaller copies with 32 kHz and the lowest
quality of Vorbis; without this the jar has 244 MB instead of less than 100. Compress new ones the same way, always from the
original of 26.4 and never from a copy, and keep the number of channels (records and sounds with a place are mono):
`ffmpeg -i <original.ogg> -vn -map_metadata -1 -ar 32000 -c:a libvorbis -flags +qscale -global_quality -118 <copy.ogg>`.
ffmpeg ignores `-q:a -1`. `SoundFormatTest` finds music and records that were forgotten.
