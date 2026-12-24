package com.stylemanagement.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.stylemanagement.dto.ProductoDTO;
import com.stylemanagement.entity.Producto;
import com.stylemanagement.service.ProductoService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;


@RestController
@RequestMapping("/api/productos")
//@CrossOrigin(origins = "http://localhost:4200")
public class ProductoController {
    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @GetMapping
    public List<ProductoDTO> listar() {
        return productoService.listarTodos().stream().map(this::toDTO).toList();
    }

    @GetMapping("/{id}")
    public ProductoDTO obtener(@PathVariable Long id) {
        return toDTO(productoService.buscarProductoPorId(id));
    }

    @GetMapping("/categoria/{categoria}")
    public List<ProductoDTO> obtenerPorCategoria(@PathVariable String categoria) {
        return productoService.buscarPorCategoria(categoria).stream().map(this::toDTO).toList();
    }

    @GetMapping("/nombre/{nombre}")
    public List<ProductoDTO> obtenerPorNombre(@PathVariable String nombre) {
        return productoService.buscarPorNombre(nombre).stream().map(this::toDTO).toList();
    }


    @PostMapping
    public ResponseEntity<ProductoDTO> crear(@Valid @RequestBody ProductoDTO dto) {
        Producto guardado = productoService.registrarProducto(toEntity(dto));
        return ResponseEntity.status(HttpStatus.CREATED).body(toDTO(guardado)); //HTTP 201 guardado
    }

    @PutMapping("/{id}")
    public ProductoDTO actualizar(@PathVariable Long id, @Valid @RequestBody ProductoDTO dto) {
        return toDTO(productoService.actualizarProducto(id, toEntity(dto)));
    }

    // Requisito Solo ADMIN elimina productos (EMPLEADO debe recibe HTTP 403) Spring Security
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        productoService.eliminarProducto(id);
        return ResponseEntity.noContent().build(); //HTTP 204 No Content
    }
    
    // Métodos auxiliares para convertir entre Producto y ProductoDTO
    private ProductoDTO toDTO(Producto p) {
        return new ProductoDTO(p.getIdProducto(), p.getNombre(), p.getCategoria(),
                                p.getCaracteristicas(), p.getObservaciones(), p.getPrecio(), p.getStock());
    }

    // Método auxiliar para convertir de ProductoDTO a Producto
    private Producto toEntity(ProductoDTO dto) {
        Producto p = new Producto();
        p.setNombre(dto.getNombre());
        p.setCategoria(dto.getCategoria());
        p.setCaracteristicas(dto.getCaracteristicas());
        p.setObservaciones(dto.getObservaciones());
        p.setPrecio(dto.getPrecio());
        p.setStock(dto.getStock());
        return p;
    }
}
