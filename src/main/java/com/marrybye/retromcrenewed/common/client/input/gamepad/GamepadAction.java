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
    };

    enum Use {
        /** Holds the key of this name as long as the button. */
        HOLD,
        /** Holds the key until the button is pressed again. */
        SWITCH,
        /** Presses the key once. */
        CLICK,
        /** Has no key. */
        OWN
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
