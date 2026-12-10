package com.duoc.patitas.dto;

import com.duoc.patitas.entity.Proveedor;
import jakarta.validation.constraints.*;

public record ProveedorDto(
        Long id,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "Máximo 100 caracteres")
        String nombre,

        @NotBlank(message = "El RUT es obligatorio")
        @Pattern(regexp = "^[0-9]{7,8}-[0-9kK]$", message = "Formato de RUT: 12345678-9")
        String rut,

        @Email(message = "Correo inválido")
        @Size(max = 100, message = "Máximo 100 caracteres")
        String correo,

        @Size(max = 20, message = "Máximo 20 caracteres")
        String telefono,

        @Size(max = 200, message = "Máximo 200 caracteres")
        String direccion) {

    public static ProveedorDto from(Proveedor e) {
        return new ProveedorDto(e.getId(), e.getNombre(), e.getRut(), e.getCorreo(), e.getTelefono(), e.getDireccion());
    }
}
