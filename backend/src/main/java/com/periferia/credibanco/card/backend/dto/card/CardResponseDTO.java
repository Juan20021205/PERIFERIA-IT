package com.periferia.credibanco.card.backend.dto.card;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.periferia.credibanco.card.backend.model.enums.CardStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class CardResponseDTO {
    private String responseCode;
    private String message;
    private int validationNumber;
    private String maskedPan;
    private String holder;
    private String cc;
    private String phone;
    private CardStatus status;
    private String identifier;
}
