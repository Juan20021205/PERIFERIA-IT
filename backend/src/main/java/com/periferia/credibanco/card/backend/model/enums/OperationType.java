package com.periferia.credibanco.card.backend.model.enums;

public enum OperationType {
    CREATE, ENROLL, GET, DELETE;

    public static OperationType from(String value) {
        try {
            return OperationType.valueOf(value.toUpperCase());
        } catch (Exception e) {
            return null;
        }
    }
}
