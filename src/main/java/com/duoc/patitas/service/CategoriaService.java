package com.duoc.patitas.service;

import com.duoc.patitas.dto.CategoriaDto;
import com.duoc.patitas.entity.Categoria;
import com.duoc.patitas.repository.CategoriaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CategoriaService {

    private final CategoriaRepository repository;

    public CategoriaService(CategoriaRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<CategoriaDto> listar() {
        return repository.findAll().stream().map(CategoriaDto::from).toList();
    }

    @Transactional(readOnly = true)
    public CategoriaDto obtener(Long id) {
        return CategoriaDto.from(buscar(id));
    }

    @Transactional
    public CategoriaDto crear(CategoriaDto dto) {
        if (repository.existsByNombreIgnoreCase(dto.nombre().trim())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un/a categoría con ese nombre");
        }
        Categoria e = new Categoria();
        aplicar(e, dto);
        return CategoriaDto.from(repository.save(e));
    }

    @Transactional
    public CategoriaDto actualizar(Long id, CategoriaDto dto) {
        Categoria e = buscar(id);
        if (repository.existsByNombreIgnoreCaseAndIdNot(dto.nombre().trim(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un/a categoría con ese nombre");
        }
        aplicar(e, dto);
        return CategoriaDto.from(repository.save(e));
    }

    @Transactional
    public void eliminar(Long id) {
        repository.delete(buscar(id));
        repository.flush(); // si tiene registros relacionados, falla aquí con 409
    }

    private void aplicar(Categoria e, CategoriaDto dto) {
        e.setNombre(dto.nombre().trim());
        e.setDescripcion(dto.descripcion());
    }

    private Categoria buscar(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Categoría no encontrado/a"));
    }
}
