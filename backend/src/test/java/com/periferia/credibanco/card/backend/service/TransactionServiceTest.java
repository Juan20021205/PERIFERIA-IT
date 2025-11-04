package com.periferia.credibanco.card.backend.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.periferia.credibanco.card.backend.dto.audit.AuditDTO;
import com.periferia.credibanco.card.backend.dto.transaction.TransactionRequestDTO;
import com.periferia.credibanco.card.backend.dto.transaction.TransactionResponseDTO;
import com.periferia.credibanco.card.backend.model.entity.Card;
import com.periferia.credibanco.card.backend.model.entity.Transaction;
import com.periferia.credibanco.card.backend.model.enums.CardStatus;
import com.periferia.credibanco.card.backend.model.enums.TransactionStatus;
import com.periferia.credibanco.card.backend.repository.CardRepository;
import com.periferia.credibanco.card.backend.repository.TransactionRepository;
import com.periferia.credibanco.card.backend.service.impl.TransactionServiceImpl;
import com.periferia.credibanco.card.backend.service.interfaces.AuditLogService;

@ExtendWith(MockitoExtension.class)
public class TransactionServiceTest {

    @Mock
    private CardRepository cardRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private AuditLogService auditService;

    @InjectMocks
    private TransactionServiceImpl transactionService;

    private Card card;
    private Transaction transaction;

    @BeforeEach
    public void setup() {
        card = Card.builder()
                .id(1L)
                .identifier("id-123")
                .status(CardStatus.ENROLLED)
                .build();

        transaction = Transaction.builder()
                .id(1L)
                .card(card)
                .transactionRef("ref-001")
                .totalAmount(100.0)
                .purchaseAddress("Calle 123")
                .status(TransactionStatus.APPROVED)
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    public void createTransaction_success() {
        TransactionRequestDTO request = new TransactionRequestDTO();
        request.setCardIdentifier("id-123");
        request.setTransactionRef("ref-001");
        request.setTotalAmount(100.0);
        request.setPurchaseAddress("Calle 123");

        when(cardRepository.findByIdentifier("id-123")).thenReturn(Optional.of(card));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TransactionResponseDTO response = transactionService.createTransaction(request);

        assertEquals("00", response.getResponseCode());
        assertEquals(TransactionStatus.APPROVED, response.getStatus());
        verify(transactionRepository, times(1)).save(any(Transaction.class));
        verify(auditService, times(1)).log(any(AuditDTO.class));
    }

    @Test
    public void createTransaction_cardNotFound() {
        TransactionRequestDTO request = new TransactionRequestDTO();
        request.setCardIdentifier("id-404");

        when(cardRepository.findByIdentifier("id-404")).thenReturn(Optional.empty());

        TransactionResponseDTO response = transactionService.createTransaction(request);

        assertEquals("01", response.getResponseCode());
        assertEquals(TransactionStatus.REJECTED, response.getStatus());
        verify(transactionRepository, never()).save(any());
    }

    @Test
    public void createTransaction_cardNotEnrolled() {
        card.setStatus(CardStatus.CREATED);
        TransactionRequestDTO request = new TransactionRequestDTO();
        request.setCardIdentifier("id-123");

        when(cardRepository.findByIdentifier("id-123")).thenReturn(Optional.of(card));

        TransactionResponseDTO response = transactionService.createTransaction(request);

        assertEquals("02", response.getResponseCode());
        assertEquals(TransactionStatus.REJECTED, response.getStatus());
        verify(transactionRepository, never()).save(any());
    }

    @Test
    public void cancelTransaction_success() {
        TransactionRequestDTO request = new TransactionRequestDTO();
        request.setCardIdentifier("id-123");
        request.setTransactionRef("ref-001");

        when(cardRepository.findByIdentifier("id-123")).thenReturn(Optional.of(card));
        when(transactionRepository.findByCardAndTransactionRef(card, "ref-001"))
                .thenReturn(Optional.of(transaction));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TransactionResponseDTO response = transactionService.cancelTransaction(request);

        assertEquals("00", response.getResponseCode());
        assertEquals(TransactionStatus.CANCELLED, response.getStatus());
        verify(auditService, times(1)).log(any(AuditDTO.class));
    }

    @Test
    public void cancelTransaction_cardNotFound() {
        TransactionRequestDTO request = new TransactionRequestDTO();
        request.setCardIdentifier("id-404");

        when(cardRepository.findByIdentifier("id-404")).thenReturn(Optional.empty());

        TransactionResponseDTO response = transactionService.cancelTransaction(request);

        assertEquals("01", response.getResponseCode());
    }

    @Test
    public void cancelTransaction_transactionNotFound() {
        TransactionRequestDTO request = new TransactionRequestDTO();
        request.setCardIdentifier("id-123");
        request.setTransactionRef("ref-404");

        when(cardRepository.findByIdentifier("id-123")).thenReturn(Optional.of(card));
        when(transactionRepository.findByCardAndTransactionRef(card, "ref-404")).thenReturn(Optional.empty());

        TransactionResponseDTO response = transactionService.cancelTransaction(request);

        assertEquals("02", response.getResponseCode());
    }

    @Test
    public void cancelTransaction_tooOld() {
        transaction.setCreatedAt(LocalDateTime.now().minusMinutes(10));

        TransactionRequestDTO request = new TransactionRequestDTO();
        request.setCardIdentifier("id-123");
        request.setTransactionRef("ref-001");

        when(cardRepository.findByIdentifier("id-123")).thenReturn(Optional.of(card));
        when(transactionRepository.findByCardAndTransactionRef(card, "ref-001")).thenReturn(Optional.of(transaction));

        TransactionResponseDTO response = transactionService.cancelTransaction(request);

        assertEquals("03", response.getResponseCode());
    }
}
