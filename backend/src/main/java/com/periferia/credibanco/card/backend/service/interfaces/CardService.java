package com.periferia.credibanco.card.backend.service.interfaces;

import com.periferia.credibanco.card.backend.dto.card.CardRequestDTO;
import com.periferia.credibanco.card.backend.dto.card.CardResponseDTO;
import com.periferia.credibanco.card.backend.dto.card.EnrollRequestDTO;

public interface CardService {
    CardResponseDTO getCard(String identifier);

    CardResponseDTO deleteCard(String identifier);

    CardResponseDTO createCard(CardRequestDTO request);

    CardResponseDTO enrollCard(EnrollRequestDTO request);

}
