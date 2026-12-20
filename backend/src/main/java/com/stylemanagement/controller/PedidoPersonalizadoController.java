package com.stylemanagement.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.stylemanagement.dto.ClienteDTO;
import com.stylemanagement.dto.DetallePedidoDTO;
import com.stylemanagement.dto.PedidoDTO;
import com.stylemanagement.dto.PedidoResponse;
import com.stylemanagement.entity.DetallePedido;
import com.stylemanagement.entity.EstadoPedido;
import com.stylemanagement.entity.PedidoPersonalizado;
import com.stylemanagement.entity.Producto;
import com.stylemanagement.service.PedidoPersonalizadoService;

import jakarta.validation.Valid;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;


@RestController
@RequestMapping("/api/pedidos")
public class PedidoPersonalizadoController {
    private final PedidoPersonalizadoService pedidoService;

    public PedidoPersonalizadoController(PedidoPersonalizadoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    // Listado paginado con filtros y ordenamiento desde el servidor
    @GetMapping
    public Page<PedidoResponse> listar(
            @RequestParam(required = false) EstadoPedido estado,
            @RequestParam(required = false) Long idCliente,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaEntrega,
            @PageableDefault(size = 10, sort = "fechaEntrega") Pageable pageable) {
        return pedidoService.buscarConFiltros(estado, idCliente, fechaEntrega, pageable)
                .map(p -> toResponse(p, false));
    }

    @GetMapping("/{id}")
    public PedidoResponse obtener(@PathVariable Long id) {
        return toResponse(pedidoService.buscarPorId(id), true);
    }

    @PostMapping
    public ResponseEntity<PedidoResponse> crear(@Valid @RequestBody PedidoDTO pedidoDTO) {
        PedidoPersonalizado pedidoCreado = pedidoService.guardarPedido(
                pedidoDTO.getIdCliente(),
                pedidoDTO.getFechaEntrega(),
                pedidoDTO.getObservaciones(),
                toDetallesEntity(pedidoDTO.getDetalles())
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(pedidoCreado, true)); //201 Created
    }

    @PutMapping("/{id}")
    public PedidoResponse modificar(@PathVariable Long id, @Valid @RequestBody PedidoDTO pedidoDTO) {
        PedidoPersonalizado pedidoActualizado = pedidoService.actualizarPedido(
                id,
                pedidoDTO.getVersion(),
                pedidoDTO.getFechaEntrega(),
                pedidoDTO.getObservaciones(),
                pedidoDTO.getEstado(),
                toDetallesEntity(pedidoDTO.getDetalles())
        );
        return toResponse(pedidoActualizado, true);
    }

    @PatchMapping("/{id}/cancelar")
    public PedidoResponse cancelar(@PathVariable Long id, @RequestParam Long version) {
        pedidoService.cancelarPedido(id, version);
        return toResponse(pedidoService.buscarPorId(id), true);
    }

    

    // Metodo privado para convertir PedidoPersonalizado a PedidoResponse
    private PedidoResponse toResponse(PedidoPersonalizado pedido, boolean incluirDetalles){
        List<PedidoResponse.DetalleResponse> detallesResp = incluirDetalles
                ? pedido.getDetalles().stream().map(d -> new PedidoResponse.DetalleResponse(
                        d.getIdDetalle(),
                        d.getProducto() != null ? d.getProducto().getIdProducto() : null,
                        d.getProducto() != null ? d.getProducto().getNombre() : null,
                        d.getDescripcionDiseno(),
                        d.getCaracteristicas(),
                        d.getCantidad(),
                        d.getPrecio()
                )).toList()
                : List.of();

        return new PedidoResponse(
                pedido.getIdPedido(),
                pedido.getCliente().getIdCliente(),
                pedido.getCliente().getNombre(),
                pedido.getFechaCreacion(),
                pedido.getFechaEntrega(),
                pedido.getEstado(),
                pedido.getObservaciones(),
                pedido.getPrecioTotal(),
                pedido.getVersion(),
                detallesResp
        );
    }

    // Metodo privado para convertir una lista de DetallePedidoDTO a DetallePedido
    private List<DetallePedido> toDetallesEntity(List<DetallePedidoDTO> dto) {
        return dto.stream().map(r -> {
            DetallePedido d = new DetallePedido();
            if (r.getIdProducto() != null) {
                Producto p = new Producto();
                p.setIdProducto(r.getIdProducto());
                d.setProducto(p);
            }
            d.setDescripcionDiseno(r.getDescripcionDiseno());
            d.setCaracteristicas(r.getCaracteristicas());
            d.setCantidad(r.getCantidad());
            d.setPrecio(r.getPrecio());
            return d;
        }).toList();
    }
}
