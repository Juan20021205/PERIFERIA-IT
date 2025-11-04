package com.periferia.credibanco.card.backend.controller;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.periferia.credibanco.card.backend.dto.transaction.TransactionRequestDTO;
import com.periferia.credibanco.card.backend.dto.transaction.TransactionResponseDTO;
import com.periferia.credibanco.card.backend.model.enums.TransactionStatus;
import com.periferia.credibanco.card.backend.service.interfaces.AuditLogService;
import com.periferia.credibanco.card.backend.service.interfaces.TransactionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
public class TransactionControllerTest {

    private MockMvc mockMvc;

    @Mock
    private TransactionService transactionService;

    @Mock
    private AuditLogService auditService;

    @InjectMocks
    private com.periferia.credibanco.card.backend.controller.TransactionController controller;

    private ObjectMapper objectMapper = new ObjectMapper();

    private TransactionRequestDTO request;

    @BeforeEach
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
        request = new TransactionRequestDTO();
        request.setCardIdentifier("id-123");
        request.setTransactionRef("ref-001");
        request.setTotalAmount(100.0);
        request.setPurchaseAddress("Calle 123");
    }

    @Test
    public void createTransaction_success() throws Exception {
        TransactionResponseDTO responseDTO = TransactionResponseDTO.builder()
                .responseCode("00")
                .message("Compra exitosa")
                .status(TransactionStatus.APPROVED)
                .transactionRef("ref-001")
                .build();

        when(transactionService.createTransaction(any())).thenReturn(responseDTO);

        mockMvc.perform(post("/api/v1/transaction/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.responseCode").value("00"))
                .andExpect(jsonPath("$.status").value("APPROVED"));

        verify(transactionService, times(1)).createTransaction(any());
    }

    @Test
    public void createTransaction_cardNotFound() throws Exception {
        TransactionResponseDTO responseDTO = TransactionResponseDTO.builder()
                .responseCode("01")
                .message("Tarjeta no existe")
                .status(TransactionStatus.REJECTED)
                .transactionRef("ref-001")
                .build();

        when(transactionService.createTransaction(any())).thenReturn(responseDTO);

        mockMvc.perform(post("/api/v1/transaction/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.responseCode").value("01"));

        verify(transactionService, times(1)).createTransaction(any());
    }

    @Test
    public void cancelTransaction_success() throws Exception {
        TransactionResponseDTO responseDTO = TransactionResponseDTO.builder()
                .responseCode("00")
                .message("Compra anulada")
                .status(TransactionStatus.CANCELLED)
                .transactionRef("ref-001")
                .build();

        when(transactionService.cancelTransaction(any())).thenReturn(responseDTO);

        mockMvc.perform(put("/api/v1/transaction/cancel")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.responseCode").value("00"))
                .andExpect(jsonPath("$.status").value("CANCELLED"));

        verify(transactionService, times(1)).cancelTransaction(any());
    }

    @Test
    public void cancelTransaction_tooOld() throws Exception {
        TransactionResponseDTO responseDTO = TransactionResponseDTO.builder()
                .responseCode("03")
                .message("No se puede anular transacción")
                .transactionRef("ref-001")
                .build();

        when(transactionService.cancelTransaction(any())).thenReturn(responseDTO);

        mockMvc.perform(put("/api/v1/transaction/cancel")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.responseCode").value("03"));

        verify(transactionService, times(1)).cancelTransaction(any());
    }
}
