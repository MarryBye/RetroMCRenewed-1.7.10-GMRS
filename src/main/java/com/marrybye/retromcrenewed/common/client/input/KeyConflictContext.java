package com.marrybye.retromcrenewed.common.client.input;

/**
 * Execution context for a key binding (analogous to Forge / NonConflictKeys 1.20+). Bindings in non-overlapping
 * contexts (e.g. {@link #IN_GAME} vs {@link #GUI}) never conflict and can safely share the same physical key.
 */
public enum KeyConflictContext {

    /** Active both in-world and inside GUIs; conflicts with every context. */
    UNIVERSAL,
    /** Active only when no GUI screen is open. */
    IN_GAME,
    /** Active only while a GUI screen is open. */
    GUI;

    public boolean isActive(boolean inGui) {
        switch (this) {
            case IN_GAME:
                return !inGui;
            case GUI:
                return inGui;
            case UNIVERSAL:
            default:
                return true;
        }
    }

    public boolean conflicts(KeyConflictContext other) {
        if (other == null) return true;
        return this == UNIVERSAL || other == UNIVERSAL || this == other;
    }
}
