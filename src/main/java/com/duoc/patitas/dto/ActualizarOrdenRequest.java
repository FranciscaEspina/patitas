package com.duoc.patitas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Edición de una orden por el personal: cambia su estado y/o los datos de entrega. */
public record ActualizarOrdenRequest(
        @NotBlank(message = "El estado es obligatorio")
        @Pattern(regexp = "^(PAGADA|PREPARANDO|ENVIADA|ENTREGADA|CANCELADA)$",
                message = "Estado válido: PAGADA, PREPARANDO, ENVIADA, ENTREGADA o CANCELADA")
        String estado,

        @NotBlank(message = "La calle es obligatoria") String calle,
        String departamento,
        @NotBlank(message = "La región es obligatoria") String region,
        @NotBlank(message = "La comuna es obligatoria") String comuna,
        @Size(max = 500, message = "Máximo 500 caracteres") String indicaciones) {
}
