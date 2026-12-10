package com.duoc.patitas.dto;

import com.duoc.patitas.entity.Categoria;
import jakarta.validation.constraints.*;

public record CategoriaDto(
        Long id,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "Máximo 100 caracteres")
        String nombre,

        @Size(max = 255, message = "Máximo 255 caracteres")
        String descripcion) {

    public static CategoriaDto from(Categoria e) {
        return new CategoriaDto(e.getId(), e.getNombre(), e.getDescripcion());
    }
}
