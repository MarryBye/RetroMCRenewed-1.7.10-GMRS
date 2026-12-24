package com.marrybye.retromcrenewed.modules.cursor.client;

import org.lwjgl.LWJGLUtil;
import org.lwjgl.input.Mouse;

import com.marrybye.retromcrenewed.common.client.gui.CursorType;

/** The cursors of the operating system. LWJGL 2 knows only pictures, so there is a way for every platform. */
abstract class SystemCursors {

    /** Returns null where there is no way to get them. */
    static SystemCursors create() {
        try {
            if (SystemCursors.class.getResource("/org/lwjgl/sdl/SDLMouse.class") != null) return new SdlCursors();
            if (LWJGLUtil.getPlatform() == LWJGLUtil.PLATFORM_WINDOWS) return new WindowsCursors();
            CursorClientModule.LOG.info("The cursor does not change: LWJGL 2 has no system cursors on this platform");
        } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
            CursorClientModule.LOG.warn("The cursor does not change", e);
        }
        return null;
    }

    abstract void show(CursorType type) throws Exception;

    /** Whether another mod shows a cursor of its own. */
    boolean isReplaced() {
        return Mouse.getNativeCursor() != null;
    }
}
