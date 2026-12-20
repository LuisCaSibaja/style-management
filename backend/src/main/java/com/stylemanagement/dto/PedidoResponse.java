package com.stylemanagement.dto;

import com.stylemanagement.entity.EstadoPedido;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

//use esta clase con record para simplificar el DTO de respuesta, ya que no necesitamos validaciones ni setters/getters
//evita serializar proxies lazys de Hibernet, ya que solo necesitamos los datos que queremos exponer en la respuesta
public record PedidoResponse(
        Long idPedido,
        Long idCliente,
        String nombreCliente,
        LocalDateTime fechaCreacion,
        LocalDate fechaEntrega,
        EstadoPedido estado,
        String observaciones,
        BigDecimal precioTotal,
        Long version,
        List<DetalleResponse> detalles
) {
    public record DetalleResponse(
            Long idDetalle,
            Long idProducto,
            String nombreProducto,
            String descripcionDiseno,
            String caracteristicas,
            Integer cantidad,
            BigDecimal precio
    ) {}
}
