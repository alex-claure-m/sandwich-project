package com.example.sandwich.repository;

import com.example.sandwich.domain.productos.Categoria;
import com.example.sandwich.domain.productos.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long>{
  List<Producto> findByCategoriaAndActivoTrue(Categoria categoria);
}

