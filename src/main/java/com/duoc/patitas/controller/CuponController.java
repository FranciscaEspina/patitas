package com.duoc.patitas.controller;

import com.duoc.patitas.dto.CuponDto;
import com.duoc.patitas.service.CuponService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cupones")
@Tag(name = "Cupones", description = "CRUD de cupones. Lectura: ADMINISTRADOR y VENDEDOR; escritura solo ADMINISTRADOR")
public class CuponController {

    private final CuponService service;

    public CuponController(CuponService service) {
        this.service = service;
    }

    @Operation(summary = "Listar cupones")
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','VENDEDOR')")
    public List<CuponDto> listar() {
        return service.listar();
    }

    @Operation(summary = "Validar un cupón por su código (público, se usa en el checkout)")
    @GetMapping("/validar/{codigo}")
    public CuponDto validar(@PathVariable String codigo) {
        return service.validar(codigo);
    }

    @Operation(summary = "Obtener cupón por id")
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','VENDEDOR')")
    public CuponDto obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @Operation(summary = "Crear cupón (solo ADMINISTRADOR)")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public CuponDto crear(@Valid @RequestBody CuponDto dto) {
        return service.crear(dto);
    }

    @Operation(summary = "Actualizar cupón (solo ADMINISTRADOR)")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public CuponDto actualizar(@PathVariable Long id, @Valid @RequestBody CuponDto dto) {
        return service.actualizar(id, dto);
    }

    @Operation(summary = "Eliminar cupón (solo ADMINISTRADOR)")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }
}
