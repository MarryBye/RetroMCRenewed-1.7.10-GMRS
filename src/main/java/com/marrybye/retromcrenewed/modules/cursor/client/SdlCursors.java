package com.marrybye.retromcrenewed.modules.cursor.client;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.EnumMap;
import java.util.Map;

import com.marrybye.retromcrenewed.common.client.gui.CursorType;

/** With lwjgl3ify, on every platform. SDL has the same cursors as GLFW, which 26.4 uses. */
final class SdlCursors extends SystemCursors {

    private final Method createCursor;
    private final Method setCursor;
    private final Method runOnMainThread;
    private final Map<CursorType, Long> handles = new EnumMap<>(CursorType.class);

    SdlCursors() throws ReflectiveOperationException {
        Class<?> mouse = Class.forName("org.lwjgl.sdl.SDLMouse");
        this.createCursor = mouse.getMethod("SDL_CreateSystemCursor", int.class);
        this.setCursor = mouse.getMethod("SDL_SetCursor", long.class);
        this.runOnMainThread = Class.forName("me.eigenraven.lwjgl3ify.client.MainThreadExec")
            .getMethod("runOnMainThread", Runnable.class);
    }

    @Override
    void show(CursorType type) throws ReflectiveOperationException {
        this.runOnMainThread.invoke(null, (Runnable) () -> showNow(type));
    }

    private void showNow(CursorType type) {
        try {
            Long handle = this.handles.get(type);
            if (handle == null) {
                handle = (Long) this.createCursor.invoke(null, number(type));
                this.handles.put(type, handle);
            }
            // Not every system has every cursor.
            if (handle != 0L) this.setCursor.invoke(null, handle);
        } catch (IllegalAccessException | InvocationTargetException e) {
            CursorClientModule.LOG.debug("No cursor {}", type, e);
        }
    }

    /** SDL_SystemCursor. */
    private static int number(CursorType type) {
        return switch (type) {
            case ARROW -> 0;
            case IBEAM -> 1;
            case CROSSHAIR -> 3;
            case RESIZE_EW -> 7;
            case RESIZE_NS -> 8;
            case RESIZE_ALL -> 9;
            case NOT_ALLOWED -> 10;
            case POINTING_HAND -> 11;
        };
    }
}
