package com.periferia.credibanco.card.backend.e2e;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.LocalDateTime;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.periferia.credibanco.card.backend.config.SecurityConfigTestHelper;
import com.periferia.credibanco.card.backend.dto.transaction.TransactionRequestDTO;
import com.periferia.credibanco.card.backend.model.entity.Card;
import com.periferia.credibanco.card.backend.model.entity.Transaction;
import com.periferia.credibanco.card.backend.model.enums.CardStatus;
import com.periferia.credibanco.card.backend.model.enums.TransactionStatus;
import com.periferia.credibanco.card.backend.repository.CardRepository;
import com.periferia.credibanco.card.backend.repository.TransactionRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(SecurityConfigTestHelper.class)
public class TransactionE2ETest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CardRepository cardRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    private ObjectMapper objectMapper = new ObjectMapper();
    private TransactionRequestDTO request;
    private Card testCard;

    @BeforeEach
    public void setup() {
        transactionRepository.deleteAll();
        cardRepository.deleteAll();

        testCard = Card.builder()
                .identifier("id-123")
                .status(CardStatus.ENROLLED)
                .pan("1234567890123456")
                .holder("Juan")
                .cc("1033680242")
                .phone("3001234567")
                .build();
        cardRepository.save(testCard);

        request = new TransactionRequestDTO();
        request.setCardIdentifier(testCard.getIdentifier());
        request.setTransactionRef("ref-001");
        request.setTotalAmount(100.0);
        request.setPurchaseAddress("Calle 123");
    }

    @Test
    public void createTransaction_e2e_success() throws Exception {
        mockMvc.perform(post("/api/v1/transaction/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.responseCode").value("00"))
                .andExpect(jsonPath("$.status").value("APPROVED"));
    }

    @Test
    public void createTransaction_cardNotFound() throws Exception {
        request.setCardIdentifier("invalid-id");

        mockMvc.perform(post("/api/v1/transaction/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.responseCode").value("01"));
    }

    @Test
    public void cancelTransaction_e2e_success() throws Exception {
        Transaction trx = Transaction.builder()
                .card(testCard)
                .transactionRef(request.getTransactionRef())
                .totalAmount(request.getTotalAmount())
                .status(TransactionStatus.APPROVED)
                .createdAt(LocalDateTime.now())
                .build();
        transactionRepository.save(trx);

        mockMvc.perform(put("/api/v1/transaction/cancel")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.responseCode").value("00"))
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }

    @Test
    public void cancelTransaction_tooOld() throws Exception {
        Transaction trx = Transaction.builder()
                .card(testCard)
                .transactionRef(request.getTransactionRef())
                .totalAmount(request.getTotalAmount())
                .status(TransactionStatus.APPROVED)
                .createdAt(LocalDateTime.now().minusMinutes(10))
                .build();
        transactionRepository.save(trx);

        mockMvc.perform(put("/api/v1/transaction/cancel")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.responseCode").value("03"));
    }
}
