package com.stylemanagement.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.stylemanagement.entity.Cliente;
import com.stylemanagement.entity.DetallePedido;
import com.stylemanagement.entity.EstadoPedido;
import com.stylemanagement.entity.PedidoPersonalizado;
import com.stylemanagement.entity.Producto;
import com.stylemanagement.exception.ConflictoException;
import com.stylemanagement.exception.RecursoNoEncontradoException;
import com.stylemanagement.repository.PedidoPersonalizadoRepository;
import com.stylemanagement.repository.ProductoRepository;
import com.stylemanagement.repository.ClienteRepository;

@Service
@Transactional(readOnly = true)
public class PedidoPersonalizadoService {
    private final PedidoPersonalizadoRepository pedidoPersonalizadoRepository;
    private final ProductoRepository productoRepository;
    private final ClienteRepository clienteRepository;
    
    public PedidoPersonalizadoService(PedidoPersonalizadoRepository pedidoPersonalizadoRepository, 
                                        ProductoRepository productoRepository, 
                                        ClienteRepository clienteRepository) {
        this.pedidoPersonalizadoRepository = pedidoPersonalizadoRepository;
        this.productoRepository = productoRepository;
        this.clienteRepository = clienteRepository;
    }

    //incluye el pedido personalizado, con cliente y detalles, calcula el precio total del pedido y lo guarda en la base de datos
    @Transactional
    public PedidoPersonalizado guardarPedido(Long idCliente, LocalDate fechaEntrega, String observaciones, List<DetallePedido> detalles) {
        
        Cliente cliente = clienteRepository.findById(idCliente)
                .orElseThrow(() -> new RecursoNoEncontradoException("Cliente con id " + idCliente + " no existe."));
        
        PedidoPersonalizado pedido = new PedidoPersonalizado(cliente, fechaEntrega, observaciones);
        
        BigDecimal total = BigDecimal.ZERO;

        for(DetallePedido d : detalles){
            //se valida que el producto del detalle no sea nulo y que tenga un id valido, si es asi se busca el producto en la base de datos y se asigna al detalle, si no se asigna null
            if (d.getProducto() != null && d.getProducto().getIdProducto() != null) {
                Producto producto = productoRepository.findById(d.getProducto().getIdProducto())
                        .orElseThrow(() -> new RecursoNoEncontradoException(
                                "Producto no encontrado con ID: " + d.getProducto().getIdProducto()));
                
                if (producto.getStock() < d.getCantidad()) {
                    throw new ConflictoException(
                        "Stock insuficiente para '" + producto.getNombre()
                        + "'. Disponible: " + producto.getStock()
                        + ", solicitado: " + d.getCantidad()
                    );
                }
                producto.setStock(producto.getStock() - d.getCantidad());
                d.setProducto(producto);
            } else {
                d.setProducto(null);
            }

            //multiplca la cantidad de productos por su precio unitario y lo suma al total del pedido
            BigDecimal subtotal = d.getPrecio().multiply(BigDecimal.valueOf(d.getCantidad()));
            total = total.add(subtotal);
            pedido.agregarDetalle(d);
        }

        pedido.setPrecioTotal(total);//precio total del pedido con todos los detalles

        return pedidoPersonalizadoRepository.save(pedido);
    }
    
    //paginación, filtros dinámicos combinables y sin N+1
    public Page<PedidoPersonalizado> buscarConFiltros(EstadoPedido estado, Long idCliente, LocalDate fechaEntrega, Pageable pageable) {
        Specification<PedidoPersonalizado> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (estado != null) {
                predicates.add(cb.equal(root.get("estado"), estado));
            }
            if (idCliente != null) {
                predicates.add(cb.equal(root.get("cliente").get("idCliente"), idCliente));
            }
            if (fechaEntrega != null) {
                predicates.add(cb.equal(root.get("fechaEntrega"), fechaEntrega));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return pedidoPersonalizadoRepository.findAll(spec, pageable);
    }

    //trae el pedido, con su cliente, detalles y productos en 1 sola consulta SQL
    public PedidoPersonalizado buscarPorId(Long id) {
        return pedidoPersonalizadoRepository.findByIdConDetalles(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Pedido con id " + id + " no existe."));
    }

    @Transactional
    public PedidoPersonalizado actualizarPedido(Long idPedido, Long nuevaVersion, LocalDate fechaEntrega, String observaciones, EstadoPedido nuevoEstado, List<DetallePedido> nuevosDetalles) {
        PedidoPersonalizado existentePedido = buscarPorId(idPedido);
        
        if(nuevaVersion != null && !existentePedido.getVersion().equals(nuevaVersion)) {
            throw new ConflictoException("La versión del pedido no coincide. Versión actual: " + existentePedido.getVersion() + ", versión proporcionada: " + nuevaVersion);
        }

        existentePedido.setFechaEntrega(fechaEntrega);
        existentePedido.setObservaciones(observaciones);
        if(nuevoEstado != null) {
            existentePedido.setEstado(nuevoEstado);
        }
        
        if(nuevosDetalles != null && !nuevosDetalles.isEmpty()){
            //regresar el stock de los detalles anteriores antes de limpiarlos
            //es como un stock temporal
            for (DetallePedido detalleAnterior : existentePedido.getDetalles()) {
                if (detalleAnterior.getProducto() != null) {
                    Producto prodAnterior = detalleAnterior.getProducto();
                    prodAnterior.setStock(prodAnterior.getStock() + detalleAnterior.getCantidad());
                }
            }

            existentePedido.limpiarDetalles();
            BigDecimal total = BigDecimal.ZERO;

            for(DetallePedido d : nuevosDetalles){
                //se valida que el producto del detalle no sea nulo y que tenga un id valido, si es asi se busca el producto en la base de datos y se asigna al detalle, si no se asigna null
                if (d.getProducto() != null && d.getProducto().getIdProducto() != null) {
                    Producto producto = productoRepository.findById(d.getProducto().getIdProducto())
                            .orElseThrow(() -> new RecursoNoEncontradoException(
                                    "Producto no encontrado con ID: " + d.getProducto().getIdProducto()));
                    
                    if (producto.getStock() < d.getCantidad()) {
                        throw new ConflictoException(
                            "Stock insuficiente para '" + producto.getNombre()
                            + "'. Disponible: " + producto.getStock()
                            + ", solicitado: " + d.getCantidad()
                        );
                    }
                    producto.setStock(producto.getStock() - d.getCantidad());
                    d.setProducto(producto);
                } else {
                    d.setProducto(null);
                }

                //multiplca la cantidad de productos por su precio unitario y lo suma al total del pedido a modificar
                BigDecimal subtotal = d.getPrecio().multiply(BigDecimal.valueOf(d.getCantidad()));
                total = total.add(subtotal);
                existentePedido.agregarDetalle(d);
            }
            existentePedido.setPrecioTotal(total);//precio total del pedido con todos los detalles a modificar
        }
        
        return pedidoPersonalizadoRepository.saveAndFlush(existentePedido);
    }   

    //es un borrado logico, cambiando el estado del pedido a Cancelado, no se elimina en la BD
    @Transactional
    public void cancelarPedido(Long idPedido, Long version) {

        PedidoPersonalizado existentePedido = buscarPorId(idPedido);
        
        if(version != null && !existentePedido.getVersion().equals(version)) {
            throw new ConflictoException("La versión del pedido no coincide. Versión actual: " + existentePedido.getVersion() + ", versión proporcionada: " + version);
        }
        
        existentePedido.setEstado(EstadoPedido.CANCELADO);
        pedidoPersonalizadoRepository.saveAndFlush(existentePedido);

    }

}
