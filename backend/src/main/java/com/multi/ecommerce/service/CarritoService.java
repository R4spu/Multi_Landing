package com.multi.ecommerce.service;

import com.multi.ecommerce.dto.CarritoItemRequest;
import com.multi.ecommerce.dto.CarritoResponse;
import com.multi.ecommerce.entity.*;
import com.multi.ecommerce.exception.BusinessException;
import com.multi.ecommerce.exception.ResourceNotFoundException;
import com.multi.ecommerce.mapper.EntityMapper;
import com.multi.ecommerce.repository.CarritoCompraRepository;
import com.multi.ecommerce.repository.CarritoItemRepository;
import com.multi.ecommerce.repository.ClienteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Mantiene el carrito persistido y valida existencias antes de modificar sus cantidades. */
@Service
public class CarritoService {

    private final CarritoCompraRepository carritoRepository;
    private final CarritoItemRepository itemRepository;
    private final ClienteRepository clienteRepository;
    private final ProductoService productoService;
    private final EntityMapper mapper;

    public CarritoService(CarritoCompraRepository carritoRepository, CarritoItemRepository itemRepository,
                          ClienteRepository clienteRepository, ProductoService productoService, EntityMapper mapper) {
        this.carritoRepository = carritoRepository;
        this.itemRepository = itemRepository;
        this.clienteRepository = clienteRepository;
        this.productoService = productoService;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public CarritoResponse obtenerCarrito(Integer idCliente) {
        return mapper.toCarritoResponse(obtenerOCrearCarrito(idCliente));
    }

    @Transactional
    public CarritoResponse agregarItem(Integer idCliente, CarritoItemRequest req) {
        CarritoCompra carrito = obtenerOCrearCarrito(idCliente);
        Producto producto = productoService.buscar(req.getIdProducto());
        validarStock(producto, req.getCantidad());

        CarritoItem existente = carrito.getItems().stream()
                .filter(i -> i.getProducto().getIdProducto().equals(producto.getIdProducto()))
                .findFirst().orElse(null);

        if (existente != null) {
            int nuevaCantidad = existente.getCantidad() + req.getCantidad();
            validarStock(producto, nuevaCantidad);
            existente.setCantidad(nuevaCantidad);
        } else {
            CarritoItem item = new CarritoItem();
            item.setCarrito(carrito);
            item.setProducto(producto);
            item.setCantidad(req.getCantidad());
            carrito.getItems().add(item);
        }
        return mapper.toCarritoResponse(carritoRepository.save(carrito));
    }

    @Transactional
    public CarritoResponse actualizarCantidad(Integer idCliente, Integer idItem, int cantidad) {
        CarritoCompra carrito = obtenerOCrearCarrito(idCliente);
        CarritoItem item = carrito.getItems().stream()
                .filter(i -> i.getIdItem().equals(idItem))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Item no encontrado en el carrito"));
        if (cantidad <= 0) {
            // Una cantidad nula o negativa equivale a retirar el ítem del carrito.
            carrito.getItems().remove(item);
            itemRepository.delete(item);
        } else {
            validarStock(item.getProducto(), cantidad);
            item.setCantidad(cantidad);
        }
        return mapper.toCarritoResponse(carritoRepository.save(carrito));
    }

    @Transactional
    public CarritoResponse eliminarItem(Integer idCliente, Integer idItem) {
        return actualizarCantidad(idCliente, idItem, 0);
    }

    @Transactional
    public void vaciarCarrito(CarritoCompra carrito) {
        carrito.getItems().clear();
        carritoRepository.save(carrito);
    }

    private CarritoCompra obtenerOCrearCarrito(Integer idCliente) {
        // También tolera cuentas antiguas que pudieran no tener carrito inicializado.
        return carritoRepository.findByClienteIdWithItems(idCliente).orElseGet(() -> {
            Cliente cliente = clienteRepository.findById(idCliente)
                    .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado"));
            CarritoCompra c = new CarritoCompra();
            c.setCliente(cliente);
            return carritoRepository.save(c);
        });
    }

    private void validarStock(Producto producto, int cantidad) {
        if (producto.getStock() < cantidad) {
            throw new BusinessException("Stock insuficiente para " + producto.getNombre());
        }
    }
}
