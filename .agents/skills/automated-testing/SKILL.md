---
name: automated-testing
description: >-
  Mandatory automated test coverage and regression workflow for any 1.7.10-GMRS
  Minecraft mod. Use whenever adding a feature, port, mechanic, bug fix, or
  touching untested code so fast automated tests always cover logic, worldgen,
  biomes, spawn rates/caps, structures, blocks, items, bags/containers, GUIs,
  entities, and mob AI.
---

# Automated Testing & Regression Coverage

Every feature, port, addition, and bug fix **must** have automated tests in addition to in-game test scenarios (`ingame-testing`). Fast automated tests catch regressions immediately without waiting for slow manual checks.

## Hard Rules

1. **No feature or port ships without tests.** Whenever you add or change behavior, add or update automated tests covering the new logic and edge cases.
2. **Every bug fix gets a regression test.** Reproduce the failing condition in an automated test (before or alongside the fix) so the bug can never silently return.
3. **Do not write speculative tests for old untouched code.** Add tests when implementing a new feature/port or when fixing a confirmed bug (where the intended behavior is clear and verified).
4. **Update and run tests after every change.** Execute `./gradlew spotlessApply test` after adding or updating tests and fix any failure before moving on or running in-game verification.
5. **Keep tests fast and deterministic.** Use fixed seeds, pure Java helpers where possible, and headless JUnit tests so the suite finishes in seconds.

## What Must Be Covered

Test every layer affected by a change:

| Area | What to Verify |
|------|----------------|
| **Worldgen & Biomes** | Deterministic noise/seed output, biome weights and distribution shares, cold/rare biome sizes, chunk-boundary safety (no cascading population). |
| **Spawning (Rates & Caps)** | Mob spawn weights per biome, spawn eligibility rules (light, ground, weather, fluid), spawn caps, replacement/variant probabilities. |
| **Structures & Loot** | Generation bounds, piece counts/connections, chest loot pools and weights, explorer map target resolution, NBT persistence. |
| **Blocks & Interactions** | Metadata/state round-trips, hardness/resistance/drops, placement & replacement rules (e.g., snow layers, waterlogging), redstone/tick behavior, shape/variant mappings. |
| **Items, Bags & Containers** | Slot counts and limits, nested-storage prevention, upgrade recipes, durability/cooldowns, NBT save/load, inventory sorting/dragging rules. |
| **GUIs & Interfaces** | Slot layouts/coordinates, panel positioning & clipping, pagination/scrolling, option/config screen wiring, localization keys present in all languages. |
| **Entities & Mob AI** | Stats/attributes, feeding/saturation/damage formulas, targeting & AI task conditions, death/drop/restore flows, sync packet serialization. |
| **Mod Integrity & Compat Overrides** | Architecture/dependency boundaries (Forge + UniMixins only), server-side safety (no `@SideOnly(Side.CLIENT)` calls in common code), mixin lists, texture formats, language completeness, and conflict overrides for Angelica, Hodgepodge, ArchaicFix, BugTorch, CoreTweaks, and FoamFix. |

## Test Design Guidelines

1. **Place tests under `src/test/java/`** mirroring the production package structure (`<pkg>/<Feature>Test.java`).
2. **Test the contract, not implementation trivia.** Prefer asserting outcomes, invariants, distributions (with seeded `Random`), and round-trip NBT/serialization rather than private field names.
3. **Extract testable logic when needed.** If gameplay code is tightly coupled to `Minecraft` / `World` globals, pull the pure calculation (formulas, layout math, biome weights, filters, NBT readers/writers) into a small static or helper method so JUnit can exercise it directly.
4. **Combine with `ingame-testing`.** Automated tests verify math, data, rules, and invariants quickly; in-game scripted scenarios (`run/client/bench/scenarios/`) verify rendering, input, dedicated server loading, and 2+ player multiplayer sync.

## Completion Checklist

- [ ] Added/updated unit tests for the new feature, port, or bug fix.
- [ ] Added/updated unit tests for the new feature, port, or confirmed bug fix (no speculative tests for old untouched code).
- [ ] Seeded/deterministic assertions for any worldgen, biome, structure, or spawn-rate change.
- [ ] `./gradlew spotlessApply test` passes with zero failures.
- [ ] Followed up with `ingame-testing` for client, dedicated server, and multiplayer verification.
