package com.stylemanagement.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.stylemanagement.entity.Producto;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
    List<Producto> findByCategoriaIgnoreCase(String categoria);

    List<Producto> findByNombreContainingIgnoreCase(String nombre);
}
