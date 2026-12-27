package com.marrybye.retromcrenewed.common.client.input.gamepad;

/**
 * Rebindable gamepad gameplay actions with modern console defaults (including trigger-chord support).
 */
public enum GamepadAction {

    JUMP("key.jump", GamepadBinding.of(GamepadButton.SOUTH)),
    SNEAK("key.sneak", GamepadBinding.of(GamepadButton.RS)),
    SPRINT("key.sprint", GamepadBinding.of(GamepadButton.LS)),
    ATTACK("key.attack", GamepadBinding.of(GamepadButton.RT)),
    USE("key.use", GamepadBinding.of(GamepadButton.LT)),
    INVENTORY("key.inventory", GamepadBinding.of(GamepadButton.NORTH)),
    SWAP_OFFHAND("key.retromcrenewed.swapOffhand", GamepadBinding.of(GamepadButton.WEST)),
    DROP("key.drop", GamepadBinding.of(GamepadButton.DPAD_DOWN)),
    PICK_BLOCK("key.pickItem", GamepadBinding.of(GamepadButton.DPAD_UP)),
    HOTBAR_PREV("retromcrenewed.gamepad.hotbar_prev", GamepadBinding.of(GamepadButton.LB)),
    HOTBAR_NEXT("retromcrenewed.gamepad.hotbar_next", GamepadBinding.of(GamepadButton.RB)),
    PERSPECTIVE("key.togglePerspective", GamepadBinding.of(GamepadButton.DPAD_LEFT)),
    CHAT("key.chat", GamepadBinding.of(GamepadButton.DPAD_RIGHT)),
    PAUSE("retromcrenewed.gamepad.pause", GamepadBinding.of(GamepadButton.START)),
    PLAYER_LIST("key.playerlist", GamepadBinding.of(GamepadButton.BACK)),
    SCREENSHOT("key.screenshot", GamepadBinding.chord(GamepadModifier.LT, GamepadButton.BACK));

    private final String translationKey;
    private final GamepadBinding defaultBinding;

    GamepadAction(String translationKey, GamepadBinding defaultBinding) {
        this.translationKey = translationKey;
        this.defaultBinding = defaultBinding;
    }

    public String translationKey() {
        return this.translationKey;
    }

    public GamepadBinding defaultBinding() {
        return this.defaultBinding;
    }
}
