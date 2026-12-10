package com.duoc.patitas.controller;

import com.duoc.patitas.dto.ProveedorDto;
import com.duoc.patitas.service.ProveedorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/proveedores")
@Tag(name = "Proveedores", description = "CRUD de proveedores. Lectura: ADMINISTRADOR y VENDEDOR; escritura solo ADMINISTRADOR")
public class ProveedorController {

    private final ProveedorService service;

    public ProveedorController(ProveedorService service) {
        this.service = service;
    }

    @Operation(summary = "Listar proveedores")
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','VENDEDOR')")
    public List<ProveedorDto> listar() {
        return service.listar();
    }

    @Operation(summary = "Obtener proveedor por id")
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','VENDEDOR')")
    public ProveedorDto obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @Operation(summary = "Crear proveedor (solo ADMINISTRADOR)")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ProveedorDto crear(@Valid @RequestBody ProveedorDto dto) {
        return service.crear(dto);
    }

    @Operation(summary = "Actualizar proveedor (solo ADMINISTRADOR)")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ProveedorDto actualizar(@PathVariable Long id, @Valid @RequestBody ProveedorDto dto) {
        return service.actualizar(id, dto);
    }

    @Operation(summary = "Eliminar proveedor (solo ADMINISTRADOR)")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }
}
