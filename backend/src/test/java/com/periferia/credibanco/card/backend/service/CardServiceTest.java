package com.periferia.credibanco.card.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.context.ActiveProfiles;

import com.periferia.credibanco.card.backend.dto.audit.AuditDTO;
import com.periferia.credibanco.card.backend.dto.card.CardRequestDTO;
import com.periferia.credibanco.card.backend.dto.card.CardResponseDTO;
import com.periferia.credibanco.card.backend.dto.card.EnrollRequestDTO;
import com.periferia.credibanco.card.backend.exception.NotFoundException;
import com.periferia.credibanco.card.backend.model.entity.Card;
import com.periferia.credibanco.card.backend.model.enums.CardStatus;
import com.periferia.credibanco.card.backend.model.enums.CardType;
import com.periferia.credibanco.card.backend.repository.CardRepository;
import com.periferia.credibanco.card.backend.service.impl.CardServiceImpl;
import com.periferia.credibanco.card.backend.service.interfaces.AuditLogService;

@ActiveProfiles("test")
@ExtendWith(MockitoExtension.class)
public class CardServiceTest {
    @Mock
    private CardRepository repository;

    @Mock
    private AuditLogService auditService;

    @InjectMocks
    private CardServiceImpl service;

    private Card sampleCard;

    @BeforeEach
    public void setup() {
        sampleCard = Card.builder()
                .id(1L)
                .pan("1234567890123456")
                .identifier("id-123")
                .panMasked("123456******3456")
                .holder("Juan")
                .cc("1033680242")
                .phone("3001230067")
                .type(CardType.CREDIT)
                .status(CardStatus.CREATED)
                .validationStatus(42)
                .createdAt(LocalDate.now())
                .build();
    }

    @Test
    public void createCard_success_returns00() {
        CardRequestDTO req = new CardRequestDTO();
        req.setPan("1234567890123456");
        req.setHolder("Juan");
        req.setCc("1033680242");
        req.setPhone("3001234567");
        req.setType(CardType.CREDIT);

        when(repository.save(any(Card.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CardResponseDTO resp = service.createCard(req);

        assertEquals(resp.getResponseCode(), "00");
        assertNotNull(resp.getIdentifier());
        assertTrue(resp.getMaskedPan().startsWith("123456"));
        verify(repository, times(1)).save(any(Card.class));
        verify(auditService, times(1)).log(any(AuditDTO.class));
    }

    @Test
    public void enrollCard_success_changesStatus() {
        when(repository.findByIdentifier("id-123")).thenReturn(Optional.of(sampleCard));

        EnrollRequestDTO req = new EnrollRequestDTO();
        req.setIdentifier("id-123");
        req.setValidationStatus(42);

        CardResponseDTO resp = service.enrollCard(req);

        assertEquals(resp.getResponseCode(), "00");
        assertEquals(sampleCard.getStatus(), CardStatus.ENROLLED);
        verify(repository).save(sampleCard);
        verify(auditService, times(1)).log(any(AuditDTO.class));
    }

    @Test
    public void enrollCard_invalidValidation_returns02() {
        when(repository.findByIdentifier("id-123")).thenReturn(Optional.of(sampleCard));

        EnrollRequestDTO req = new EnrollRequestDTO();
        req.setIdentifier("id-123");
        req.setValidationStatus(1);

        CardResponseDTO resp = service.enrollCard(req);

        assertEquals(resp.getResponseCode(), "02");
        verify(repository, never()).save(sampleCard);
    }

    @Test
    public void enrollcard_notFound_throwsNotFoundException() {
        when(repository.findByIdentifier("id-x")).thenReturn(Optional.empty());

        EnrollRequestDTO req = new EnrollRequestDTO();
        req.setIdentifier("id-x");
        req.setValidationStatus(1);

        assertThrows(NotFoundException.class, () -> service.enrollCard(req));
        verify(repository, never()).save(any(Card.class));
    }

    @Test
    public void getCard_success_returnsCard() {
        when(repository.findByIdentifier("id-123")).thenReturn(Optional.of(sampleCard));
        CardResponseDTO resp = service.getCard("id-123");
        assertEquals(resp.getHolder(), "Juan");
        assertEquals(resp.getCc(), "1033680242");
        assertEquals(resp.getStatus(), CardStatus.CREATED);
        verify(auditService, times(1)).log(any(AuditDTO.class));
    }

    @Test
    public void getCard_notFound_throws() {
        when(repository.findByIdentifier("id-x")).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> service.getCard("id-x"));
    }

    @Test
    public void deleteCard_success_setsInactive() {
        when(repository.findByIdentifier("id-123")).thenReturn(Optional.of(sampleCard));

        CardResponseDTO resp = service.deleteCard("id-123");

        assertEquals(resp.getResponseCode(), "00");
        assertEquals(resp.getMessage(), "Se ha eliminado la tarjeta");
        verify(repository).save(sampleCard);
        verify(auditService, times(1)).log(any(AuditDTO.class));
    }

    @Test
    public void deleteCard_fail_throwNotFoundException() {
        when(repository.findByIdentifier("id-x")).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> service.deleteCard("id-x"));
    }
}
