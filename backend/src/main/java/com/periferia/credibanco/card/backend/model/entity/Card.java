package com.periferia.credibanco.card.backend.model.entity;

import java.time.LocalDate;
import java.util.List;

import com.periferia.credibanco.card.backend.model.enums.CardStatus;
import com.periferia.credibanco.card.backend.model.enums.CardType;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "card")
public class Card {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String pan;
    private String identifier;
    private String panMasked;
    private String holder;
    private String cc;

    @Enumerated(EnumType.STRING)
    private CardType type;
    private String phone;

    @Enumerated(EnumType.STRING)
    private CardStatus status;
    private int validationStatus;
    private LocalDate createdAt;

    @OneToMany(mappedBy = "card", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Transaction> transaction;
}
