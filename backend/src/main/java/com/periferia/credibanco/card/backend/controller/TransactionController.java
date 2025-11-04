package com.periferia.credibanco.card.backend.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.periferia.credibanco.card.backend.dto.transaction.TransactionRequestDTO;
import com.periferia.credibanco.card.backend.dto.transaction.TransactionResponseDTO;
import com.periferia.credibanco.card.backend.service.interfaces.TransactionService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/transaction")
public class TransactionController {
    private final TransactionService transactionService;

    @PostMapping("/create")
    public ResponseEntity<TransactionResponseDTO> createTransaction(@RequestBody TransactionRequestDTO request) {
        return ResponseEntity.ok(transactionService.createTransaction(request));
    }

    @PutMapping("/cancel")
    public ResponseEntity<TransactionResponseDTO> cancelTransaction(@RequestBody TransactionRequestDTO request) {
        return ResponseEntity.ok(transactionService.cancelTransaction(request));
    }
}
