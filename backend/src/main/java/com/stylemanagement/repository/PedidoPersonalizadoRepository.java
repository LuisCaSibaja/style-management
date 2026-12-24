package com.stylemanagement.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.stylemanagement.entity.PedidoPersonalizado;

public interface PedidoPersonalizadoRepository
        extends JpaRepository<PedidoPersonalizado, Long>,
                JpaSpecificationExecutor<PedidoPersonalizado> {

    // Listado paginado con filtros dinámicos (Specification) y SIN N+1 para el cliente
    @Override
    @EntityGraph(attributePaths = {"cliente"})
    Page<PedidoPersonalizado> findAll(Specification<PedidoPersonalizado> spec, Pageable pageable);

    // Trae un pedido completo con su cliente, detalles y productos en 1 sola consulta SQL
    @EntityGraph(attributePaths = {"cliente", "detalles", "detalles.producto"})
    @Query("SELECT p FROM PedidoPersonalizado p WHERE p.idPedido = :idPedido")
    Optional<PedidoPersonalizado> findByIdConDetalles(@Param("idPedido") Long idPedido);
}
