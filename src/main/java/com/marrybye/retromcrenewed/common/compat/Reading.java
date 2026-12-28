package com.marrybye.retromcrenewed.common.compat;

import java.lang.invoke.MethodType;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

/** Reads classes of other mods, against which this mod is not compiled. Everything is looked up once. */
public final class Reading {

    private static final Map<String, Field> FIELDS = new HashMap<>();
    private static final Map<String, Method> METHODS = new HashMap<>();

    private Reading() {}

    public static Class<?> find(String name) {
        try {
            return Class.forName(name);
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException(e);
        }
    }

    @SuppressWarnings("unchecked")
    public static <T> T get(Object owner, String name) {
        return (T) read(owner.getClass(), owner, name);
    }

    @SuppressWarnings("unchecked")
    public static <T> T getStatic(String type, String name) {
        return (T) read(find(type), null, name);
    }

    private static synchronized Object read(Class<?> type, Object owner, String name) {
        try {
            String key = type.getName() + '#' + name;
            Field field = FIELDS.get(key);
            if (field == null) {
                field = findField(type, name);
                field.setAccessible(true);
                FIELDS.put(key, field);
            }
            return field.get(owner);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private static Field findField(Class<?> type, String name) throws NoSuchFieldException {
        for (Class<?> parent = type; parent != null; parent = parent.getSuperclass())
            for (Field field : parent.getDeclaredFields()) if (field.getName()
                .equals(name)) return field;
        throw new NoSuchFieldException(type + "." + name);
    }

    /** The first public method with this name that takes these arguments. */
    @SuppressWarnings("unchecked")
    public static <T> T call(Object owner, String name, Object... arguments) {
        return (T) run(owner.getClass(), owner, name, arguments);
    }

    @SuppressWarnings("unchecked")
    public static <T> T callStatic(String type, String name, Object... arguments) {
        return (T) run(find(type), null, name, arguments);
    }

    private static Object run(Class<?> type, Object owner, String name, Object... arguments) {
        try {
            return findMethod(type, name, arguments).invoke(owner, arguments);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private static synchronized Method findMethod(Class<?> type, String name, Object... arguments)
        throws NoSuchMethodException {
        StringBuilder key = new StringBuilder(type.getName()).append('#')
            .append(name);
        for (Object argument : arguments) key.append(',')
            .append(
                argument == null ? "null"
                    : argument.getClass()
                        .getName());
        Method known = METHODS.get(key.toString());
        if (known != null) return known;
        for (Method method : type.getMethods()) {
            if (!method.getName()
                .equals(name) || !fits(method.getParameterTypes(), arguments)) continue;
            method.setAccessible(true);
            METHODS.put(key.toString(), method);
            return method;
        }
        throw new NoSuchMethodException(key.toString());
    }

    /** With the constructor that takes nothing. */
    public static Object create(String type) {
        try {
            return find(type).newInstance();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    static boolean fits(Class<?>[] types, Object... arguments) {
        if (types.length != arguments.length) return false;
        for (int i = 0; i < types.length; i++) {
            if (arguments[i] == null) continue;
            // Method types know the classes that belong to int and the like.
            Class<?> type = MethodType.methodType(types[i])
                .wrap()
                .returnType();
            if (!type.isInstance(arguments[i])) return false;
        }
        return true;
    }
}
