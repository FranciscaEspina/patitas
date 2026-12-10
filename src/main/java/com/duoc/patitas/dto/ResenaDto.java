package com.duoc.patitas.dto;

import com.duoc.patitas.entity.Resena;
import jakarta.validation.constraints.*;

/** Entrada (crear/editar) y salida. productoNombre, usuarioNombre, fecha y usuarioId son solo de salida. */
public record ResenaDto(
        Long id,

        @NotNull(message = "El producto es obligatorio")
        Long productoId,

        @NotNull(message = "La calificación es obligatoria")
        @Min(value = 1, message = "La calificación mínima es 1")
        @Max(value = 5, message = "La calificación máxima es 5")
        Integer calificacion,

        @Size(max = 500, message = "Máximo 500 caracteres")
        String comentario,

        String productoNombre,
        String usuarioNombre,
        String fecha,
        Long usuarioId) {

    public static ResenaDto from(Resena r) {
        return new ResenaDto(r.getId(), r.getProducto().getId(), r.getCalificacion(), r.getComentario(),
                r.getProducto().getNombre(), r.getUsuario().getNombre() + " " + r.getUsuario().getApellidos(),
                r.getFecha().toString(), r.getUsuario().getId());
    }
}
