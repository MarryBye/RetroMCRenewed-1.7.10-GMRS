package com.marrybye.retromcrenewed.modules.commands.network;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

import com.marrybye.retromcrenewed.common.network.ModuleChannel;

/** Messages of the module. The server answers in its own thread, because suggestions read entities and worlds. */
public final class CommandsNetwork {

    public static final ModuleChannel INSTANCE = ModuleChannel.create("commands");

    private static final Queue<Runnable> TASKS = new ConcurrentLinkedQueue<>();

    private CommandsNetwork() {}

    public static void init() {
        INSTANCE.toClient(TreeMessage.Handler.class, TreeMessage.class)
            .toServer(TreeRequest.Handler.class, TreeRequest.class)
            .toServer(SuggestionRequest.Handler.class, SuggestionRequest.class)
            .toClient(SuggestionReply.Handler.class, SuggestionReply.class)
            .toServer(SpectatorAction.Handler.class, SpectatorAction.class)
            .toClient(CameraMessage.Handler.class, CameraMessage.class);
    }

    static void runOnServer(Runnable task) {
        TASKS.add(task);
    }

    /** Called every tick, and with stop when the tasks are of no use any more. */
    public static void runTasks(boolean stop) {
        for (Runnable task = TASKS.poll(); task != null; task = TASKS.poll()) if (!stop) task.run();
    }
}
