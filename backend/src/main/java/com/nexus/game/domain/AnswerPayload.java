package com.nexus.game.domain;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class AnswerPayload {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private AnswerPayload() {
    }

    public static String text(String responseData) {
        return node(responseData).path("value").asText();
    }

    public static UUID userId(String responseData) {
        return UUID.fromString(node(responseData).path("userId").asText());
    }

    public static List<String> values(String responseData) {
        JsonNode values = node(responseData).path("values");
        List<String> result = new ArrayList<>();
        if (values.isArray()) {
            values.forEach(value -> result.add(value.asText()));
        }
        return result;
    }

    private static JsonNode node(String responseData) {
        try {
            return MAPPER.readTree(responseData);
        } catch (Exception exception) {
            throw new IllegalArgumentException("Invalid answer payload", exception);
        }
    }
}
