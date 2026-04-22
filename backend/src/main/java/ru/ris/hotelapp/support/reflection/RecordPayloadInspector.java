package ru.ris.hotelapp.support.reflection;

import java.lang.reflect.Method;
import java.lang.reflect.RecordComponent;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Инспекция Java record через Reflection API (RecordComponent, Method.invoke).
 */
public final class RecordPayloadInspector {

    private RecordPayloadInspector() {
    }

    /**
     * Имена компонентов record, для которых значение не null и (для строк) не пустое после trim.
     * Не-record типы дают пустой список.
     */
    public static List<String> nonTrivialComponentNames(Object recordInstance) {
        Objects.requireNonNull(recordInstance, "recordInstance");
        Class<?> clazz = recordInstance.getClass();
        if (!clazz.isRecord()) {
            return List.of();
        }
        RecordComponent[] components = clazz.getRecordComponents();
        List<String> names = new ArrayList<>();
        for (RecordComponent rc : components) {
            try {
                Method accessor = rc.getAccessor();
                accessor.setAccessible(true);
                Object value = accessor.invoke(recordInstance);
                if (value == null) {
                    continue;
                }
                if (value instanceof String s && s.isBlank()) {
                    continue;
                }
                names.add(rc.getName());
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Reflection failed on record " + clazz.getSimpleName(), e);
            }
        }
        return List.copyOf(names);
    }
}
