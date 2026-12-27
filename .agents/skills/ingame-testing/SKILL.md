---
name: ingame-testing
description: >-
  Mandatory in-game testing workflow for any 1.7.10-GMRS Minecraft mod (client
  startup, dedicated server startup, 2+ player multiplayer sync, scripted test
  scenarios, screenshots and visual inspection). Use after implementing any
  feature, port, or bug fix before marking the task complete.
---

# In-Game Testing & Verification Workflow

Never treat a feature, port, or bug fix as complete after compiling or running unit tests alone. Every change **must** be verified directly in the running game before moving on to the next item.

## Hard Rules

1. **Stay strictly inside this repository.** Use only `run/client` and `run/server` (or another subfolder inside `run/` if an alternate client configuration is needed) within the current workspace. Never create test clients elsewhere on the PC or touch other mod folders without explicit user permission.
2. **Never rebuild while `runServer` is running.** Stop the dedicated server before running `./gradlew build`, `compileJava`, or `runClient` with changed code, because the server reads classes and assets from the built jar.
3. **Keep the repository clean after runs.** Restore any tracked files modified unintentionally by a test run, and remove temporary test bench jars (`run/client/mods/modbench.jar`) before building release artifacts.
4. **Preserve reusable scenarios.** Keep useful repeatable test scripts under `run/client/bench/scenarios/` so regression checks can be re-run without recreating them. Clean up only one-off throwaway scripts, temporary worlds, and stale logs.
5. **Fix-and-retest gate:** If ANY check produces a crash, exception in logs, desync, broken GUI, or visual defect in screenshots — fix it immediately and re-run the test until it passes cleanly. Only then move to the next item.

## Mandatory Verification Matrix

**Full test cycle after every update:** After EVERY cycle of changes (feature, port, refactor, UI tweak, or bug fix), execute the complete verification cycle — never skip steps or rely on partial checks.

Run every applicable check in **ALL THREE required environments**:
- **Environment A (Clean Baseline):** Forge 10.13.4.1614 + UniMixins 0.3.2 + this mod only (`run/client`, `run/server`). Confirms zero accidental hard dependencies on compat/performance mods.
- **Environment B (Full Compat / Performance Stack):** Forge 10.13.4.1614 + UniMixins 0.3.2 + **Angelica + GTNHLib + Hodgepodge + ArchaicFix + BugTorch + CoreTweaks + FoamFix** (prepared inside `run/client-compat/` or via `runClient21` + compat jars inside `run/`). Confirms zero mixin conflicts, proper feature priority (our mod overrides conflicting features of other mods), and identical gameplay/UI behavior.
- **Environment C (Popular Major Content Mods):** Forge 10.13.4.1614 + UniMixins 0.3.2 + major content mods such as **Thaumcraft 4, Botania, and IndustrialCraft 2** (with their own complex GUIs, biomes, worldgen, Baubles integration, and machines). Confirms full worldgen/biome/GUI/Baubles compatibility and verifies that **Gamepad navigation** works seamlessly across third-party modded screens too.

The mod MUST remain strictly standalone (depending only on Minecraft 1.7.10, Forge 10.13.4.1614, and UniMixins 0.3.2) so Environment A never breaks.

## UI Perfectionism & Vanilla-Style Standard

- **Inspect every screenshot critically like a perfectionist designer.** Never accept clipped text, misaligned borders, inconsistent icon sizing, or awkward spacing.
- **Zero accidental UI overlap:** Permanent HUD elements, titles, breadcrumbs, buttons, and gamepad prompt pills MUST NEVER overlap one another. (Transient hover popups such as trinket slots that appear on hover and vanish on mouse-out are intentional and acceptable.)
- **Stay faithful to vanilla Minecraft aesthetics:** Match vanilla bevels, slot frames (`#373737` / `#8B8B8B` / `#FFFFFF`), panel tones (`#C6C6C6`), and use crisp pixel-art sprites instead of crude text boxes whenever icons belong.
- **Iterate until spotless:** If any screenshot shows an overlap, visual glitch, or sub-par alignment, fix it immediately and re-shoot before presenting results to the user.

| # | Check | How | Pass Criteria |
|---|-------|-----|---------------|
| 1 | **Format, Static & Unit Tests** | `./gradlew spotlessApply test` | Zero formatting errors; all architecture, server-side, mixin, language, texture, override, and unit tests pass. |
| 2 | **Client Startup & World (Env A & B)** | `./gradlew runClient` & compat stack launch + scenario script | Game boots to main menu, creates/loads test worlds, zero crashes or unexpected exceptions in `fml-client-latest.log`; compat overrides log cleanly in Env B. |
| 3 | **Dedicated Server Startup** | `./gradlew runServer` | Server boots with `run/server/eula.txt`, generates/loads `world`, logs `Done (...)! For help, type "help" or "?"`, shuts down cleanly via `stop`. Zero client-only class crashes. |
| 4 | **Multiplayer Sync (2+ Players)** | `runServer` + `./gradlew runClient --username=PlayerA` + `./gradlew runClient --username=PlayerB` | Both players join `127.0.0.1:25565` from this same workspace. Player A performs the action (equips items/armor, places/interacts with blocks, uses skills/items, spawns/interacts with mobs). Player B sees the exact same state, confirmed by both data output and screenshots. |
| 5 | **Direct Scenario & Visual Check** | Scripted scenario in `run/client/bench/scenarios/` | Build test platforms/planes, place affected blocks, spawn mobs, teleport camera, interact with GUIs, capture screenshots, and **inspect every screenshot with `read_file`**. |
| 6 | **Presentable Visual Showcase for User** | Copy best clean screenshots to the conversation artifact directory (or present in a structured walkthrough artifact) | At the end of every task, show the user clean, well-framed, presentable screenshots demonstrating the finished result of **each implemented item** (not blurry/mid-transition debug shots). |

## Using the Built-In Test Bench (`modbench`)

The test bench is a lightweight, mod-agnostic Nashorn scripting mod (`scripts/Bench.java`) compiled into `run/client/mods/modbench.jar` during testing. It watches `run/client/bench/in.js` and per-player `run/client/bench/in_<Username>.js` (for multiplayer!) and logs output to `run/client/bench/out_<Username>.txt` and `out.txt`.

### 1. Build and install `modbench.jar`

```powershell
powershell -ExecutionPolicy Bypass -File .agents/skills/ingame-testing/scripts/build-bench.ps1
```

This compiles `Bench.java` against `build/rfg/recompiled_minecraft-1.7.10.jar` inside this workspace (zero external downloads or dependencies) and syncs `lib.js` and starter scenarios into `run/client/bench/`.

### 2. Single-player Client Test

1. Clear `run/client/bench/out_Developer.txt` and `in_Developer.js`.
2. Launch `./gradlew runClient` and wait until `out_Developer.txt` contains `READY`.
3. Trigger a scenario:
   ```powershell
   Copy-Item run/client/bench/scenarios/smoke_client.js run/client/bench/in_Developer.js
   ```
4. Wait until `out_Developer.txt` contains `DONE` (or `ERROR`).
5. Inspect every captured PNG in `run/client/bench/screenshots/` with `read_file` and check `run/client/logs/fml-client-latest.log`.

### 3. Dedicated Server & 2-Player Multiplayer Test

All three processes run from **this same workspace**:
1. Ensure `run/server/eula.txt` has `eula=true` and `run/server/server.properties` has `online-mode=false`.
2. Start `./gradlew runServer` and wait for `For help, type "help"` in `run/server/logs/latest.log`.
3. Launch `./gradlew runClient --username=PlayerA` and `./gradlew runClient --username=PlayerB`.
4. Trigger multiplayer scenarios via `in_PlayerA.js` and `in_PlayerB.js` (using `connect("127.0.0.1", 25565)` which performs `FMLClientHandler.instance().setupServerList()` + `connectToServer(...)`).
5. Wait for both players to join (`PlayerA joined the game` / `PlayerB joined the game`), drive server commands (`tp`, `setblock`, `give`, `gamemode`), verify sync logs + screenshots from BOTH clients with `read_file`, then stop clients and send `stop` to the server.

## Reference Helpers in `lib.js`

- `world(name)` — creates/launches a flat Creative world with cheats enabled.
- `connect(host, port)` — connects the client to a dedicated multiplayer server via FML handshake.
- `waitWorld(cb)` — waits until `M.theWorld` and `M.thePlayer` are loaded.
- `platform(w, x0, y, z0, sx, sz, blockName, meta)` — builds a flat test platform.
- `placeRow(w, x0, y, z0, blockNames)` — places blocks in a showcase row.
- `spawn(w, entityName, x, y, z)` — spawns any registered entity.
- `tp(x, y, z, yaw, pitch)` — teleports and aims the player camera (1st/3rd person via `M.gameSettings.thirdPersonView = 0|1|2`).
- `T.shot(name)` — saves PNG to `run/client/bench/screenshots/<name>.png`.
- `step(ticks, fn)` / `srv(ticks, fn)` / `next(0)` / `quit()` — deterministic tick-sequenced test runner.
