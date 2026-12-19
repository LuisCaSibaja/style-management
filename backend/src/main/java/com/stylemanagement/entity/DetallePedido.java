package com.stylemanagement.entity;

import java.math.BigDecimal;

import jakarta.persistence.*;
@Entity
@Table(name = "detalle_pedido")
public class DetallePedido {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_detalle")
    private Long idDetalle;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_pedido", nullable = false)
    private PedidoPersonalizado pedido;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_producto")
    private Producto producto;

    @Column(name = "descripcion_diseno", nullable = false, columnDefinition = "TEXT")
    private String descripcionDiseno;

    @Column(name = "caracteristicas", length = 255)
    private String caracteristicas;

    @Column(name = "cantidad", nullable = false)
    private Integer cantidad;

    @Column(name = "precio", nullable = false, precision = 12, scale = 2)
    private BigDecimal precio;

    public DetallePedido() {}
    public DetallePedido(Producto producto, String descripcionDiseno, String caracteristicas, Integer cantidad, BigDecimal precio) {
        this.producto = producto;
        this.descripcionDiseno = descripcionDiseno;
        this.caracteristicas = caracteristicas;
        this.cantidad = cantidad;
        this.precio = precio;
    }

    public Long getIdDetalle() { return idDetalle; }
    public void setIdDetalle(Long idDetalle) { this.idDetalle = idDetalle; }

    public PedidoPersonalizado getPedido() { return pedido; }
    public void setPedido(PedidoPersonalizado pedido) { this.pedido = pedido; }

    public Producto getProducto() { return producto; }
    public void setProducto(Producto producto) { this.producto = producto; }

    public String getDescripcionDiseno() { return descripcionDiseno; }
    public void setDescripcionDiseno(String descripcionDiseno) { this.descripcionDiseno = descripcionDiseno; }

    public String getCaracteristicas() { return caracteristicas; }
    public void setCaracteristicas(String caracteristicas) { this.caracteristicas = caracteristicas; }

    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }

    public BigDecimal getPrecio() { return precio; }
    public void setPrecio(BigDecimal precio) { this.precio = precio; }
    
}
