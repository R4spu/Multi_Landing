package com.multi.ecommerce.service;

import com.multi.ecommerce.dto.ProductoRequest;
import com.multi.ecommerce.dto.ProductoResponse;
import com.multi.ecommerce.entity.Producto;
import com.multi.ecommerce.exception.ResourceNotFoundException;
import com.multi.ecommerce.mapper.EntityMapper;
import com.multi.ecommerce.repository.ProductoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias del servicio de productos (con mocks, sin base de datos).
 */
@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

    @Mock
    private ProductoRepository productoRepository;

    @Mock
    private EntityMapper mapper;

    @InjectMocks
    private ProductoService productoService;

    private Producto producto;
    private ProductoResponse response;

    @BeforeEach
    void setUp() {
        producto = new Producto();
        producto.setIdProducto(1);
        producto.setNombre("Camiseta Naruto");
        producto.setTalla("M");
        producto.setColor("Negro");
        producto.setPrecio(new BigDecimal("45000"));
        producto.setStock(10);

        response = new ProductoResponse();
        response.setIdProducto(1);
        response.setNombre("Camiseta Naruto");
        response.setPrecio(new BigDecimal("45000"));
    }

    @Test
    @DisplayName("Lista productos mapeados desde el repositorio")
    void obtenerProductosDevuelveLista() {
        when(productoRepository.findAll()).thenReturn(List.of(producto));
        when(mapper.toProductoResponse(producto)).thenReturn(response);

        List<ProductoResponse> result = productoService.obtenerProductos();

        assertEquals(1, result.size());
        assertEquals("Camiseta Naruto", result.get(0).getNombre());
        verify(productoRepository).findAll();
    }

    @Test
    @DisplayName("Buscar producto inexistente lanza ResourceNotFoundException")
    void obtenerProductoInexistenteLanzaExcepcion() {
        when(productoRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> productoService.obtenerProducto(99));
    }

    @Test
    @DisplayName("Crear producto persiste y retorna el DTO")
    void crearProductoGuardaEntidad() {
        ProductoRequest req = new ProductoRequest();
        req.setNombre("Camiseta Goku");
        req.setTalla("L");
        req.setColor("Azul");
        req.setPrecio(new BigDecimal("48000"));
        req.setStock(5);

        when(mapper.toProducto(req)).thenReturn(producto);
        when(productoRepository.save(producto)).thenReturn(producto);
        when(mapper.toProductoResponse(producto)).thenReturn(response);

        ProductoResponse created = productoService.crearProducto(req);

        assertNotNull(created);
        assertEquals(1, created.getIdProducto());
        verify(productoRepository).save(producto);
    }

    @Test
    @DisplayName("Eliminar producto inexistente lanza ResourceNotFoundException")
    void eliminarProductoInexistenteLanzaExcepcion() {
        when(productoRepository.existsById(50)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> productoService.eliminarProducto(50));
        verify(productoRepository, never()).deleteById(any());
    }
}
