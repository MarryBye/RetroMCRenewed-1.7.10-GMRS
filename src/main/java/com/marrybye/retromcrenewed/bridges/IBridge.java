package com.marrybye.retromcrenewed.bridges;

/**
 * Connects things that do not know each other: two modules, or this mod and another mod. A bridge knows both, so that
 * neither depends on the other: it gives the content of one to a registry or a hook of the other, or listens to an
 * event for both.
 */
@FunctionalInterface
public interface IBridge {

    /** After all modules have registered their content. */
    void connect();

    /** After the modules have done the same, for what other mods read at that time. */
    default void init() {}

    /** After all mods have registered their content. */
    default void complete() {}
}
