package com.periferia.credibanco.card.backend.util;

import java.util.EnumMap;
import java.util.Map;

import org.springframework.http.HttpStatus;

import com.periferia.credibanco.card.backend.model.enums.OperationType;

public class ResponseStatusMapper {
        private ResponseStatusMapper() {
        }

        private static final Map<OperationType, Map<String, HttpStatus>> STATUS_MAP = new EnumMap<>(
                        OperationType.class);
        static {
                STATUS_MAP.put(OperationType.CREATE, Map.of(
                                "00", HttpStatus.CREATED,
                                "01", HttpStatus.INTERNAL_SERVER_ERROR));
                STATUS_MAP.put(OperationType.ENROLL, Map.of(
                                "00", HttpStatus.OK,
                                "01", HttpStatus.NOT_FOUND,
                                "02", HttpStatus.BAD_REQUEST));
                STATUS_MAP.put(OperationType.GET, Map.of(
                                "00", HttpStatus.OK,
                                "01", HttpStatus.NOT_FOUND));
                STATUS_MAP.put(OperationType.DELETE, Map.of(
                                "00", HttpStatus.OK,
                                "01", HttpStatus.NOT_FOUND));
        }

        public static HttpStatus map(String operation, String responseCode) {
                OperationType op = OperationType.from(operation);
                if (op == null || responseCode == null)
                        return HttpStatus.BAD_REQUEST;
                return STATUS_MAP.getOrDefault(op, Map.of())
                                .getOrDefault(responseCode, HttpStatus.BAD_REQUEST);
        }

}