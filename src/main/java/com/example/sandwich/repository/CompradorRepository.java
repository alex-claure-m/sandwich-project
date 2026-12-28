package com.example.sandwich.repository;

import com.example.sandwich.domain.compra.Comprador;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CompradorRepository extends JpaRepository<Comprador,Long> {
  Optional<Comprador> findByClienteUsuario(String usuario);
}
