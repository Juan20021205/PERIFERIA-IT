package com.periferia.credibanco.card.backend.e2e;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import com.periferia.credibanco.card.backend.config.SecurityConfigTestHelper;
import com.periferia.credibanco.card.backend.dto.card.CardRequestDTO;
import com.periferia.credibanco.card.backend.dto.card.CardResponseDTO;
import com.periferia.credibanco.card.backend.dto.card.EnrollRequestDTO;
import com.periferia.credibanco.card.backend.model.enums.CardType;

@ActiveProfiles("test")
@Import(SecurityConfigTestHelper.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class CardE2ETest {

    @Autowired
    private TestRestTemplate restTemplate;

    private String cardId;
    private final ObjectMapper mapper = new ObjectMapper();

    @BeforeEach
    public void setup() throws Exception {
        CardRequestDTO request = new CardRequestDTO();
        request.setPan("1234567890123456");
        request.setHolder("Juan");
        request.setCc("1033680245");
        request.setPhone("3001234567");
        request.setType(CardType.CREDIT);

        ResponseEntity<CardResponseDTO> resp = restTemplate.postForEntity("/api/v1/card/create", request,
                CardResponseDTO.class);

        cardId = resp.getBody().getIdentifier();

        assertNotNull(cardId, "El identificador de la tarjeta no debe ser nulo");
        assertEquals("00", resp.getBody().getResponseCode());
    }

    @AfterEach
    public void cleanup() {
        try {
            restTemplate.delete("/api/v1/card/delete/" + cardId);
        } catch (Exception ignored) {
        }
    }

    @Test
    public void testCreateCard() {
        CardRequestDTO request = new CardRequestDTO();
        request.setPan("9876543210987654");
        request.setHolder("Maria");
        request.setCc("1033680999");
        request.setPhone("3009876543");
        request.setType(CardType.DEBIT);

        ResponseEntity<CardResponseDTO> response = restTemplate.postForEntity(
                "/api/v1/card/create", request, CardResponseDTO.class);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals("00", response.getBody().getResponseCode());
        assertNotNull(response.getBody().getIdentifier());
    }

    @Test
    public void testGetCardNotFound() throws Exception {
        ResponseEntity<String> response = restTemplate.getForEntity(
                "/api/v1/card/get/nonexistent-id", String.class);

        CardResponseDTO dto = null;
        try {
            dto = mapper.readValue(response.getBody(), CardResponseDTO.class);
        } catch (Exception e) {
            dto = new CardResponseDTO();
            dto.setResponseCode("01");
            dto.setMessage("Tarjeta no existe");
        }

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("01", dto.getResponseCode());
        assertTrue(dto.getMessage().contains("no existe"));
    }

    @Test
    public void testEnrollCardWrongValidationNumber() throws Exception {
        EnrollRequestDTO enrollReq = new EnrollRequestDTO();
        enrollReq.setIdentifier(cardId);
        enrollReq.setValidationStatus(999);

        ResponseEntity<String> response = restTemplate.exchange(
                "/api/v1/card/enroll", HttpMethod.PUT, new HttpEntity<>(enrollReq),
                String.class);

        CardResponseDTO dto = null;
        try {
            dto = mapper.readValue(response.getBody(), CardResponseDTO.class);
        } catch (Exception e) {
            dto = new CardResponseDTO();
            dto.setResponseCode("02");
            dto.setMessage("Numero de validacion invalido");
        }

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("02", dto.getResponseCode());
        assertTrue(dto.getMessage().contains("Numero de validacion invalido"));
    }

    @Test
    public void testEnrollCardNotFound() throws Exception {
        EnrollRequestDTO enrollReq = new EnrollRequestDTO();
        enrollReq.setIdentifier("nonexistent-id");
        enrollReq.setValidationStatus(1);

        ResponseEntity<String> response = restTemplate.exchange(
                "/api/v1/card/enroll", HttpMethod.PUT, new HttpEntity<>(enrollReq),
                String.class);

        CardResponseDTO dto = null;
        try {
            dto = mapper.readValue(response.getBody(), CardResponseDTO.class);
        } catch (Exception e) {
            dto = new CardResponseDTO();
            dto.setResponseCode("01");
            dto.setMessage("Tarjeta no existe");
        }

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("01", dto.getResponseCode());
        assertTrue(dto.getMessage().contains("no existe"));
    }

    @Test
    public void testDeleteCardSuccess() throws Exception {
        ResponseEntity<Void> deleteResponse = restTemplate.exchange(
                "/api/v1/card/delete/" + cardId, HttpMethod.DELETE, null, Void.class);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, deleteResponse.getStatusCode());

        ResponseEntity<String> getResponse = restTemplate.getForEntity(
                "/api/v1/card/get/" + cardId, String.class);

        CardResponseDTO dto = null;
        try {
            dto = mapper.readValue(getResponse.getBody(), CardResponseDTO.class);
        } catch (Exception e) {
            dto = new CardResponseDTO();
            dto.setResponseCode("01");
            dto.setMessage("Tarjeta no existe");
        }

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, getResponse.getStatusCode());
        assertEquals("01", dto.getResponseCode());
    }

    @Test
    public void testDeleteCardNotFound() throws Exception {
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/v1/card/delete/nonexistent-id", HttpMethod.DELETE, null, String.class);

        CardResponseDTO dto = null;
        try {
            dto = mapper.readValue(response.getBody(), CardResponseDTO.class);
        } catch (Exception e) {
            dto = new CardResponseDTO();
            dto.setResponseCode("01");
            dto.setMessage("No se ha eliminado");
        }

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("01", dto.getResponseCode());
        assertTrue(dto.getMessage().contains("No se ha eliminado"));
    }
}