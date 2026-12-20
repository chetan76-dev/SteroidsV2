package com.steroidsv2.client.network;

import java.lang.reflect.Field;

public final class PacketEntityId {
    private static final String[] FIELD_NAMES = {
            "entityId", "entityID", "field_149074_a", "field_149073_a"
    };
    private PacketEntityId() { }

    public static int get(Object packet) {
        for (String name : FIELD_NAMES) {
            try {
                Field field = packet.getClass().getDeclaredField(name);
                field.setAccessible(true);
                return field.getInt(packet);
            } catch (ReflectiveOperationException ignored) { }
        }
        Class<?> type = packet.getClass().getSuperclass();
        while (type != null) {
            for (String name : FIELD_NAMES) {
                try {
                    Field field = type.getDeclaredField(name);
                    field.setAccessible(true);
                    return field.getInt(packet);
                } catch (ReflectiveOperationException ignored) { }
            }
            type = type.getSuperclass();
        }
        return -1;
    }
}
