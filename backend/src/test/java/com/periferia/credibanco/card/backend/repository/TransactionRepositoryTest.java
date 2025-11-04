package com.periferia.credibanco.card.backend.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.test.context.ActiveProfiles;

import com.periferia.credibanco.card.backend.model.entity.Card;
import com.periferia.credibanco.card.backend.model.entity.Transaction;
import com.periferia.credibanco.card.backend.model.enums.CardStatus;
import com.periferia.credibanco.card.backend.model.enums.CardType;
import com.periferia.credibanco.card.backend.model.enums.TransactionStatus;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE) // usa H2 configurado
public class TransactionRepositoryTest {

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private CardRepository cardRepository;

    @Test
    public void saveTransaction_shouldPersist() {
        Card card = Card.builder()
                .identifier("id-123")
                .status(CardStatus.ENROLLED)
                .type(CardType.CREDIT)
                .createdAt(LocalDate.now())
                .holder("John Doe")
                .cc("123")
                .pan("1234567890123456")
                .panMasked("************3456")
                .phone("3001234567")
                .validationStatus(1)
                .build();
        cardRepository.save(card);

        Transaction trx = Transaction.builder()
                .transactionRef("TRX123")
                .card(card)
                .totalAmount(100.0)
                .purchaseAddress("Calle 123")
                .status(TransactionStatus.APPROVED)
                .createdAt(LocalDateTime.now())
                .build();

        Transaction saved = transactionRepository.save(trx);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getCard().getIdentifier()).isEqualTo("id-123");
        assertThat(saved.getStatus()).isEqualTo(TransactionStatus.APPROVED);
    }

    @Test
    public void findByCardAndTransactionRef_shouldReturnTransaction() {
        Card card = Card.builder()
                .identifier("id-123")
                .status(CardStatus.ENROLLED)
                .type(CardType.CREDIT)
                .createdAt(LocalDate.now())
                .holder("John Doe")
                .cc("123")
                .pan("1234567890123456")
                .panMasked("************3456")
                .phone("3001234567")
                .validationStatus(1)
                .build();
        cardRepository.save(card);

        Transaction trx = Transaction.builder()
                .transactionRef("TRX123")
                .card(card)
                .totalAmount(100.0)
                .purchaseAddress("Calle 123")
                .status(TransactionStatus.APPROVED)
                .createdAt(LocalDateTime.now())
                .build();
        transactionRepository.save(trx);

        Optional<Transaction> found = transactionRepository.findByCardAndTransactionRef(card, "TRX123");

        assertThat(found).isPresent();
        assertThat(found.get().getTransactionRef()).isEqualTo("TRX123");
        assertThat(found.get().getCard().getIdentifier()).isEqualTo("id-123");
    }
}
