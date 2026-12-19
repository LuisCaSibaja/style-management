package com.stylemanagement.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.stylemanagement.entity.Producto;
import com.stylemanagement.exception.RecursoNoEncontradoException;
import com.stylemanagement.repository.ProductoRepository;

@Service
@Transactional(readOnly = true)
public class ProductoService {
    private final ProductoRepository productoRepository;

    public ProductoService(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    @Transactional
    public Producto registrarProducto(Producto producto) {
        producto.setIdProducto(null);
        return productoRepository.save(producto);
    }

    public Producto buscarProductoPorId(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto con id " + id + " no existe."));
    }
        
    public List<Producto> buscarPorCategoria(String categoria) {
        return productoRepository.findByCategoriaIgnoreCase(categoria);
    }

    public List<Producto> buscarPorNombre(String nombre) {
        return productoRepository.findByNombreContainingIgnoreCase(nombre);
    }

    public List<Producto> listarTodos() {
        return productoRepository.findAll();
    }

    @Transactional
    public Producto actualizarProducto(Long id, Producto producto) {
        Producto existente = buscarProductoPorId(id);
        if (existente == null) {
            throw new RecursoNoEncontradoException("Producto con id " + id + " no existe.");
        }

        existente.setNombre(producto.getNombre());
        existente.setCategoria(producto.getCategoria());
        existente.setCaracteristicas(producto.getCaracteristicas());
        existente.setObservaciones(producto.getObservaciones());
        existente.setPrecio(producto.getPrecio());
        existente.setStock(producto.getStock());
        return productoRepository.save(existente);

    }

    @Transactional
    public void eliminarProducto(Long id) {
        Producto existente = buscarProductoPorId(id);
        if (existente == null) {
            throw new RecursoNoEncontradoException("Producto con id " + id + " no existe.");
        }
        productoRepository.delete(existente);
    } 

}
