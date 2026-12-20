package com.stylemanagement.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

//es un request que se envia desde el front al back para crear un detalle de pedido
public class DetallePedidoDTO {
    private Long idProducto;

    @NotBlank(message = "La descripción del diseño es obligatoria")
    private String descripcionDiseno;

    private String caracteristicas;

    @NotNull(message = "La cantidad es obligatoria")
    @Min(value = 1, message = "La cantidad debe ser al menos 1")
    private Integer cantidad;

    @NotNull(message = "El precio es obligatorio")
    @DecimalMin(value = "0.00", message = "El precio no puede ser negativo")
    private BigDecimal precio;

    public DetallePedidoDTO() {
    }

    public DetallePedidoDTO(Long idProducto, String descripcionDiseno, String caracteristicas, Integer cantidad, BigDecimal precio) {
        this.idProducto = idProducto;
        this.descripcionDiseno = descripcionDiseno;
        this.caracteristicas = caracteristicas;
        this.cantidad = cantidad;
        this.precio = precio;
    }

    public Long getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(Long idProducto) {
        this.idProducto = idProducto;
    }

    public String getDescripcionDiseno() {
        return descripcionDiseno;
    }

    public void setDescripcionDiseno(String descripcionDiseno) {
        this.descripcionDiseno = descripcionDiseno;
    }

    public String getCaracteristicas() {
        return caracteristicas;
    }

    public void setCaracteristicas(String caracteristicas) {
        this.caracteristicas = caracteristicas;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }
    
}
