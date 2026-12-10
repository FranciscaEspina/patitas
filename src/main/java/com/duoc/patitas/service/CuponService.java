package com.duoc.patitas.service;

import com.duoc.patitas.dto.CuponDto;
import com.duoc.patitas.entity.Cupon;
import com.duoc.patitas.repository.CuponRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CuponService {

    private final CuponRepository repository;

    public CuponService(CuponRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<CuponDto> listar() {
        return repository.findAll().stream().map(CuponDto::from).toList();
    }

    @Transactional(readOnly = true)
    public CuponDto obtener(Long id) {
        return CuponDto.from(buscar(id));
    }

    @Transactional
    public CuponDto crear(CuponDto dto) {
        if (repository.existsByCodigoIgnoreCase(dto.codigo().trim())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un/a cupón con ese codigo");
        }
        Cupon e = new Cupon();
        aplicar(e, dto);
        return CuponDto.from(repository.save(e));
    }

    @Transactional
    public CuponDto actualizar(Long id, CuponDto dto) {
        Cupon e = buscar(id);
        if (repository.existsByCodigoIgnoreCaseAndIdNot(dto.codigo().trim(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un/a cupón con ese codigo");
        }
        aplicar(e, dto);
        return CuponDto.from(repository.save(e));
    }

    @Transactional
    public void eliminar(Long id) {
        repository.delete(buscar(id));
        repository.flush(); // si tiene registros relacionados, falla aquí con 409
    }

    /** Valida un cupón para el checkout: debe existir, estar activo, no vencido y con usos disponibles. */
    @Transactional(readOnly = true)
    public CuponDto validar(String codigo) {
        Cupon c = repository.findByCodigoIgnoreCase(codigo.trim()).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "El cupón no existe"));
        verificarVigente(c);
        return CuponDto.from(c);
    }

    /** Reglas de vigencia, reutilizadas por la creación de órdenes. */
    public static void verificarVigente(Cupon c) {
        if (!Boolean.TRUE.equals(c.getActivo())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El cupón no está activo");
        }
        if (c.getFechaExpiracion() != null && !c.getFechaExpiracion().isBlank()
                && java.time.LocalDate.parse(c.getFechaExpiracion()).isBefore(java.time.LocalDate.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El cupón está vencido");
        }
        if (c.getUsosMaximos() != null && c.getUsosMaximos() > 0 && c.getUsosActuales() >= c.getUsosMaximos()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El cupón alcanzó su límite de usos");
        }
    }

    private void aplicar(Cupon e, CuponDto dto) {
        e.setCodigo(dto.codigo().trim().toUpperCase());
        e.setDescuento(dto.descuento());
        e.setActivo(dto.activo() == null || dto.activo());
        e.setFechaExpiracion(dto.fechaExpiracion());
        e.setUsosMaximos(dto.usosMaximos() == null ? 0 : dto.usosMaximos());
    }

    private Cupon buscar(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Cupón no encontrado/a"));
    }
}
