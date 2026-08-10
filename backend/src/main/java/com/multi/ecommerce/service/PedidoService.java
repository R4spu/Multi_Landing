package com.multi.ecommerce.service;

import com.multi.ecommerce.dto.CheckoutRequest;
import com.multi.ecommerce.dto.PedidoResponse;
import com.multi.ecommerce.entity.*;
import com.multi.ecommerce.exception.BusinessException;
import com.multi.ecommerce.exception.ResourceNotFoundException;
import com.multi.ecommerce.mapper.EntityMapper;
import com.multi.ecommerce.repository.CarritoCompraRepository;
import com.multi.ecommerce.repository.ClienteRepository;
import com.multi.ecommerce.repository.PedidoRepository;
import com.multi.ecommerce.repository.ProductoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/** Convierte un carrito en pedido de forma transaccional y descuenta el inventario. */
@Service
public class PedidoService {

    private static final Logger log = LoggerFactory.getLogger(PedidoService.class);

    private final PedidoRepository pedidoRepository;
    private final ClienteRepository clienteRepository;
    private final ProductoRepository productoRepository;
    private final CarritoCompraRepository carritoRepository;
    private final CarritoService carritoService;
    private final EntityMapper mapper;

    public PedidoService(PedidoRepository pedidoRepository, ClienteRepository clienteRepository,
                         ProductoRepository productoRepository, CarritoCompraRepository carritoRepository,
                         CarritoService carritoService, EntityMapper mapper) {
        this.pedidoRepository = pedidoRepository;
        this.clienteRepository = clienteRepository;
        this.productoRepository = productoRepository;
        this.carritoRepository = carritoRepository;
        this.carritoService = carritoService;
        this.mapper = mapper;
    }

    @Transactional
    public PedidoResponse crearPedido(Integer idCliente, CheckoutRequest req) {
        Cliente cliente = clienteRepository.findById(idCliente)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado"));

        CarritoCompra carrito = carritoRepository.findByClienteIdWithItems(idCliente)
                .orElseThrow(() -> new BusinessException("El carrito esta vacio"));
        if (carrito.getItems().isEmpty()) {
            throw new BusinessException("El carrito esta vacio");
        }

        Pedido pedido = new Pedido();
        pedido.setCliente(cliente);
        pedido.setMetodoPago(req.getMetodoPago());
        pedido.setDireccionEntrega(req.getDireccionEntrega());
        pedido.setIndicacionesEnvio(req.getIndicacionesEnvio());
        pedido.setEstadoPedido(EstadoPedido.Pendiente);

        BigDecimal total = BigDecimal.ZERO;
        // Se consulta cada producto nuevamente para validar el stock vigente al confirmar la compra.
        for (CarritoItem item : carrito.getItems()) {
            Producto producto = productoRepository.findById(item.getProducto().getIdProducto())
                    .orElseThrow(() -> new BusinessException("Producto no disponible"));
            if (producto.getStock() < item.getCantidad()) {
                throw new BusinessException("Stock insuficiente: " + producto.getNombre());
            }
            producto.setStock(producto.getStock() - item.getCantidad());
            productoRepository.save(producto);

            PedidoDetalle detalle = new PedidoDetalle();
            detalle.setPedido(pedido);
            detalle.setProducto(producto);
            detalle.setCantidad(item.getCantidad());
            detalle.setPrecioUnitario(producto.getPrecio());
            pedido.getDetalles().add(detalle);
            total = total.add(producto.getPrecio().multiply(BigDecimal.valueOf(item.getCantidad())));
        }
        pedido.setTotal(total);
        Pedido guardado = pedidoRepository.save(pedido);
        // El carrito solo se limpia después de persistir correctamente el pedido.
        carritoService.vaciarCarrito(carrito);
        log.info("Pedido creado #{} para cliente {}", guardado.getIdPedido(), idCliente);
        return mapper.toPedidoResponse(guardado);
    }

    public List<PedidoResponse> obtenerMisPedidos(Integer idCliente) {
        return pedidoRepository.findByClienteIdWithDetalles(idCliente).stream()
                .map(mapper::toPedidoResponse).toList();
    }

    public List<PedidoResponse> obtenerTodosPedidos() {
        return pedidoRepository.findAllByOrderByFechaPedidoDesc().stream()
                .map(mapper::toPedidoResponse).toList();
    }

    @Transactional
    public PedidoResponse actualizarEstado(Integer idPedido, String estado) {
        Pedido pedido = pedidoRepository.findById(idPedido)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido no encontrado"));
        try {
            pedido.setEstadoPedido(EstadoPedido.valueOf(estado));
        } catch (IllegalArgumentException ex) {
            throw new BusinessException("Estado de pedido invalido");
        }
        log.info("Pedido #{} actualizado a {}", idPedido, estado);
        return mapper.toPedidoResponse(pedidoRepository.save(pedido));
    }
}
