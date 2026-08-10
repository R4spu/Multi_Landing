package com.multi.ecommerce.service;

import com.multi.ecommerce.dto.ProductoRequest;
import com.multi.ecommerce.dto.ProductoResponse;
import com.multi.ecommerce.entity.Producto;
import com.multi.ecommerce.exception.ResourceNotFoundException;
import com.multi.ecommerce.mapper.EntityMapper;
import com.multi.ecommerce.repository.ProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** CRUD de productos del catálogo (API pública de lectura, escritura solo admin). */
@Service
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final EntityMapper mapper;

    public ProductoService(ProductoRepository productoRepository, EntityMapper mapper) {
        this.productoRepository = productoRepository;
        this.mapper = mapper;
    }

    /** Lista todos los productos para el front-end (/api/productos). */
    public List<ProductoResponse> obtenerProductos() {
        return productoRepository.findAll().stream().map(mapper::toProductoResponse).toList();
    }

    public ProductoResponse obtenerProducto(Integer id) {
        return mapper.toProductoResponse(buscar(id));
    }

    @Transactional
    public ProductoResponse crearProducto(ProductoRequest req) {
        Producto p = mapper.toProducto(req);
        return mapper.toProductoResponse(productoRepository.save(p));
    }

    @Transactional
    public ProductoResponse actualizarProducto(Integer id, ProductoRequest req) {
        Producto p = buscar(id);
        mapper.updateProducto(p, req);
        return mapper.toProductoResponse(productoRepository.save(p));
    }

    @Transactional
    public void eliminarProducto(Integer id) {
        if (!productoRepository.existsById(id)) {
            throw new ResourceNotFoundException("Producto no encontrado");
        }
        productoRepository.deleteById(id);
    }

    /** Busca por id o lanza 404 de negocio. */
    public Producto buscar(Integer id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado"));
    }
}
