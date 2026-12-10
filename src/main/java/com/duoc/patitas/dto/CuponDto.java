package com.duoc.patitas.dto;

import com.duoc.patitas.entity.Cupon;
import jakarta.validation.constraints.*;

public record CuponDto(
        Long id,

        @NotBlank(message = "El código es obligatorio")
        @Size(max = 30, message = "Máximo 30 caracteres")
        String codigo,

        @NotNull(message = "El descuento es obligatorio")
        @Min(value = 1, message = "El descuento mínimo es 1%")
        @Max(value = 90, message = "El descuento máximo es 90%")
        Integer descuento,

        Boolean activo,

        @Pattern(regexp = "^$|^\\d{4}-\\d{2}-\\d{2}$", message = "Formato de fecha: AAAA-MM-DD")
        String fechaExpiracion,

        @Min(value = 0, message = "No puede ser negativo (0 = ilimitado)")
        Integer usosMaximos,

        Integer usosActuales) {

    public static CuponDto from(Cupon e) {
        return new CuponDto(e.getId(), e.getCodigo(), e.getDescuento(), e.getActivo(), e.getFechaExpiracion(), e.getUsosMaximos(), e.getUsosActuales());
    }
}
