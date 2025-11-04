package com.periferia.credibanco.card.backend.service.interfaces;

import com.periferia.credibanco.card.backend.dto.transaction.TransactionRequestDTO;
import com.periferia.credibanco.card.backend.dto.transaction.TransactionResponseDTO;

public interface TransactionService {
    public TransactionResponseDTO createTransaction(TransactionRequestDTO request);

    public TransactionResponseDTO cancelTransaction(TransactionRequestDTO request);
}
