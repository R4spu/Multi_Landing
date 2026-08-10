package com.multi.ecommerce.service;

import com.multi.ecommerce.dto.DashboardResponse;
import com.multi.ecommerce.entity.EstadoPedido;
import com.multi.ecommerce.entity.Pedido;
import com.multi.ecommerce.repository.ClienteRepository;
import com.multi.ecommerce.repository.PedidoRepository;
import com.multi.ecommerce.repository.ProductoRepository;
import com.multi.ecommerce.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/** Reúne las métricas de lectura que alimentan el dashboard administrativo. */
@Service
public class AdminService {

    private final ProductoRepository productoRepository;
    private final ClienteRepository clienteRepository;
    private final PedidoRepository pedidoRepository;
    private final UsuarioRepository usuarioRepository;

    public AdminService(ProductoRepository productoRepository, ClienteRepository clienteRepository,
                        PedidoRepository pedidoRepository, UsuarioRepository usuarioRepository) {
        this.productoRepository = productoRepository;
        this.clienteRepository = clienteRepository;
        this.pedidoRepository = pedidoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public DashboardResponse obtenerMetricas() {
        // Los ingresos reflejan pedidos registrados, independientemente de su estado actual.
        DashboardResponse d = new DashboardResponse();
        d.setTotalProductos(productoRepository.count());
        d.setTotalClientes(clienteRepository.count());
        d.setTotalPedidos(pedidoRepository.count());
        d.setPedidosPendientes(pedidoRepository.findAll().stream()
                .filter(p -> p.getEstadoPedido() == EstadoPedido.Pendiente).count());
        BigDecimal ingresos = pedidoRepository.findAll().stream()
                .map(Pedido::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        d.setIngresosTotales(ingresos);
        return d;
    }

    public long contarUsuarios() {
        return usuarioRepository.count();
    }
}
