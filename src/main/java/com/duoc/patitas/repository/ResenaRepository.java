package com.duoc.patitas.repository;

import com.duoc.patitas.entity.Producto;
import com.duoc.patitas.entity.Resena;
import com.duoc.patitas.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ResenaRepository extends JpaRepository<Resena, Long> {
    List<Resena> findAllByOrderByFechaDesc();
    List<Resena> findByProductoIdOrderByFechaDesc(Long productoId);
    boolean existsByUsuarioAndProducto(Usuario usuario, Producto producto);
    void deleteByProducto(Producto producto);
    void deleteByUsuario(Usuario usuario);
}
