package org.openintegrationengine.plugins.websupport;

import java.util.Arrays;
import java.util.Map;

import com.mirth.connect.model.datatype.SerializationProperties;

final class SerializationOverrides {
    private SerializationOverrides() {}

    // Apply newline-separated key=value pairs using the types exposed by the data type.
    static void apply(SerializationProperties serProp, String props) {
        if (serProp == null || props == null || props.trim().isEmpty()) {
            return;
        }
        Map<String, Object> current = serProp.getProperties();
        if (current == null || current.isEmpty()) {
            return;
        }
        boolean changed = false;
        for (String line : props.split("\n")) {
            int eq = line.indexOf('=');
            if (eq <= 0) {
                continue;
            }
            String key = line.substring(0, eq).trim();
            String val = line.substring(eq + 1);
            if (!current.containsKey(key)) {
                continue;
            }
            Object cur = current.get(key);
            Object coerced;
            if (cur instanceof Boolean) {
                coerced = Boolean.parseBoolean(val.trim());
            } else if (cur instanceof Integer) {
                try {
                    coerced = Integer.parseInt(val.trim());
                } catch (NumberFormatException nfe) {
                    continue;
                }
            } else if (cur instanceof Enum<?> option) {
                String name = val.trim();
                coerced = Arrays.stream(option.getDeclaringClass().getEnumConstants())
                        .filter(constant -> constant.name().equals(name))
                        .findFirst().orElse(null);
                if (coerced == null) {
                    continue;
                }
            } else {
                coerced = val;
            }
            current.put(key, coerced);
            changed = true;
        }
        if (changed) {
            serProp.setProperties(current);
        }
    }
}
