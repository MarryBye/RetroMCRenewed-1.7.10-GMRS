---
name: porting-parity
description: >-
  Mandatory source-level parity verification workflow when porting features,
  mechanics, textures, models, loot, or worldgen from modern Minecraft (26.4)
  or another mod into any 1.7.10-GMRS mod. Documents the exact `ref/` source
  layout and decompilation workflow. Use before writing code and before
  finishing any port.
---

# Porting Parity Verification (Minecraft 26.4 & Mod Backports)

When porting any feature from modern Minecraft (26.4) or another mod into 1.7.10, **never rely on memory**. Always verify directly against the original source code, assets, and data files stored inside this repository's `ref/` directory.

## Standard `ref/` Folder Layout (Inside This Repository)

Keep `/ref/` in `.gitignore` so Mojang/reference files are **never committed**. Copy the prepared `ref/` directory across mod repositories (or rebuild it from `ref/client.jar` + `ref/server.jar` via `./scripts/decompile-ref.ps1`):

```text
ref/
├── client.jar              # Deobfuscated Minecraft 26.4 client jar (contains all client, common, and server classes)
├── server.jar              # Official Minecraft 26.4 bundler server jar (contains bundled server jar + runtime libraries)
├── version.json            # Extracted version metadata (id, protocol_version, pack_version, java_version)
├── README.md               # Quick search cheatsheet
├── src/                    # Full Vineflower-decompiled Java source tree (~7,500+ .java files)
│   ├── net/minecraft/      # Blocks, items, entities, AI, worldgen, client renderers, dedicated server, etc.
│   └── com/mojang/         # Blaze3D, math, serialization, auth, Realms helpers
├── assets/
│   └── minecraft/          # Textures, models, blockstates, sounds, shaders, localization (en_us.json, etc.)
└── data/
    └── minecraft/          # Recipes, loot_table, tags, worldgen, structures, enchantments, advancements
```

### Quick Search Commands (PowerShell)

```powershell
# Find a 26.4 class by name
Get-ChildItem -Recurse -Filter "*SnowLayer*.java" ref/src | ForEach-Object { $_.FullName }

# Search inside decompiled 26.4 Java sources
Get-ChildItem -Recurse -Filter "*.java" ref/src/net/minecraft/world/entity | Select-String "Rabbit"

# Search 26.4 data JSONs (recipes, loot tables, tags, worldgen)
Get-ChildItem -Recurse -Filter "*rabbit*" ref/data/minecraft | ForEach-Object { $_.FullName }
```

### Rebuilding `ref/` from `client.jar` and `server.jar`

If `ref/src/`, `ref/assets/`, or `ref/data/` is missing, run the included script from the repository root:

```powershell
powershell -ExecutionPolicy Bypass -File .agents/skills/porting-parity/scripts/decompile-ref.ps1
```

It extracts `assets/`, `data/`, and `version.json` from `ref/client.jar`, extracts the bundled server libraries from `ref/server.jar` (plus any server-only classes), and decompiles everything into `ref/src/` with Vineflower.

> **Workspace boundary:** Never search outside this repository for other mods or source trees unless explicitly instructed by the user.

## Mandatory 5-Step Porting Checklist

### 1. Read the Original Source & Data First
Before writing code:
- Locate and read the exact reference class(es) in `ref/src/` (or the mod's designated reference sources inside this repo): block, item, entity, AI goals, container, renderer, recipe, worldgen, skill, or network packet.
- Inspect matching data JSONs in `ref/data/` (recipes, loot tables, tags) and assets in `ref/assets/` (models, textures, sounds, lang files).
- Record exact numbers: hardness, resistance, harvest level, stack size, durability, damage, cooldowns, tick intervals, exhaustion/saturation, probabilities, bounding boxes, sound events, particles, and NBT keys.

### 2. Enforce Project Rules (`AGENTS.md`)
- **Dependencies:** Connect external mod dependencies strictly via JitPack or Maven (or use reflection / `Loader.isModLoaded` / `@Pseudo` mixins when the project forbids extra dependencies).
- **Conserve Block & Item IDs:** Reuse the repository's shared block/item/metadata/variant systems instead of allocating standalone IDs for purely decorative variants.
- **Strict Client/Server Separation:** Keep client code isolated in `client` packages; never call `@SideOnly(Side.CLIENT)` methods from common code.
- **Localization & Creative Order:** Update all language files supported by the repository and creative tab ordering if applicable.
- **Texture Format:** Ensure PNGs are RGBA or indexed palette (no greyscale/RGB with `tRNS` chunks) and animated strips have `.mcmeta`.

### 3. Document Unavoidable 1.7.10 Divergences
When a 1.7.10 engine limit prevents exact parity:
- Implement the closest faithful approximation.
- Add a concise English comment stating which original class/method it follows and why 1.7.10 differs.

### 4. Side-by-Side Parity Audit Before Finishing
Compare the implementation line-by-line against `ref/src/`, `ref/assets/`, and `ref/data/` (or the target mod's reference sources):
- [ ] **Numbers & Formulas:** Health, armor, damage, speed, durations, exhaustion, saturation, loot weights, XP, and recipes match the original.
- [ ] **Visuals & Audio:** Model proportions, textures, 1st/3rd-person animations, particles, and sounds match the original.
- [ ] **Edge Cases:** Offhand/mainhand interaction, waterlogging, silk touch, fortune, dispensers, pistons, world reload persistence, and dedicated server multiplayer sync.
- [ ] **Vanilla Compatibility:** Provide a config toggle whenever a port alters vanilla 1.7.10 behavior.

### 5. Mandatory In-Game Verification
Run the `ingame-testing` skill:
- Pass `./gradlew spotlessApply test`.
- Verify in-game on Client, Dedicated Server, and 2-player Multiplayer, capturing and inspecting screenshots to confirm visual fidelity against the original.
