package com.periferia.credibanco.card.backend.dto.card;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EnrollRequestDTO {
    private String identifier;
    private int validationStatus;
}
