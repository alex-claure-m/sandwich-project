package com.example.sandwich.repository;

import com.example.sandwich.domain.compra.Comprador;
import com.example.sandwich.domain.productos.Variante;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VarianteRepository extends JpaRepository<Variante,Long> {

}
