package com.stylemanagement.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.stylemanagement.entity.DetallePedido;

public interface DetallePedidoRepository extends JpaRepository<DetallePedido, Long> {
    List<DetallePedido> findByPedido_IdPedido(Long idPedido);
}
