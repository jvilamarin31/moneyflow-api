package com.apirest.backend.models.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum CategoryExpense {
    GROCERIES, LEISURE, ELECTRONICS, UTILITIES, CLOTHING, HEALTH, TRANSPORT, EDUCATION, OTHERS;

    @JsonCreator
    public static CategoryExpense fromValue(String value) {
        for (CategoryExpense category : values()) {
            if (category.name().equalsIgnoreCase(value)) {
                return category;
            }
        }
        throw new IllegalArgumentException("Categoría no válida: " + value
                + ". Las categorías permitidas son: " + java.util.Arrays.asList(values()));
    }

    @JsonValue
    public String toValue() {
        return name();
    }
}
