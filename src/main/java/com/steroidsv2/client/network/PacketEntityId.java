package com.steroidsv2.client.network;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class PacketEntityId {
    private static final String[] FIELD_NAMES = {
            "entityId", "entityID", "field_149074_a", "field_149073_a"
    };
    private static final Map<Class<?>, Field> FIELD_CACHE =
            new ConcurrentHashMap<Class<?>, Field>();
    private static final Field MISSING;

    static {
        try {
            MISSING = PacketEntityId.class.getDeclaredField("MISSING");
        } catch (NoSuchFieldException impossible) {
            throw new ExceptionInInitializerError(impossible);
        }
    }

    private PacketEntityId() { }

    public static int get(Object packet) {
        if (packet == null) return -1;
        Field field = FIELD_CACHE.get(packet.getClass());
        if (field == null) {
            field = findEntityIdField(packet.getClass());
            Field previous = FIELD_CACHE.putIfAbsent(packet.getClass(), field);
            if (previous != null) field = previous;
        }
        if (field == MISSING) return -1;
        try {
            return field.getInt(packet);
        } catch (IllegalAccessException | IllegalArgumentException ignored) {
            return -1;
        }
    }

    private static Field findEntityIdField(Class<?> packetClass) {
        Class<?> type = packetClass;
        while (type != null) {
            for (String name : FIELD_NAMES) {
                try {
                    Field field = type.getDeclaredField(name);
                    field.setAccessible(true);
                    return field;
                } catch (NoSuchFieldException ignored) {
                    // Try the next mapped name and then the superclass.
                } catch (SecurityException ignored) {
                    return MISSING;
                }
            }
            type = type.getSuperclass();
        }
        return MISSING;
    }
}
