package com.periferia.credibanco.card.backend.util;

import static org.junit.jupiter.api.Assertions.*;

import com.periferia.credibanco.card.backend.dto.audit.AuditDTO;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

public class CardUtilTest {

    @Test
    public void shouldMaskPanCorrectly() {
        String pan = "1234567890123456";
        String masked = CardUtil.maskPan(pan);
        assertEquals(16, masked.length());
        assertTrue(masked.endsWith("3456"));
        assertTrue(masked.startsWith("123456"));
        assertEquals("123456******3456", masked);
    }

    @Test
    public void maskPan_shortOrNull_returnsSame() {
        assertNull(CardUtil.maskPan(null));
        assertEquals("12345", CardUtil.maskPan("12345"));
        assertEquals("123456789", CardUtil.maskPan("123456789"));
    }

    @Test
    public void generateIdentifier_returnsHex64() {
        String pan = "1234567890123456";
        String id = CardUtil.generateIdentifier(pan);
        assertNotNull(id);
        assertEquals(64, id.length(), "SHA-256 hex is 64 chars");
    }

    @Test
    public void toJson_convertsObjectToJson() {
        Map<String, Object> obj = new HashMap<>();
        obj.put("key", "value");
        String json = CardUtil.toJson(obj);
        assertNotNull(json);
        assertTrue(json.contains("key"));
        assertTrue(json.contains("value"));
    }

    @Test
    public void toJson_handlesException_returnsEmptyJson() {
        Object obj = new Object();
        String json = CardUtil.toJson(obj);
        assertNotNull(json);
        assertEquals("{}", json);
    }

    @Test
    public void createAuditDTO_buildsCorrectly() {
        Map<String, String> oldData = new HashMap<>();
        oldData.put("name", "old");
        Map<String, String> newData = new HashMap<>();
        newData.put("name", "new");

        AuditDTO dto = CardUtil.createAuditDTO(
                "Card",
                "id-123",
                "CREATE",
                oldData,
                newData,
                "Audit test",
                "system"
        );

        assertNotNull(dto);
        assertEquals("Card", dto.getEntityName());
        assertEquals("id-123", dto.getEntityId());
        assertEquals("CREATE", dto.getOperation());
        assertEquals("{\"name\":\"old\"}", dto.getOldData());
        assertEquals("{\"name\":\"new\"}", dto.getNewData());
        assertEquals("Audit test", dto.getDescription());
        assertEquals("system", dto.getUserName());
    }

    @Test
    public void createAuditDTO_handlesNullOldAndNew() {
        AuditDTO dto = CardUtil.createAuditDTO(
                "Card",
                "id-123",
                "DELETE",
                null,
                null,
                "Desc",
                "user"
        );

        assertNotNull(dto);
        assertNull(dto.getOldData());
        assertNull(dto.getNewData());
        assertEquals("DELETE", dto.getOperation());
    }
}
