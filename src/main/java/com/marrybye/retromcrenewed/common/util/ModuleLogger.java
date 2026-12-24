package com.marrybye.retromcrenewed.common.util;

import java.util.function.BooleanSupplier;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** Log of one module. Diagnostic messages only appear while the debug option of the module is on. */
public final class ModuleLogger {

    private final Logger logger;
    private final BooleanSupplier debugEnabled;

    public ModuleLogger(String module, BooleanSupplier debugEnabled) {
        this.logger = LogManager.getLogger("RetroMC Renewed/" + module);
        this.debugEnabled = debugEnabled;
    }

    public void debug(String message, Object... args) {
        if (this.debugEnabled.getAsBoolean()) this.logger.info("[debug] " + message, args);
    }

    public void info(String message, Object... args) {
        this.logger.info(message, args);
    }

    public void warn(String message, Object... args) {
        this.logger.warn(message, args);
    }

    public void warn(String message, Throwable cause) {
        this.logger.warn(message, cause);
    }

    public void error(String message, Object... args) {
        this.logger.error(message, args);
    }

    public void error(String message, Throwable cause) {
        this.logger.error(message, cause);
    }
}
