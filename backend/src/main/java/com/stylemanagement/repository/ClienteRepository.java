package com.stylemanagement.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.stylemanagement.entity.Cliente;

public interface ClienteRepository extends JpaRepository<Cliente, Long>  {
    Optional<Cliente> findByCedula(String cedula);

    boolean existsByCedula(String cedula);
}
