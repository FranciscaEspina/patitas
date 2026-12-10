package com.duoc.patitas.controller;

import com.duoc.patitas.dto.CategoriaDto;
import com.duoc.patitas.service.CategoriaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categorias")
@Tag(name = "Categorías", description = "CRUD de categorías. Lectura pública; escritura solo ADMINISTRADOR")
public class CategoriaController {

    private final CategoriaService service;

    public CategoriaController(CategoriaService service) {
        this.service = service;
    }

    @Operation(summary = "Listar categorías")
    @GetMapping
    public List<CategoriaDto> listar() {
        return service.listar();
    }

    @Operation(summary = "Obtener categoría por id")
    @GetMapping("/{id}")
    public CategoriaDto obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @Operation(summary = "Crear categoría (solo ADMINISTRADOR)")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public CategoriaDto crear(@Valid @RequestBody CategoriaDto dto) {
        return service.crear(dto);
    }

    @Operation(summary = "Actualizar categoría (solo ADMINISTRADOR)")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public CategoriaDto actualizar(@PathVariable Long id, @Valid @RequestBody CategoriaDto dto) {
        return service.actualizar(id, dto);
    }

    @Operation(summary = "Eliminar categoría (solo ADMINISTRADOR)")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }
}
