package com.periferia.credibanco.card.backend.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.periferia.credibanco.card.backend.dto.audit.AuditDTO;

public class CardUtil {
    private CardUtil() {
    }

    public static String maskPan(String pan) {
        if (pan == null || pan.length() < 10)
            return pan;
        String firstSix = pan.substring(0, 6);
        String lastFour = pan.substring(pan.length() - 4);
        String masked = "*".repeat(pan.length() - 10);
        return firstSix + masked + lastFour;
    }

    public static String generateIdentifier(String pan) {
        try {
            String input = pan + LocalDate.now();
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : hash)
                hex.append(String.format("%02x", b));
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error generating hash identifier", e);
        }
    }

    public static String toJson(Object obj) {
        try {
            return new ObjectMapper().writeValueAsString(obj);
        } catch (Exception e) {
            return "{}";
        }
    }

    public static AuditDTO createAuditDTO(String entity, String entityId, String action, Object oldData,
            Object newData, String description, String user) {
        return AuditDTO.builder()
                .entityName(entity)
                .entityId(entityId)
                .operation(action)
                .oldData(oldData != null ? toJson(oldData) : null)
                .newData(newData != null ? toJson(newData) : null)
                .description(description)
                .userName(user)
                .build();
    }

}
