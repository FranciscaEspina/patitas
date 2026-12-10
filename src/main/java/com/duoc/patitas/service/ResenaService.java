package com.duoc.patitas.service;

import com.duoc.patitas.dto.ResenaDto;
import com.duoc.patitas.entity.Producto;
import com.duoc.patitas.entity.Resena;
import com.duoc.patitas.entity.Rol;
import com.duoc.patitas.entity.Usuario;
import com.duoc.patitas.repository.ProductoRepository;
import com.duoc.patitas.repository.ResenaRepository;
import com.duoc.patitas.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ResenaService {

    private final ResenaRepository resenaRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    public ResenaService(ResenaRepository resenaRepository, ProductoRepository productoRepository,
                         UsuarioRepository usuarioRepository) {
        this.resenaRepository = resenaRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public List<ResenaDto> listar(Long productoId) {
        List<Resena> lista = productoId == null
                ? resenaRepository.findAllByOrderByFechaDesc()
                : resenaRepository.findByProductoIdOrderByFechaDesc(productoId);
        return lista.stream().map(ResenaDto::from).toList();
    }

    @Transactional(readOnly = true)
    public ResenaDto obtener(Long id) {
        return ResenaDto.from(buscar(id));
    }

    /** Un usuario autenticado puede dejar una sola reseña por producto. */
    @Transactional
    public ResenaDto crear(ResenaDto dto, String correo) {
        Usuario usuario = usuarioActual(correo);
        Producto producto = productoRepository.findById(dto.productoId()).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.BAD_REQUEST, "El producto indicado no existe"));
        if (resenaRepository.existsByUsuarioAndProducto(usuario, producto)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya dejaste una reseña para este producto");
        }
        Resena r = new Resena();
        r.setProducto(producto);
        r.setUsuario(usuario);
        r.setCalificacion(dto.calificacion());
        r.setComentario(dto.comentario());
        r.setFecha(LocalDateTime.now());
        return ResenaDto.from(resenaRepository.save(r));
    }

    /** Solo el autor de la reseña o un ADMINISTRADOR pueden editarla. */
    @Transactional
    public ResenaDto actualizar(Long id, ResenaDto dto, String correo) {
        Resena r = buscar(id);
        verificarAutoria(r, usuarioActual(correo));
        r.setCalificacion(dto.calificacion());
        r.setComentario(dto.comentario());
        return ResenaDto.from(resenaRepository.save(r));
    }

    /** Solo el autor de la reseña o un ADMINISTRADOR pueden eliminarla. */
    @Transactional
    public void eliminar(Long id, String correo) {
        Resena r = buscar(id);
        verificarAutoria(r, usuarioActual(correo));
        resenaRepository.delete(r);
    }

    private void verificarAutoria(Resena r, Usuario solicitante) {
        boolean esAutor = r.getUsuario().getId().equals(solicitante.getId());
        boolean esAdmin = solicitante.getRol() == Rol.ADMINISTRADOR;
        if (!esAutor && !esAdmin) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solo el autor o un administrador pueden modificar esta reseña");
        }
    }

    private Usuario usuarioActual(String correo) {
        return usuarioRepository.findByCorreo(correo).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sesión inválida"));
    }

    private Resena buscar(Long id) {
        return resenaRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Reseña no encontrada"));
    }
}
