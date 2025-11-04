package com.periferia.credibanco.card.backend.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import com.periferia.credibanco.card.backend.model.entity.Card;
import com.periferia.credibanco.card.backend.model.enums.CardType;

@DataJpaTest
@ActiveProfiles("test")
public class CardRepositoryTest {
    @Autowired
    private CardRepository repository;

    @Test
    public void saveAndFindByIdentifier() {
        Card card = Card.builder()
                .pan("1234567890123456")
                .identifier("id-abc-123")
                .panMasked("123456******3456")
                .holder("Juan")
                .cc("1033680242")
                .phone("3001234567")
                .type(CardType.CREDIT)
                .validationStatus(77)
                .createdAt(LocalDate.now())
                .build();

        repository.save(card);
        
        Optional<Card> found = repository.findByIdentifier("id-abc-123");
        assertTrue(found.isPresent(), "La tarjeta deberia existir");
        assertEquals(found.get().getHolder(), "Juan", "El titular debe coincidir");
    }
}
