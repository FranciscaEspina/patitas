package com.duoc.patitas.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "cupones")
@Getter @Setter @NoArgsConstructor
public class Cupon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String codigo;

    @Column(nullable = false)
    private Integer descuento;

    @Column(nullable = false)
    private Boolean activo = true;

    @Column(length = 10)
    private String fechaExpiracion;

    @Column(nullable = false)
    private Integer usosMaximos = 0;

    @Column(nullable = false)
    private Integer usosActuales = 0;
}
