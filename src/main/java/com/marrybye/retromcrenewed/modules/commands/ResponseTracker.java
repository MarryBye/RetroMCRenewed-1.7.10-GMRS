package com.marrybye.retromcrenewed.modules.commands;

import java.util.function.Function;
import java.util.function.IntFunction;

import net.minecraft.util.IChatComponent;

import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.SimpleCommandExceptionType;

/**
 * Counts what a command has changed, and picks the text for one or for several targets. CommandResponseTracker in 26.4.
 */
public final class ResponseTracker<E> {

    private int totalValue;
    private E onlyElement;
    private int elementCount;
    private E onlyNonZeroElement;
    private int nonZeroElementCount;

    public void track(E element, int value) {
        this.totalValue += value;
        this.onlyElement = ++this.elementCount == 1 ? element : null;
        if (value != 0) this.onlyNonZeroElement = ++this.nonZeroElementCount == 1 ? element : null;
    }

    public void track(E element, boolean value) {
        track(element, value ? 1 : 0);
    }

    public void track(E element) {
        track(element, 1);
    }

    public int totalValue() {
        return this.totalValue;
    }

    /** The text for all targets, also for those where nothing has happened: for errors. */
    public <R> R forAll(Function<E, R> single, IntFunction<R> multiple) {
        return this.onlyElement != null ? single.apply(this.onlyElement) : multiple.apply(this.elementCount);
    }

    public int sendFeedback(CommandSource source, boolean broadcast, Function<E, IChatComponent> single,
        IntFunction<IChatComponent> multiple) {
        source.sendSuccess(
            this.onlyNonZeroElement != null ? single.apply(this.onlyNonZeroElement)
                : multiple.apply(this.nonZeroElementCount),
            broadcast);
        return this.totalValue;
    }

    public int sendFeedback(CommandSource source, boolean broadcast, SimpleCommandExceptionType onZero,
        Function<E, IChatComponent> single, IntFunction<IChatComponent> multiple) throws CommandSyntaxException {
        if (this.nonZeroElementCount == 0) throw onZero.create();
        return sendFeedback(source, broadcast, single, multiple);
    }
}
