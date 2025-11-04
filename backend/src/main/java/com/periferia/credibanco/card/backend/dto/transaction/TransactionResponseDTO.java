package com.periferia.credibanco.card.backend.dto.transaction;

import com.periferia.credibanco.card.backend.model.enums.TransactionStatus;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TransactionResponseDTO {
    private String message;
    private String responseCode;
    private String transactionRef;
    private TransactionStatus status;
}
