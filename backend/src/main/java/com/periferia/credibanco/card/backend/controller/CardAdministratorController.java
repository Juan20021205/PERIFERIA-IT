package com.periferia.credibanco.card.backend.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.periferia.credibanco.card.backend.dto.card.CardRequestDTO;
import com.periferia.credibanco.card.backend.dto.card.CardResponseDTO;
import com.periferia.credibanco.card.backend.dto.card.EnrollRequestDTO;
import com.periferia.credibanco.card.backend.model.enums.OperationType;
import com.periferia.credibanco.card.backend.service.interfaces.CardService;
import com.periferia.credibanco.card.backend.util.ResponseStatusMapper;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/card")
public class CardAdministratorController {

    private final CardService cardService;

    @PostMapping("/create")
    public ResponseEntity<CardResponseDTO> createCard(@Valid @RequestBody CardRequestDTO request) {
        CardResponseDTO resp = cardService.createCard(request);
        return ResponseEntity.status(ResponseStatusMapper.map(OperationType.CREATE.name(), resp.getResponseCode()))
                .body(resp);
    }

    @PutMapping("/enroll")
    public ResponseEntity<CardResponseDTO> enrolCard(@Valid @RequestBody EnrollRequestDTO request) {
        CardResponseDTO resp = cardService.enrollCard(request);
        return ResponseEntity.status(ResponseStatusMapper.map(OperationType.ENROLL.name(), resp.getResponseCode()))
                .body(resp);
    }

    @GetMapping("/get/{identifier}")
    public ResponseEntity<CardResponseDTO> getCard(@PathVariable String identifier) {
        CardResponseDTO resp = cardService.getCard(identifier);
        return ResponseEntity.status(ResponseStatusMapper.map(OperationType.GET.name(), resp.getResponseCode()))
                .body(resp);
    }

    @DeleteMapping("/delete/{identifier}")
    public ResponseEntity<CardResponseDTO> deleteCard(@PathVariable String identifier) {
        CardResponseDTO resp = cardService.deleteCard(identifier);
        return ResponseEntity.status(ResponseStatusMapper.map(OperationType.DELETE.name(), resp.getResponseCode()))
                .body(resp);
    }
}
