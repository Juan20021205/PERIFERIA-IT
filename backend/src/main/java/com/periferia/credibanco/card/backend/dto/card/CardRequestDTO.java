package com.periferia.credibanco.card.backend.dto.card;

import com.periferia.credibanco.card.backend.model.enums.CardType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CardRequestDTO {

    @NotBlank(message = "El PAN es requerido")
    @Pattern(regexp = "^\\d{16,19}$", message = "El PAN debe tener entre 16 y 19 dígitos")
    private String pan;

    @NotBlank(message = "El titular es requerido")
    @Size(min = 1, max = 100, message = "El titular debe tener máximo 100 caracteres")
    private String holder;

    @NotBlank(message = "La cédula es requerida")
    @Pattern(regexp = "^\\d{10,15}$", message = "La cédula debe tener entre 10 y 15 caracteres")
    private String cc;

    @NotNull(message = "El tipo de tarjeta es requerido (CREDIT, DEBIT)")
    private CardType type;

    @NotBlank(message = "El teléfono es requerido")
    @Pattern(regexp = "^\\d{10}$", message = "El teléfono debe contener exactamente 10 dígitos")
    private String phone;
}
