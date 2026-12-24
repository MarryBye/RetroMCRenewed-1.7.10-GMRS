package com.marrybye.retromcrenewed.modules.commands;

/** Hears how a command has ended, for execute store and for command blocks. */
public interface ResultCallback {

    ResultCallback EMPTY = (success, result) -> {};

    void onResult(boolean success, int result);

    default ResultCallback and(ResultCallback other) {
        if (this == EMPTY) return other;
        if (other == EMPTY) return this;
        return (success, result) -> {
            onResult(success, result);
            other.onResult(success, result);
        };
    }
}
