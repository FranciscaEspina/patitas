package com.duoc.patitas.service;

import com.duoc.patitas.dto.MarcaDto;
import com.duoc.patitas.entity.Marca;
import com.duoc.patitas.repository.MarcaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class MarcaService {

    private final MarcaRepository repository;

    public MarcaService(MarcaRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<MarcaDto> listar() {
        return repository.findAll().stream().map(MarcaDto::from).toList();
    }

    @Transactional(readOnly = true)
    public MarcaDto obtener(Long id) {
        return MarcaDto.from(buscar(id));
    }

    @Transactional
    public MarcaDto crear(MarcaDto dto) {
        if (repository.existsByNombreIgnoreCase(dto.nombre().trim())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un/a marca con ese nombre");
        }
        Marca e = new Marca();
        aplicar(e, dto);
        return MarcaDto.from(repository.save(e));
    }

    @Transactional
    public MarcaDto actualizar(Long id, MarcaDto dto) {
        Marca e = buscar(id);
        if (repository.existsByNombreIgnoreCaseAndIdNot(dto.nombre().trim(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un/a marca con ese nombre");
        }
        aplicar(e, dto);
        return MarcaDto.from(repository.save(e));
    }

    @Transactional
    public void eliminar(Long id) {
        repository.delete(buscar(id));
        repository.flush(); // si tiene registros relacionados, falla aquí con 409
    }

    private void aplicar(Marca e, MarcaDto dto) {
        e.setNombre(dto.nombre().trim());
        e.setPaisOrigen(dto.paisOrigen());
    }

    private Marca buscar(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Marca no encontrado/a"));
    }
}
