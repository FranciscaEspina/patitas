package com.duoc.patitas.controller;

import com.duoc.patitas.dto.MarcaDto;
import com.duoc.patitas.service.MarcaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/marcas")
@Tag(name = "Marcas", description = "CRUD de marcas. Lectura pública; escritura solo ADMINISTRADOR")
public class MarcaController {

    private final MarcaService service;

    public MarcaController(MarcaService service) {
        this.service = service;
    }

    @Operation(summary = "Listar marcas")
    @GetMapping
    public List<MarcaDto> listar() {
        return service.listar();
    }

    @Operation(summary = "Obtener marca por id")
    @GetMapping("/{id}")
    public MarcaDto obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @Operation(summary = "Crear marca (solo ADMINISTRADOR)")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public MarcaDto crear(@Valid @RequestBody MarcaDto dto) {
        return service.crear(dto);
    }

    @Operation(summary = "Actualizar marca (solo ADMINISTRADOR)")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public MarcaDto actualizar(@PathVariable Long id, @Valid @RequestBody MarcaDto dto) {
        return service.actualizar(id, dto);
    }

    @Operation(summary = "Eliminar marca (solo ADMINISTRADOR)")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }
}
