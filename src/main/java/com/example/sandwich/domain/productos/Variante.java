package com.example.sandwich.domain.productos;

import com.example.sandwich.domain.PersistenceId;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

//esta sera la clase y entidad encargada de settear los precios y de cambiarlos

@Entity
@Getter
@Setter
public class Variante extends PersistenceId {

  private String nombre;                       // "x12", "Chica (8 porciones)", "1/2 kg"

  @Column(precision = 10, scale = 2)           // hasta 99.999.999,99
  private BigDecimal precio;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "producto_id")
  private Producto producto;
}
