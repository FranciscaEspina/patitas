package com.duoc.patitas.service;

import com.duoc.patitas.dto.ActualizarOrdenRequest;
import com.duoc.patitas.dto.CrearOrdenRequest;
import com.duoc.patitas.dto.ItemOrdenRequest;
import com.duoc.patitas.dto.OrdenDto;
import com.duoc.patitas.entity.Cupon;
import com.duoc.patitas.entity.DetalleOrden;
import com.duoc.patitas.entity.Orden;
import com.duoc.patitas.entity.Producto;
import com.duoc.patitas.entity.Rol;
import com.duoc.patitas.entity.Usuario;
import com.duoc.patitas.repository.CuponRepository;
import com.duoc.patitas.repository.OrdenRepository;
import com.duoc.patitas.repository.ProductoRepository;
import com.duoc.patitas.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class OrdenService {

    private final OrdenRepository ordenRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;
    private final CuponRepository cuponRepository;

    public OrdenService(OrdenRepository ordenRepository, ProductoRepository productoRepository,
                        UsuarioRepository usuarioRepository, CuponRepository cuponRepository) {
        this.ordenRepository = ordenRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
        this.cuponRepository = cuponRepository;
    }

    /**
     * Lógica de negocio de la compra:
     * 1) une ítems repetidos, 2) valida stock, 3) calcula precios y total desde la base de datos
     * (no confía en los precios enviados por el cliente), 4) aplica el cupón si viene uno válido,
     * 5) descuenta stock y 6) guarda la orden. Todo en una transacción: si algo falla no se descuenta nada.
     */
    @Transactional
    public OrdenDto crear(CrearOrdenRequest r, String correoUsuario) {
        Usuario usuario = correoUsuario == null ? null : usuarioRepository.findByCorreo(correoUsuario).orElse(null);

        Map<Long, Integer> cantidades = new LinkedHashMap<>();
        for (ItemOrdenRequest item : r.items()) {
            cantidades.merge(item.productoId(), item.cantidad(), Integer::sum);
        }

        Orden orden = new Orden();
        orden.setUsuario(usuario);
        orden.setFecha(LocalDateTime.now());
        orden.setEstado("PAGADA");
        orden.setNombre(r.nombre());
        orden.setApellidos(r.apellidos());
        orden.setCorreo(r.correo());
        orden.setCalle(r.calle());
        orden.setDepartamento(r.departamento());
        orden.setRegion(r.region());
        orden.setComuna(r.comuna());
        orden.setIndicaciones(r.indicaciones());

        int subtotal = 0;
        for (Map.Entry<Long, Integer> e : cantidades.entrySet()) {
            Producto p = productoRepository.findByIdForUpdate(e.getKey()).orElseThrow(() ->
                    new ResponseStatusException(HttpStatus.BAD_REQUEST, "El producto " + e.getKey() + " no existe"));
            if (e.getValue() > p.getStock()) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Stock insuficiente para " + p.getNombre()
                        + " (solicitado " + e.getValue() + ", disponible " + p.getStock() + ")");
            }
            int precio = p.precioConDescuento();
            int parcial = precio * e.getValue();

            p.setStock(p.getStock() - e.getValue());

            DetalleOrden d = new DetalleOrden();
            d.setOrden(orden);
            d.setProducto(p);
            d.setNombreProducto(p.getNombre());
            d.setPrecioUnitario(precio);
            d.setCantidad(e.getValue());
            d.setSubtotal(parcial);
            orden.getDetalles().add(d);
            subtotal += parcial;
        }

        int descuento = 0;
        if (r.cuponCodigo() != null && !r.cuponCodigo().isBlank()) {
            Cupon cupon = cuponRepository.findByCodigoIgnoreCase(r.cuponCodigo().trim()).orElseThrow(() ->
                    new ResponseStatusException(HttpStatus.BAD_REQUEST, "El cupón no existe"));
            CuponService.verificarVigente(cupon);
            descuento = (int) Math.round(subtotal * cupon.getDescuento() / 100.0);
            cupon.setUsosActuales(cupon.getUsosActuales() + 1);
            orden.setCuponCodigo(cupon.getCodigo());
        }

        orden.setSubtotal(subtotal);
        orden.setDescuentoCupon(descuento);
        orden.setTotal(subtotal - descuento);
        orden.setNumero(generarNumero());

        return OrdenDto.from(ordenRepository.save(orden));
    }

    @Transactional(readOnly = true)
    public List<OrdenDto> listarTodas() {
        return ordenRepository.findAllByOrderByFechaDesc().stream().map(OrdenDto::from).toList();
    }

    @Transactional(readOnly = true)
    public List<OrdenDto> listarDeUsuario(String correo) {
        Usuario u = usuarioRepository.findByCorreo(correo).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sesión inválida"));
        return ordenRepository.findByUsuarioOrderByFechaDesc(u).stream().map(OrdenDto::from).toList();
    }

    /** Una orden la puede ver el personal (ADMINISTRADOR/VENDEDOR) o el cliente dueño de la orden. */
    @Transactional(readOnly = true)
    public OrdenDto obtener(Long id, String correo) {
        Orden o = buscar(id);
        Usuario solicitante = usuarioRepository.findByCorreo(correo).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sesión inválida"));
        boolean esPersonal = solicitante.getRol() == Rol.ADMINISTRADOR || solicitante.getRol() == Rol.VENDEDOR;
        boolean esDueno = o.getUsuario() != null && o.getUsuario().getId().equals(solicitante.getId());
        if (!esPersonal && !esDueno) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No tienes permiso para ver esta orden");
        }
        return OrdenDto.from(o);
    }

    /** El personal cambia el estado de la orden (y puede corregir la dirección). Al cancelar se devuelve el stock. */
    @Transactional
    public OrdenDto actualizar(Long id, ActualizarOrdenRequest r) {
        Orden o = buscar(id);
        boolean seCancela = "CANCELADA".equals(r.estado()) && !"CANCELADA".equals(o.getEstado());
        if ("CANCELADA".equals(o.getEstado()) && !"CANCELADA".equals(r.estado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Una orden cancelada no se puede reactivar");
        }
        if (seCancela) {
            for (DetalleOrden d : o.getDetalles()) {
                if (d.getProducto() != null) {
                    d.getProducto().setStock(d.getProducto().getStock() + d.getCantidad());
                }
            }
        }
        o.setEstado(r.estado());
        o.setCalle(r.calle());
        o.setDepartamento(r.departamento());
        o.setRegion(r.region());
        o.setComuna(r.comuna());
        o.setIndicaciones(r.indicaciones());
        return OrdenDto.from(ordenRepository.save(o));
    }

    @Transactional
    public void eliminar(Long id) {
        ordenRepository.delete(buscar(id));   // los detalles se eliminan en cascada
    }

    private Orden buscar(Long id) {
        return ordenRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Orden no encontrada"));
    }

    private String generarNumero() {
        String numero;
        do {
            numero = "PF-" + ThreadLocalRandom.current().nextInt(100000, 1000000);
        } while (ordenRepository.existsByNumero(numero));
        return numero;
    }
}
