package com.periferia.credibanco.card.backend.service.impl;

import java.time.Duration;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.periferia.credibanco.card.backend.dto.audit.AuditDTO;
import com.periferia.credibanco.card.backend.dto.transaction.TransactionRequestDTO;
import com.periferia.credibanco.card.backend.dto.transaction.TransactionResponseDTO;
import com.periferia.credibanco.card.backend.model.entity.Card;
import com.periferia.credibanco.card.backend.model.entity.Transaction;
import com.periferia.credibanco.card.backend.model.enums.CardStatus;
import com.periferia.credibanco.card.backend.model.enums.TransactionStatus;
import com.periferia.credibanco.card.backend.repository.CardRepository;
import com.periferia.credibanco.card.backend.repository.TransactionRepository;
import com.periferia.credibanco.card.backend.service.interfaces.AuditLogService;
import com.periferia.credibanco.card.backend.service.interfaces.TransactionService;
import com.periferia.credibanco.card.backend.util.CardUtil;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final CardRepository cardRepository;
    private final TransactionRepository transactionRepository;
    private final AuditLogService auditService;

    @Override
    public TransactionResponseDTO createTransaction(TransactionRequestDTO request) {
        Card card = cardRepository.findByIdentifier(request.getCardIdentifier())
                .orElse(null);

        if (card == null) {
            return TransactionResponseDTO.builder()
                    .responseCode("01")
                    .message("Tarjeta no existe")
                    .status(TransactionStatus.REJECTED)
                    .transactionRef(request.getTransactionRef())
                    .build();
        }

        if (card.getStatus() != CardStatus.ENROLLED) {
            return TransactionResponseDTO.builder()
                    .responseCode("02")
                    .message("Tarjeta no enrolada")
                    .status(TransactionStatus.REJECTED)
                    .transactionRef(request.getTransactionRef())
                    .build();
        }

        Transaction transaction = Transaction.builder()
                .card(card)
                .transactionRef(request.getTransactionRef())
                .totalAmount(request.getTotalAmount())
                .purchaseAddress(request.getPurchaseAddress())
                .status(TransactionStatus.APPROVED)
                .createdAt(LocalDateTime.now())
                .build();

        transactionRepository.save(transaction);

        auditService.log(AuditDTO.builder()
                .entityName("Transaction")
                .entityId(transaction.getTransactionRef())
                .operation("CREATE")
                .oldData(null)
                .newData(CardUtil.toJson(transaction))
                .description("Creación de transacción")
                .userName("system")
                .build()
        );

        return TransactionResponseDTO.builder()
                .responseCode("00")
                .message("Compra exitosa")
                .status(TransactionStatus.APPROVED)
                .transactionRef(request.getTransactionRef())
                .build();
    }

    @Override
    public TransactionResponseDTO cancelTransaction(TransactionRequestDTO request) {
        Card card = cardRepository.findByIdentifier(request.getCardIdentifier())
                .orElse(null);

        if (card == null) {
            return TransactionResponseDTO.builder()
                    .responseCode("01")
                    .message("Tarjeta no existe")
                    .transactionRef(request.getTransactionRef())
                    .build();
        }

        Transaction transaction = transactionRepository.findByCardAndTransactionRef(card, request.getTransactionRef())
                .orElse(null);

        if (transaction == null) {
            return TransactionResponseDTO.builder()
                    .responseCode("02")
                    .message("Numero de referencia inválido")
                    .transactionRef(request.getTransactionRef())
                    .build();
        }

        Duration duration = Duration.between(transaction.getCreatedAt(), LocalDateTime.now());
        if (duration.toMinutes() > 5) {
            return TransactionResponseDTO.builder()
                    .responseCode("03")
                    .message("No se puede anular transacción")
                    .transactionRef(request.getTransactionRef())
                    .build();
        }

        String oldData = CardUtil.toJson(transaction);
        transaction.setStatus(TransactionStatus.CANCELLED);
        transactionRepository.save(transaction);

        auditService.log(AuditDTO.builder()
                .entityName("Transaction")
                .entityId(transaction.getTransactionRef())
                .operation("CANCEL")
                .oldData(oldData)
                .newData(CardUtil.toJson(transaction))
                .description("Anulación de transacción")
                .userName("system")
                .build()
        );

        return TransactionResponseDTO.builder()
                .responseCode("00")
                .message("Compra anulada")
                .transactionRef(request.getTransactionRef())
                .status(TransactionStatus.CANCELLED)
                .build();
    }
}
