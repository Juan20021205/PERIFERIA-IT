package com.periferia.credibanco.card.backend.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.periferia.credibanco.card.backend.config.SecurityConfigTestHelper;
import com.periferia.credibanco.card.backend.dto.card.CardRequestDTO;
import com.periferia.credibanco.card.backend.dto.card.CardResponseDTO;
import com.periferia.credibanco.card.backend.dto.card.EnrollRequestDTO;
import com.periferia.credibanco.card.backend.model.enums.CardStatus;
import com.periferia.credibanco.card.backend.model.enums.CardType;
import com.periferia.credibanco.card.backend.security.jwt.JwtTokenProvider;
import com.periferia.credibanco.card.backend.service.interfaces.CardService;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

@ActiveProfiles("test")
@Import(SecurityConfigTestHelper.class)
@WebMvcTest(CardAdministratorController.class)
public class CardAdministratorControllerTest {

        @Autowired
        private MockMvc mockMvc;

        @Autowired
        private ObjectMapper mapper;

        @MockitoBean
        private CardService service;

        @MockitoBean
        private JwtTokenProvider jwtTokenProvider;

        @Test
        void createCard_returns201() throws Exception {
                CardRequestDTO req = new CardRequestDTO();
                req.setPan("1234567890123456");
                req.setHolder("Juan");
                req.setCc("1033680245");
                req.setPhone("3001234567");
                req.setType(CardType.CREDIT);

                CardResponseDTO resp = CardResponseDTO.builder()
                                .responseCode("00")
                                .message("Exito")
                                .build();

                when(service.createCard(any(CardRequestDTO.class))).thenReturn(resp);

                mockMvc.perform(post("/api/v1/card/create")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(mapper.writeValueAsString(req)))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.responseCode").value("00"))
                                .andExpect(jsonPath("$.message").value("Exito"));
        }

        @Test
        void createCard_returns400_onFailure() throws Exception {
                CardRequestDTO req = new CardRequestDTO();
                req.setPan("1234567890123456");
                req.setHolder("Juan");

                CardResponseDTO resp = CardResponseDTO.builder()
                                .responseCode("01")
                                .message("Datos inválidos - creación fallida")
                                .build();

                when(service.createCard(any(CardRequestDTO.class))).thenReturn(resp);

                mockMvc.perform(post("/api/v1/card/create")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(mapper.writeValueAsString(req)))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.responseCode").value("01"))
                                .andExpect(jsonPath("$.message").value(containsString("Fallido")));
        }

        @Test
        void enrollCard_returns200() throws Exception {
                EnrollRequestDTO req = new EnrollRequestDTO();
                req.setIdentifier("abc123");
                req.setValidationStatus(50);

                CardResponseDTO resp = CardResponseDTO.builder()
                                .responseCode("00")
                                .message("Exito")
                                .maskedPan("123456****3456")
                                .build();

                when(service.enrollCard(any(EnrollRequestDTO.class))).thenReturn(resp);

                mockMvc.perform(put("/api/v1/card/enroll")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(mapper.writeValueAsString(req)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.responseCode").value("00"))
                                .andExpect(jsonPath("$.message").value("Exito"));
        }

        @Test
        void enrollCard_returns404_whenCardNotFound() throws Exception {
                EnrollRequestDTO req = new EnrollRequestDTO();
                req.setIdentifier("noexistente");
                req.setValidationStatus(10);

                CardResponseDTO resp = CardResponseDTO.builder()
                                .responseCode("01")
                                .message("Tarjeta no existe")
                                .build();

                when(service.enrollCard(any(EnrollRequestDTO.class))).thenReturn(resp);

                mockMvc.perform(put("/api/v1/card/enroll")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(mapper.writeValueAsString(req)))
                                .andExpect(status().isNotFound())
                                .andExpect(jsonPath("$.responseCode").value("01"))
                                .andExpect(jsonPath("$.message").value("Tarjeta no existe"));
        }

        @Test
        void enrollCard_returns400_whenInvalidValidationNumber() throws Exception {
                EnrollRequestDTO req = new EnrollRequestDTO();
                req.setIdentifier("abc123");
                req.setValidationStatus(999);

                CardResponseDTO resp = CardResponseDTO.builder()
                                .responseCode("02")
                                .message("Número de validación inválido")
                                .build();

                when(service.enrollCard(any(EnrollRequestDTO.class))).thenReturn(resp);

                mockMvc.perform(put("/api/v1/card/enroll")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(mapper.writeValueAsString(req)))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.responseCode").value("02"))
                                .andExpect(jsonPath("$.message").value("Número de validación inválido"));
        }

        @Test
        void getCard_returns200() throws Exception {
                CardResponseDTO resp = CardResponseDTO.builder()
                                .responseCode("00")
                                .maskedPan("123456****3456")
                                .holder("Juan")
                                .cc("1033680245")
                                .phone("3001234567")
                                .status(CardStatus.ENROLLED)
                                .build();

                when(service.getCard("abc123")).thenReturn(resp);

                mockMvc.perform(get("/api/v1/card/get/abc123"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.holder").value("Juan"))
                                .andExpect(jsonPath("$.status").value("ENROLLED"));
        }

        @Test
        void getCard_returns404_whenNotFound() throws Exception {
                CardResponseDTO resp = CardResponseDTO.builder()
                                .responseCode("01")
                                .message("Tarjeta no existe")
                                .build();

                when(service.getCard("notfound")).thenReturn(resp);

                mockMvc.perform(get("/api/v1/card/get/notfound"))
                                .andExpect(status().isNotFound())
                                .andExpect(jsonPath("$.responseCode").value("01"))
                                .andExpect(jsonPath("$.message").value("Tarjeta no existe"));
        }

        @Test
        void deleteCard_returns200() throws Exception {
                CardResponseDTO resp = CardResponseDTO.builder()
                                .responseCode("00")
                                .message("Se ha eliminado la tarjeta")
                                .build();

                when(service.deleteCard("abc123")).thenReturn(resp);

                mockMvc.perform(delete("/api/v1/card/delete/abc123"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.responseCode").value("00"))
                                .andExpect(jsonPath("$.message").value("Se ha eliminado la tarjeta"));
        }

        @Test
        void deleteCard_returns404_whenCardNotFound() throws Exception {
                CardResponseDTO resp = CardResponseDTO.builder()
                                .responseCode("01")
                                .message("Tarjeta no existe")
                                .build();

                when(service.deleteCard("notfound")).thenReturn(resp);

                mockMvc.perform(delete("/api/v1/card/delete/notfound"))
                                .andExpect(status().isNotFound())
                                .andExpect(jsonPath("$.responseCode").value("01"))
                                .andExpect(jsonPath("$.message").value("Tarjeta no existe"));
        }
}
