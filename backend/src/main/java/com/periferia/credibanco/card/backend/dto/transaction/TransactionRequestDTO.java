package com.periferia.credibanco.card.backend.dto.transaction;

import lombok.Data;

@Data
public class TransactionRequestDTO {
    private Double totalAmount;
    private String cardIdentifier;
    private String transactionRef;
    private String purchaseAddress;
}
