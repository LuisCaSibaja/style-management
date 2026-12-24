package com.stylemanagement.repository;

import java.time.LocalDate;
import java.util.Optional;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.stylemanagement.entity.EstadoPedido;
import com.stylemanagement.entity.PedidoPersonalizado;

public interface PedidoPersonalizadoRepository extends JpaRepository<PedidoPersonalizado, Long>, JpaSpecificationExecutor<PedidoPersonalizado> {

    // Listado paginado con filtros opcionales (Specification) y SIN N+1 para el cliente
    // Listado paginado con filtros opcionales y SIN N+1 para el cliente
    @EntityGraph(attributePaths = {"cliente"})
    @Query(
        value = "SELECT p FROM PedidoPersonalizado p " +
                "WHERE (:estado IS NULL OR p.estado = :estado) " +
                "AND (:idCliente IS NULL OR p.cliente.idCliente = :idCliente) " +
                "AND (:fechaEntrega IS NULL OR p.fechaEntrega = :fechaEntrega)",
        countQuery = "SELECT COUNT(p) FROM PedidoPersonalizado p " +
                     "WHERE (:estado IS NULL OR p.estado = :estado) " +
                     "AND (:idCliente IS NULL OR p.cliente.idCliente = :idCliente) " +
                     "AND (:fechaEntrega IS NULL OR p.fechaEntrega = :fechaEntrega)"
    )
    Page<PedidoPersonalizado> buscarConFiltros(
            @Param("estado") EstadoPedido estado,
            @Param("idCliente") Long idCliente,
            @Param("fechaEntrega") LocalDate fechaEntrega,
            Pageable pageable
    );
    // Trae un pedido completo con su cliente, detalles y productos en 1 sola consulta SQL
    @EntityGraph(attributePaths = {"cliente", "detalles", "detalles.producto"})
    @Query("SELECT p FROM PedidoPersonalizado p WHERE p.idPedido = :idPedido")
    Optional<PedidoPersonalizado> findByIdConDetalles(@Param("idPedido") Long idPedido);
}
