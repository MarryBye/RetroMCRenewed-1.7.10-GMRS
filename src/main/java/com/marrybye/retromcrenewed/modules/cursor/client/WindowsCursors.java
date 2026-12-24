package com.marrybye.retromcrenewed.modules.cursor.client;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.EnumMap;
import java.util.Map;

import org.lwjgl.BufferUtils;
import org.lwjgl.LWJGLException;
import org.lwjgl.input.Cursor;
import org.lwjgl.input.Mouse;

import com.marrybye.retromcrenewed.common.client.gui.CursorType;

/**
 * With LWJGL 2 on Windows. It passes a buffer with the handle of a cursor to the system, so a cursor object with the
 * handle of a system cursor instead of its own shows that one. LWJGL 2 cannot ask for these handles, but they are the
 * same on every Windows, because the system creates its cursors first and in a fixed order.
 */
final class WindowsCursors extends SystemCursors {

    private final Field elements;
    private final Field handle;
    private final Map<CursorType, Cursor> cursors = new EnumMap<>(CursorType.class);
    private Cursor shown;

    WindowsCursors() throws ReflectiveOperationException {
        this.elements = Cursor.class.getDeclaredField("cursors");
        this.elements.setAccessible(true);
        this.handle = Class.forName("org.lwjgl.input.Cursor$CursorElement")
            .getDeclaredField("cursorHandle");
        this.handle.setAccessible(true);
    }

    @Override
    void show(CursorType type) throws ReflectiveOperationException, LWJGLException {
        Cursor cursor = null;
        if (type != CursorType.ARROW) {
            cursor = this.cursors.get(type);
            if (cursor == null) {
                cursor = create(number(type));
                this.cursors.put(type, cursor);
            }
        }
        Mouse.setNativeCursor(cursor);
        this.shown = cursor;
    }

    @Override
    boolean isReplaced() {
        Cursor current = Mouse.getNativeCursor();
        return current != null && current != this.shown;
    }

    private Cursor create(int number) throws ReflectiveOperationException, LWJGLException {
        int size = Cursor.getMinCursorSize();
        Cursor cursor = new Cursor(size, size, 0, 0, 1, BufferUtils.createIntBuffer(size * size), null);
        ByteBuffer buffer = ByteBuffer.allocateDirect(8)
            .order(ByteOrder.nativeOrder());
        // Little endian, so this is right for 32 bits as well.
        buffer.putLong(0, number);
        Object all = this.elements.get(cursor);
        for (int index = 0; index < Array.getLength(all); index++) this.handle.set(Array.get(all, index), buffer);
        return cursor;
    }

    /** What LoadCursor returns for IDC_IBEAM and so on. */
    private static int number(CursorType type) {
        return switch (type) {
            case ARROW -> 0x10003;
            case IBEAM -> 0x10005;
            case CROSSHAIR -> 0x10009;
            case RESIZE_EW -> 0x10011;
            case RESIZE_NS -> 0x10013;
            case RESIZE_ALL -> 0x10015;
            case NOT_ALLOWED -> 0x10017;
            case POINTING_HAND -> 0x1001F;
        };
    }
}
