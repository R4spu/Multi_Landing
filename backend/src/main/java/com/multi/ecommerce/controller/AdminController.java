package com.multi.ecommerce.controller;

import com.multi.ecommerce.dto.DashboardResponse;
import com.multi.ecommerce.dto.PedidoResponse;
import com.multi.ecommerce.entity.Cliente;
import com.multi.ecommerce.service.AdminService;
import com.multi.ecommerce.service.ClienteService;
import com.multi.ecommerce.service.PedidoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/** Punto de entrada de las operaciones reservadas al panel administrativo. */
@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private static final Logger log = LoggerFactory.getLogger(AdminController.class);

    private final AdminService adminService;
    private final ClienteService clienteService;
    private final PedidoService pedidoService;

    public AdminController(AdminService adminService, ClienteService clienteService, PedidoService pedidoService) {
        this.adminService = adminService;
        this.clienteService = clienteService;
        this.pedidoService = pedidoService;
    }

    @GetMapping("/dashboard")
    public DashboardResponse dashboard() {
        log.info("Consulta de metricas administrativas");
        return adminService.obtenerMetricas();
    }

    @GetMapping("/clientes")
    public List<Cliente> clientes() {
        return clienteService.listarClientes();
    }

    @GetMapping("/pedidos")
    public List<PedidoResponse> pedidos() {
        return pedidoService.obtenerTodosPedidos();
    }

    @PatchMapping("/pedidos/{id}/estado")
    public PedidoResponse actualizarEstado(@PathVariable Integer id, @RequestBody Map<String, String> body) {
        String estado = body.get("estado");
        log.info("Admin actualiza pedido {} a {}", id, estado);
        return pedidoService.actualizarEstado(id, estado);
    }
}
