package com.periferia.credibanco.card.backend.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.periferia.credibanco.card.backend.model.entity.Card;

public interface CardRepository extends JpaRepository<Card, Long> {
    Optional<Card> findByIdentifier(String identifier);
}
