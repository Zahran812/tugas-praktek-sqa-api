package com.dikahadir.api.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.util.Map;

/**
 * Small Jackson facade so that tests never deal with checked exceptions directly.
 */
public final class JsonUtils {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private JsonUtils() {
    }

    public static ObjectMapper mapper() {
        return MAPPER;
    }

    public static String toJson(Object value) {
        try {
            return MAPPER.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Unable to serialize " + value, e);
        }
    }

    public static <T> T fromJson(String json, Class<T> type) {
        try {
            return MAPPER.readValue(json, type);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Unable to deserialize payload into " + type.getSimpleName(), e);
        }
    }

    public static JsonNode readTree(String json) {
        try {
            return MAPPER.readTree(json);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Unable to parse JSON payload", e);
        }
    }

    /**
     * Serializes a map into a JSON object, skipping null values so that optional
     * fields are omitted from the request instead of being sent as {@code null}.
     */
    public static String toJsonWithoutNulls(Map<String, Object> values) {
        ObjectNode node = MAPPER.createObjectNode();
        values.forEach((key, value) -> {
            if (value == null) {
                return;
            }
            if (value instanceof Number number) {
                node.put(key, number.doubleValue() == number.longValue()
                        ? number.longValue() : number.doubleValue());
            } else if (value instanceof Boolean bool) {
                node.put(key, bool);
            } else {
                node.put(key, String.valueOf(value));
            }
        });
        return node.toString();
    }
}
