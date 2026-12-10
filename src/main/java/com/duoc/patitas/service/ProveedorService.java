package com.duoc.patitas.service;

import com.duoc.patitas.dto.ProveedorDto;
import com.duoc.patitas.entity.Proveedor;
import com.duoc.patitas.repository.ProveedorRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProveedorService {

    private final ProveedorRepository repository;

    public ProveedorService(ProveedorRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<ProveedorDto> listar() {
        return repository.findAll().stream().map(ProveedorDto::from).toList();
    }

    @Transactional(readOnly = true)
    public ProveedorDto obtener(Long id) {
        return ProveedorDto.from(buscar(id));
    }

    @Transactional
    public ProveedorDto crear(ProveedorDto dto) {
        if (repository.existsByRutIgnoreCase(dto.rut().trim())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un/a proveedor con ese rut");
        }
        Proveedor e = new Proveedor();
        aplicar(e, dto);
        return ProveedorDto.from(repository.save(e));
    }

    @Transactional
    public ProveedorDto actualizar(Long id, ProveedorDto dto) {
        Proveedor e = buscar(id);
        if (repository.existsByRutIgnoreCaseAndIdNot(dto.rut().trim(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un/a proveedor con ese rut");
        }
        aplicar(e, dto);
        return ProveedorDto.from(repository.save(e));
    }

    @Transactional
    public void eliminar(Long id) {
        repository.delete(buscar(id));
        repository.flush(); // si tiene registros relacionados, falla aquí con 409
    }

    private void aplicar(Proveedor e, ProveedorDto dto) {
        e.setNombre(dto.nombre().trim());
        e.setRut(dto.rut().trim());
        e.setCorreo(dto.correo());
        e.setTelefono(dto.telefono());
        e.setDireccion(dto.direccion());
    }

    private Proveedor buscar(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Proveedor no encontrado/a"));
    }
}
