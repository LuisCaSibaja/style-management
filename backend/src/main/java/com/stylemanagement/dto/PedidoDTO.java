package com.stylemanagement.dto;

import java.time.LocalDate;
import java.util.List;

import com.stylemanagement.entity.EstadoPedido;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

//es un request que se envia desde el front al back para crear un pedido
public class PedidoDTO {
    @NotNull(message = "El cliente es obligatorio")
    private Long idCliente;

    @NotNull(message = "La fecha de entrega es obligatoria")
    private LocalDate  fechaEntrega;

    private String observaciones;

    private EstadoPedido estado;

    private Long version; // Obligatorio al modificar/cancelar para concurrencia optimista

    @NotEmpty(message = "El pedido debe tener al menos un detalle")
    private List<@Valid DetallePedidoDTO> detalles;

    public PedidoDTO() {
    }

    public PedidoDTO(Long idCliente, LocalDate  fechaEntrega, String observaciones, EstadoPedido estado, Long version, List<DetallePedidoDTO> detalles) {
        this.idCliente = idCliente;
        this.fechaEntrega = fechaEntrega;
        this.observaciones = observaciones;
        this.estado = estado;
        this.version = version;
        this.detalles = detalles;
    }

    public Long getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(Long idCliente) {
        this.idCliente = idCliente;
    }

    public LocalDate  getFechaEntrega() {
        return fechaEntrega;
    }

    public void setFechaEntrega(LocalDate  fechaEntrega) {
        this.fechaEntrega = fechaEntrega;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public EstadoPedido getEstado() {
        return estado;
    }

    public void setEstado(EstadoPedido estado) {
        this.estado = estado;
    }

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }

    public List<DetallePedidoDTO> getDetalles() {
        return detalles;
    }

    public void setDetalles(List<DetallePedidoDTO> detalles) {
        this.detalles = detalles;
    }
}
