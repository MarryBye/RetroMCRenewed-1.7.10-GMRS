package com.marrybye.retromcrenewed.modules.survey;

import java.util.ArrayList;
import java.util.List;

/** What the server told this player about its ores. */
public final class KnownOres {

    private static final List<Runnable> LISTENERS = new ArrayList<>();
    private static volatile SurveyData data = new SurveyData();

    private KnownOres() {}

    static void set(SurveyData received) {
        data = received;
        LISTENERS.forEach(Runnable::run);
    }

    /** Another object each time the server has sent something. */
    public static SurveyData get() {
        return data;
    }

    /** Runs in the thread of the network. */
    public static void addListener(Runnable listener) {
        LISTENERS.add(listener);
    }
}
