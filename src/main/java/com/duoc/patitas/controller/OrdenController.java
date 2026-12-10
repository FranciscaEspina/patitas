package com.duoc.patitas.controller;

import com.duoc.patitas.dto.ActualizarOrdenRequest;
import com.duoc.patitas.dto.CrearOrdenRequest;
import com.duoc.patitas.dto.OrdenDto;
import com.duoc.patitas.service.OrdenService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ordenes")
@Tag(name = "Órdenes", description = "Compras: crear (valida stock y cupón), consultar, cambiar de estado y eliminar")
public class OrdenController {

    private final OrdenService ordenService;

    public OrdenController(OrdenService ordenService) {
        this.ordenService = ordenService;
    }

    @Operation(summary = "Crear orden (visitante o cliente). Valida stock, aplica cupón, calcula el total y descuenta el stock")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrdenDto crear(@Valid @RequestBody CrearOrdenRequest request, Authentication authentication) {
        // Si viene con token válido, la orden queda asociada al usuario; si es visitante, authentication es anónimo
        String correo = authentication != null && authentication.isAuthenticated()
                && !"anonymousUser".equals(authentication.getName()) ? authentication.getName() : null;
        return ordenService.crear(request, correo);
    }

    @Operation(summary = "Listar todas las órdenes (ADMINISTRADOR, VENDEDOR)")
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','VENDEDOR')")
    public List<OrdenDto> listar() {
        return ordenService.listarTodas();
    }

    @Operation(summary = "Historial de compras del usuario autenticado")
    @GetMapping("/mis-ordenes")
    public List<OrdenDto> misOrdenes(Authentication authentication) {
        return ordenService.listarDeUsuario(authentication.getName());
    }

    @Operation(summary = "Obtener una orden (personal o dueño de la orden)")
    @GetMapping("/{id}")
    public OrdenDto obtener(@PathVariable Long id, Authentication authentication) {
        return ordenService.obtener(id, authentication.getName());
    }

    @Operation(summary = "Actualizar estado y dirección de una orden (ADMINISTRADOR, VENDEDOR). Al cancelar se devuelve el stock")
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','VENDEDOR')")
    public OrdenDto actualizar(@PathVariable Long id, @Valid @RequestBody ActualizarOrdenRequest request) {
        return ordenService.actualizar(id, request);
    }

    @Operation(summary = "Eliminar una orden (solo ADMINISTRADOR)")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public void eliminar(@PathVariable Long id) {
        ordenService.eliminar(id);
    }
}
