package com.duoc.patitas.dto;

import com.duoc.patitas.entity.Marca;
import jakarta.validation.constraints.*;

public record MarcaDto(
        Long id,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "Máximo 100 caracteres")
        String nombre,

        @Size(max = 80, message = "Máximo 80 caracteres")
        String paisOrigen) {

    public static MarcaDto from(Marca e) {
        return new MarcaDto(e.getId(), e.getNombre(), e.getPaisOrigen());
    }
}
