package com.periferia.credibanco.card.backend.service.impl;

import java.time.LocalDate;
import java.util.Random;

import org.springframework.stereotype.Service;

import com.periferia.credibanco.card.backend.dto.card.CardRequestDTO;
import com.periferia.credibanco.card.backend.dto.card.CardResponseDTO;
import com.periferia.credibanco.card.backend.dto.card.EnrollRequestDTO;
import com.periferia.credibanco.card.backend.exception.NotFoundException;
import com.periferia.credibanco.card.backend.model.entity.Card;
import com.periferia.credibanco.card.backend.model.enums.CardStatus;
import com.periferia.credibanco.card.backend.repository.CardRepository;
import com.periferia.credibanco.card.backend.service.interfaces.AuditLogService;
import com.periferia.credibanco.card.backend.service.interfaces.CardService;
import com.periferia.credibanco.card.backend.util.CardUtil;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;

@Log4j2
@Service
@RequiredArgsConstructor
public class CardServiceImpl implements CardService {

    private final CardRepository repository;
    private final AuditLogService auditService;

    @Override
    public CardResponseDTO createCard(CardRequestDTO request) {
        log.info("Creating new card for holder: {}", request.getHolder());
        try {
            int validationNumber = new Random().nextInt(100) + 1;
            String identifier = CardUtil.generateIdentifier(request.getPan());
            String maskedPan = CardUtil.maskPan(request.getPan());

            Card card = Card.builder()
                    .pan(request.getPan())
                    .panMasked(maskedPan)
                    .identifier(identifier)
                    .holder(request.getHolder())
                    .cc(request.getCc())
                    .phone(request.getPhone())
                    .type(request.getType())
                    .status(CardStatus.CREATED)
                    .validationStatus(validationNumber)
                    .createdAt(LocalDate.now())
                    .build();

            repository.save(card);

            auditService.log(CardUtil.createAuditDTO("Card", card.getIdentifier(), "CREATE", null, card,
                    "Creación de tarjeta", "system"));

            log.info("Card saved with ID: {}", card.getId());
            return CardResponseDTO.builder()
                    .responseCode("00")
                    .message("Success")
                    .validationNumber(validationNumber)
                    .maskedPan(maskedPan)
                    .identifier(identifier)
                    .build();

        } catch (Exception e) {
            return CardResponseDTO.builder()
                    .responseCode("01")
                    .message("Failed: " + e.getMessage())
                    .build();
        }
    }

    @Override
    public CardResponseDTO enrollCard(EnrollRequestDTO request) {
        Card card = repository
                .findByIdentifier(request.getIdentifier())
                .orElseThrow(() -> new NotFoundException("Tarjeta no existe"));

        String oldData = CardUtil.toJson(card);
        String maskedPan = CardUtil.maskPan(card.getPan());

        if (card.getValidationStatus() != request.getValidationStatus()) {
            return CardResponseDTO.builder()
                    .responseCode("02")
                    .message("Número de validación inválido")
                    .maskedPan(maskedPan)
                    .build();
        }

        card.setStatus(CardStatus.ENROLLED);
        repository.save(card);

        auditService.log(CardUtil.createAuditDTO("Card", card.getIdentifier(), "ENROLL", oldData, card,
                "Enrolamiento de tarjeta", "system"));

        return CardResponseDTO.builder()
                .responseCode("00")
                .message("Éxito")
                .maskedPan(maskedPan)
                .build();
    }

    @Override
    public CardResponseDTO getCard(String identifier) {
        Card card = repository.findByIdentifier(identifier)
                .orElseThrow(() -> new NotFoundException("Tarjeta no existe"));

        auditService.log(CardUtil.createAuditDTO("Card", card.getIdentifier(), "READ", null, card,
                "Consulta de tarjeta", "system"));

        String maskedPan = CardUtil.maskPan(card.getPan());
        return CardResponseDTO.builder()
                .maskedPan(maskedPan)
                .holder(card.getHolder())
                .cc(card.getCc())
                .phone(card.getPhone())
                .status(card.getStatus())
                .responseCode("00")
                .build();
    }

    @Override
    public CardResponseDTO deleteCard(String identifier) {
        Card card = repository.findByIdentifier(identifier)
                .orElseThrow(() -> new NotFoundException("No se ha eliminado la tarjeta"));

        String oldData = CardUtil.toJson(card);

        card.setStatus(CardStatus.INACTIVE);
        repository.save(card);

        auditService.log(CardUtil.createAuditDTO("Card", card.getIdentifier(), "DELETE", oldData, card,
                "Eliminación de tarjeta", "system"));

        return CardResponseDTO.builder()
                .responseCode("00")
                .message("Se ha eliminado la tarjeta")
                .build();
    }
}
