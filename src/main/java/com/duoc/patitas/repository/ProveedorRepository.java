package com.duoc.patitas.repository;

import com.duoc.patitas.entity.Proveedor;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProveedorRepository extends JpaRepository<Proveedor, Long> {
    boolean existsByRutIgnoreCase(String rut);
    boolean existsByRutIgnoreCaseAndIdNot(String rut, Long id);
}
