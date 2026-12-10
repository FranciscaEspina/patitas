package com.duoc.patitas.dto;

import com.duoc.patitas.entity.DetalleOrden;
import com.duoc.patitas.entity.Orden;

import java.util.List;

public record OrdenDto(
        Long id, String numero, String fecha, String estado,
        Integer subtotal, Integer descuentoCupon, String cuponCodigo, Integer total,
        String nombre, String apellidos, String correo, String calle, String departamento,
        String region, String comuna, String indicaciones, List<DetalleDto> detalles) {

    public record DetalleDto(Long productoId, String nombre, Integer precioUnitario, Integer cantidad, Integer subtotal) {
        public static DetalleDto from(DetalleOrden d) {
            return new DetalleDto(d.getProducto() == null ? null : d.getProducto().getId(),
                    d.getNombreProducto(), d.getPrecioUnitario(), d.getCantidad(), d.getSubtotal());
        }
    }

    public static OrdenDto from(Orden o) {
        return new OrdenDto(o.getId(), o.getNumero(), o.getFecha().toString(), o.getEstado(),
                o.getSubtotal(), o.getDescuentoCupon(), o.getCuponCodigo(), o.getTotal(),
                o.getNombre(), o.getApellidos(), o.getCorreo(), o.getCalle(), o.getDepartamento(),
                o.getRegion(), o.getComuna(), o.getIndicaciones(),
                o.getDetalles().stream().map(DetalleDto::from).toList());
    }
}
