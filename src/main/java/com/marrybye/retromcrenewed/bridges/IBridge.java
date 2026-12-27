package com.marrybye.retromcrenewed.bridges;

/**
 * Connects modules that do not know each other. A bridge knows both, so that neither depends on the other: it gives the
 * content of one to a registry or a hook of the other, or listens to an event for both.
 */
public interface IBridge {

    /** After all modules have registered their content. */
    void connect();
}
