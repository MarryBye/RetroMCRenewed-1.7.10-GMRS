---
name: gamepad-testing
description: Mandatory gamepad UI and input verification workflow for RetroMC Renewed. Use whenever adding, modifying, or testing any GUI screen, container, config screen, or control mechanic to verify full reachability, comfort, and glyph parity across Xbox, PlayStation, and Steam Deck simulated controllers.
---

# Gamepad UI & Input Testing Workflow

Every new or modified GUI in RetroMC Renewed **MUST** be verified in Gamepad mode in addition to Keyboard & Mouse mode before marking a task complete.

## Mandatory Checklist for Every GUI

1. **Reachability (Zero Unreachable Controls)**:
   - Open the screen with `InputModeManager.virtualGamepad()` connected.
   - Confirm `GamepadGuiNavigator.collectTargets(screen)` discovers every interactive control (buttons, toggles, sliders, slots, tabs, modal buttons).
   - Navigate with D-Pad / Left Stick (`DPAD_UP`, `DPAD_DOWN`, `DPAD_LEFT`, `DPAD_RIGHT`) and confirm focus moves smoothly without getting stuck or skipping controls.
   - For multi-panel screens (such as `MbConfigScreen` or `GuiInventory` with `InventoryTabs`), verify `LB / RB` (`L1 / R1`) switches panels or tabs cleanly.
   - For scrollable lists, verify Right Stick scrolling moves through off-screen rows.

2. **Activation & Back Flow**:
   - Press `SOUTH` (`A` / `✕`) on focused elements and verify the expected action executes (button press, toggle flip, slot pickup/place).
   - Press `EAST` (`B` / `○`) and verify the screen closes cleanly (or closes an open modal first without leaving the screen stuck).

3. **Multi-Device Profile Verification**:
   - Simulate all three controller families via `InputModeManager.virtualGamepad().connect(...)`:
     - **Xbox**: `"Xbox Wireless Controller"` -> `A/B/X/Y`, `LB/RB/LT/RT`
     - **PlayStation**: `"DualSense Wireless Controller"` -> `✕/○/□/△`, `L1/R1/L2/R2`
     - **Steam Deck**: `"Steam Deck Controller"` -> `A/B/X/Y`, `L1/R1/L2/R2`
   - Verify the bottom prompt bar and focus ring render cleanly without overlapping buttons or clipping off-screen.

4. **Auto-Switching Hygiene**:
   - Verify pressing a gamepad button switches `InputModeManager.mode()` to `GAMEPAD` and shows prompts/focus ring.
   - Verify moving the mouse or pressing a keyboard key switches back to `KEYBOARD_MOUSE` and hides the focus ring/prompt bar immediately.

5. **Custom Screens Must Implement `IGamepadNavigable`**:
   - Any new custom screen that does not rely purely on vanilla `GuiButton`s (e.g. `common.ui` screens or custom drawn widgets) must implement `IGamepadNavigable` so every custom widget is reachable by gamepad.

6. **Visual Perfectionism & Modded GUI Parity**:
   - Gamepad button prompts MUST render real pixel-art button sprites (`gamepad_icons.png`), separated as compact pills neatly positioned at the bottom with **zero overlap** against titles, breadcrumbs, or footer buttons.
   - Verify gamepad navigation and slot clicking not only on vanilla & RetroMC Renewed screens, but also on complex third-party modded GUIs (e.g. **Thaumcraft 4**, **Botania**, **IndustrialCraft 2**) in Environment C.
   - Run the full gamepad verification cycle after every update that touches any UI or input code.
