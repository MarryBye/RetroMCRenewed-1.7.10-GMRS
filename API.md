# API

The package `com.marrybye.retromcrenewed.api` is for other mods; everything else can change without notice.
Compile against the `-dev` jar and guard every use with `Loader.isModLoaded("retromcrenewed")` and
`ModAPIManager.INSTANCE.hasAPI("RetroMCRenewed|VillageAPI")`, in a class of its own, so that your mod still loads without
this one or with a version from before the API. Declare `after:retromcrenewed` in `@Mod`.

| When | What |
| --- | --- |
| `init` | register professions and buildings, `VillageApi.excludeVillagers` (on both sides) |
| running server | everything else in `VillageApi` |

## Clickable chat

`com.marrybye.retromcrenewed.api.chat.ClickableText` makes text for the chat that runs or suggests a command, copies a
value, or leads to a place like the coordinates of `/locate`. Ordinary click events of Minecraft work as well.

```java
player.addChatMessage(ClickableText.run(new ChatComponentText("[Home]"), "/home", null));
player.addChatMessage(ClickableText.coordinates(100, "~", -200));
```

## Raids

```java
// Once a second while your raid runs. False: another raid is running here or was refused.
boolean running = VillageApi.raid(world, "mymod", x, y, z, 64, true);
// When it is over; true lets the villagers celebrate.
VillageApi.endRaid(world, "mymod", x, y, z, true);
```

- The village is under raid: villagers hide in the houses. They stay vulnerable, and the attackers and the outcome are
  yours. With `active = false` the attackers are still on their way and the villagers gather at the bell.
- A raid that is not refreshed for `VillageRaid.TIMEOUT_TICKS` (200) ends by itself. It is not saved; refresh it again
  after loading.
- `VillageApi.isUnderRaid` and `getRaid` also know the illager raids, whose source is `VillageRaid.ILLAGERS`.
- `VillageRaidEvent.Start` can be canceled, `VillageRaidEvent.End` tells the outcome. Both are on the Forge event bus.
- `startIllagerRaid` starts a raid as Bad Omen does, `alarmVillagers` lets villagers hide for a short time.

## Reputation and prices

```java
VillageApi.addReputation(world, x, y, z, 32, player.getUniqueID(), GossipType.MINOR_POSITIVE, 25);
int reputation = VillageApi.getReputation(villager, player.getUniqueID());
```

Gossip has the limits and the decay of 26.4. For discounts of another kind handle `VillagerPriceEvent` and call
`addToPrice`; the event is fired whenever the prices for a customer are calculated.

## Professions

```java
VillagerProfession.builder("mymod:beekeeper")
    .title("Beekeeper")
    .texture(new ResourceLocation("mymod", "textures/entity/villager/beekeeper.png"))
    .workstations("mymod:beehive")
    .trade(1, TradeOffers.fixed(new ItemStack(Items.emerald), null, new ItemStack(MyItems.honey, 3), 12, 1, 0.05F))
    .trade(2, (villager, biome, level, random) -> createHoneyOffer(random))
    .register();
```

Unemployed villagers take the profession at its workstation. Every level unlocks up to two offers of its pool. A villager
number of the Forge registry can be tied to the profession with `legacyId`; mods that only use that registry need nothing
at all.

The name is translated with the key `entity.Villager.mymod.beekeeper` (id in lower case, a dot for the colon), with `title` as
the fallback.

## Buildings

```java
VillageBuilding.builder(new ResourceLocation("mymod", "village/apiary"))
    .styles(VillageStyle.PLAINS, VillageStyle.TAIGA)
    .weight(2)
    .limit(1)
    .register();
```

The shape is a structure file of modern Minecraft at `assets/mymod/structures/village/apiary.nbt`, saved with a structure
block:

- One jigsaw block at the entrance faces the street; its name is `minecraft:building_entrance`. Its lowest layer replaces
  the ground.
- Further jigsaw blocks place villagers and animals from the pools of the village, for example
  `minecraft:village/plains/villagers` with the target `minecraft:bottom`.
- Vanilla blocks are translated to 1.7.10. For blocks of mods write `mymod:name` with the block state property `meta` into
  the file.

## Repair kits

The anvil repairs with kits of wood, stone, iron, gold, diamond and netherite; a kit works on its own level and all below it.
The level of an item is found by its material, by what the anvil of the game takes for it, or by its durability. Things that
are not repairable (`Item.isRepairable()`) need no kit. If the guess is wrong, set it on both sides while the game starts:

```java
RepairableItems.set(MyItems.steelSword, RepairLevel.DIAMOND);
RepairableItems.set(MyItems.battery, null); // no kit repairs it
```

`AnvilUpdateEvent` and `AnvilRepairEvent` of Forge work as usual and come before the rules of this mod; the base cost is
always 0 and there is no limit of 40 levels.

## Recipes in EMI

EMI is part of this mod. Its API is in `api.emi`, with the same names as in modern versions; the classes of Minecraft that
1.7.10 lacks, such as `Text`, are in `api.emi.shim`. A class with `@EmiEntrypoint` is found by itself:

```java
@EmiEntrypoint
public class MyEmiPlugin implements EmiPlugin {

    public static final EmiRecipeCategory CRUSHING = new EmiRecipeCategory(
        new ResourceLocation("mymod", "crushing"), EmiStack.of(MyBlocks.crusher));

    @Override
    public void register(EmiRegistry registry) {
        registry.addCategory(CRUSHING); // its name is emi.category.mymod.crushing
        registry.addWorkstation(CRUSHING, EmiStack.of(MyBlocks.crusher));
        for (CrusherRecipe recipe : CrusherRecipes.all()) registry.addRecipe(new CrushingEmiRecipe(recipe));
        // Fills recipes into the container.
        registry.addRecipeHandler(ContainerCrusher.class, new CrusherRecipeHandler());
        // Only for windows that EMI cannot see by itself: slots and buttons beside a screen are found without it.
        registry.addExclusionArea(GuiCrusher.class, (gui, areas) -> areas.accept(gui.getTankArea()));
    }
}
```

A recipe extends `BasicEmiRecipe`. EMI only loads the class on the client. An id that begins with `/` marks a recipe that the
game itself does not know.

## Ores, loot and spawns

`api.info` tells players where things come from. It works on both sides, needs no EMI, and is used in `init`:

```java
OreDeposits.add(OreDeposit.of(MyBlocks.tinOre, 20, 60).veins(8, 6).dimensions(0));
MobDrops.add(EntityBat.class, MobDrop.of(new ItemStack(MyItems.wing)).count(0, 2).looting(1).chance(0.5F));
MobSpawns.add(MobSpawn.of(EntityMimic.class).place("spawn.mymod.dungeon").group(1, 1));
LootSources.add(LootSource.ofChest("mymod.tower", () -> new ItemStack(Blocks.chest), MyLoot::fillTower));
```

- `MobDrops.add` also drops the items; `MobDrops.describe` only tells about those that something else drops. What the class of a mob drops by itself, what it wears, and the spawn lists of biomes are
  found without any of this, and so are the chests of `ChestGenHooks` and the trades of villagers.
- `MobKinds` is for mobs of one class that drop different things.
- `LootSource` is asked a few thousand times for its chances. Its name is `loot.<id>` in the language files.
