package com.duoc.patitas.controller;

import com.duoc.patitas.dto.ResenaDto;
import com.duoc.patitas.service.ResenaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/resenas")
@Tag(name = "Reseñas", description = "Opiniones de clientes sobre los productos. Lectura pública; escritura con sesión (autor o ADMINISTRADOR)")
public class ResenaController {

    private final ResenaService resenaService;

    public ResenaController(ResenaService resenaService) {
        this.resenaService = resenaService;
    }

    @Operation(summary = "Listar reseñas (filtro opcional: productoId)")
    @GetMapping
    public List<ResenaDto> listar(@RequestParam(required = false) Long productoId) {
        return resenaService.listar(productoId);
    }

    @Operation(summary = "Obtener una reseña por id")
    @GetMapping("/{id}")
    public ResenaDto obtener(@PathVariable Long id) {
        return resenaService.obtener(id);
    }

    @Operation(summary = "Crear reseña (usuario autenticado)")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("isAuthenticated()")
    public ResenaDto crear(@Valid @RequestBody ResenaDto dto, Authentication authentication) {
        return resenaService.crear(dto, authentication.getName());
    }

    @Operation(summary = "Actualizar reseña (autor o ADMINISTRADOR)")
    @PutMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResenaDto actualizar(@PathVariable Long id, @Valid @RequestBody ResenaDto dto, Authentication authentication) {
        return resenaService.actualizar(id, dto, authentication.getName());
    }

    @Operation(summary = "Eliminar reseña (autor o ADMINISTRADOR)")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("isAuthenticated()")
    public void eliminar(@PathVariable Long id, Authentication authentication) {
        resenaService.eliminar(id, authentication.getName());
    }
}
