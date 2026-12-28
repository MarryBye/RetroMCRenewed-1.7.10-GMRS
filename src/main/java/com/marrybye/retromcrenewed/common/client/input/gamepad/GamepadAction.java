package com.marrybye.retromcrenewed.common.client.input.gamepad;

import net.minecraft.client.Minecraft;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.ScreenShotHelper;

/** What the buttons of a gamepad do in the world. Players can change the buttons; the names are saved. */
public enum GamepadAction {

    JUMP("movement", "key.jump", Use.HOLD, GamepadBinding.of(GamepadButton.SOUTH)),
    SNEAK("movement", "key.sneak", Use.SWITCH, GamepadBinding.of(GamepadButton.RS)),
    SPRINT("movement", "key.sprint", Use.HOLD, GamepadBinding.of(GamepadButton.LS)),
    ATTACK("gameplay", "key.attack", Use.HOLD, GamepadBinding.of(GamepadButton.RT)),
    USE("gameplay", "key.use", Use.HOLD, GamepadBinding.of(GamepadButton.LT)),
    INVENTORY("inventory", "key.inventory", Use.CLICK, GamepadBinding.of(GamepadButton.NORTH)),
    SWAP_OFFHAND("inventory", "key.retromcrenewed.swapOffhand", Use.CLICK, GamepadBinding.of(GamepadButton.WEST)),
    DROP("inventory", "key.drop", Use.CLICK, GamepadBinding.of(GamepadButton.DPAD_DOWN)),
    PICK_BLOCK("gameplay", "key.pickItem", Use.CLICK, GamepadBinding.of(GamepadButton.DPAD_UP)),
    HOTBAR_PREV("inventory", "retromcrenewed.gamepad.hotbar_prev", Use.OWN, GamepadBinding.of(GamepadButton.LB)) {

        @Override
        void run(Minecraft mc) {
            mc.thePlayer.inventory.changeCurrentItem(1);
        }
    },
    HOTBAR_NEXT("inventory", "retromcrenewed.gamepad.hotbar_next", Use.OWN, GamepadBinding.of(GamepadButton.RB)) {

        @Override
        void run(Minecraft mc) {
            mc.thePlayer.inventory.changeCurrentItem(-1);
        }
    },
    /** The game asks for this key only while it handles the keyboard. */
    PERSPECTIVE("misc", "key.togglePerspective", Use.OWN, GamepadBinding.of(GamepadButton.DPAD_LEFT)) {

        @Override
        void run(Minecraft mc) {
            mc.gameSettings.thirdPersonView = (mc.gameSettings.thirdPersonView + 1) % 3;
        }
    },
    CHAT("misc", "key.chat", Use.CLICK, GamepadBinding.of(GamepadButton.DPAD_RIGHT)),
    PAUSE("misc", "retromcrenewed.gamepad.pause", Use.OWN, GamepadBinding.of(GamepadButton.START)) {

        @Override
        void run(Minecraft mc) {
            mc.displayInGameMenu();
        }
    },
    PLAYER_LIST("misc", "key.playerlist", Use.HOLD, GamepadBinding.of(GamepadButton.BACK)),
    SCREENSHOT("misc", "key.screenshot", Use.OWN, GamepadBinding.chord(GamepadModifier.LT, GamepadButton.BACK)) {

        @Override
        void run(Minecraft mc) {
            IChatComponent saved = ScreenShotHelper
                .saveScreenshot(mc.mcDataDir, mc.displayWidth, mc.displayHeight, mc.getFramebuffer());
            mc.ingameGUI.getChatGUI()
                .printChatMessage(saved);
        }
    },
    CRAWL("movement", "key.retromcrenewed.toggle_crawling", Use.HOLD,
        GamepadBinding.chord(GamepadModifier.LT, GamepadButton.RS)),
    SPYGLASS("gameplay", "key.retromcrenewed.spyglass", Use.HOLD,
        GamepadBinding.chord(GamepadModifier.LT, GamepadButton.DPAD_UP)),
    /** As with Shift, but into the worn storages if they take it. */
    QUICK_MOVE("inventory", "retromcrenewed.gamepad.quick_move", Use.SLOT, GamepadBinding.of(GamepadButton.WEST)),
    /** Into the other inventory, even if a worn storage would take it. */
    MOVE_PAST_BAGS("inventory", "retromcrenewed.gamepad.move_past_bags", Use.SLOT,
        GamepadBinding.chord(GamepadModifier.LT, GamepadButton.WEST)),
    SORT("inventory", "key.retromcrenewed.sort", Use.SLOT, GamepadBinding.of(GamepadButton.BACK)),
    SLOT_OFFHAND("inventory", "retromcrenewed.gamepad.slot_offhand", Use.SLOT, GamepadBinding.of(GamepadButton.LS)),
    RECIPES("inventory", "retromcrenewed.gamepad.recipes", Use.SLOT, GamepadBinding.of(GamepadButton.RT)),
    USES("inventory", "retromcrenewed.gamepad.uses", Use.SLOT,
        GamepadBinding.chord(GamepadModifier.LT, GamepadButton.RT)),
    /** As long as it is held. */
    COMPARE("inventory", "key.retromcrenewed.compare", Use.SLOT, GamepadBinding.of(GamepadButton.LT)),
    SLOT_DROP("inventory", "retromcrenewed.gamepad.slot_drop", Use.SLOT, GamepadBinding.of(GamepadButton.RS)),
    SLOT_DROP_ALL("inventory", "retromcrenewed.gamepad.slot_drop_all", Use.SLOT,
        GamepadBinding.chord(GamepadModifier.LT, GamepadButton.RS)),
    OPEN_BAG("inventory", "key.retromcrenewed.open_bag", Use.CLICK,
        GamepadBinding.chord(GamepadModifier.LT, GamepadButton.NORTH));

    enum Use {
        /** Holds the key of this name as long as the button. */
        HOLD,
        /** Holds the key until the button is pressed again. */
        SWITCH,
        /** Presses the key once. */
        CLICK,
        /** Has no key. */
        OWN,
        /** Only in screens, for the slot below the cursor. */
        SLOT
    }

    private final String category;
    private final String translationKey;
    final Use use;
    private final GamepadBinding defaultBinding;

    /** @param translationKey also the name of the key */
    GamepadAction(String category, String translationKey, Use use, GamepadBinding defaultBinding) {
        this.category = "key.categories." + category;
        this.translationKey = translationKey;
        this.use = use;
        this.defaultBinding = defaultBinding;
    }

    void run(Minecraft mc) {}

    /** Actions of screens may have the same button as those of the game itself. */
    public boolean overlaps(GamepadAction other) {
        return (this.use == Use.SLOT) == (other.use == Use.SLOT);
    }

    public String category() {
        return this.category;
    }

    public String translationKey() {
        return this.translationKey;
    }

    public GamepadBinding defaultBinding() {
        return this.defaultBinding;
    }
}
