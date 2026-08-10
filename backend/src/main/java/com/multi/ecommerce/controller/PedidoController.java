package com.multi.ecommerce.controller;

import com.multi.ecommerce.dto.CheckoutRequest;
import com.multi.ecommerce.dto.PedidoResponse;
import com.multi.ecommerce.security.UsuarioPrincipal;
import com.multi.ecommerce.service.PedidoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/** Coordina el checkout y la consulta de pedidos del cliente autenticado. */
@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @PostMapping("/checkout")
    public PedidoResponse checkout(@AuthenticationPrincipal UsuarioPrincipal principal,
                                   @Valid @RequestBody CheckoutRequest req) {
        return pedidoService.crearPedido(requireClienteId(principal), req);
    }

    @GetMapping("/mis-pedidos")
    public List<PedidoResponse> misPedidos(@AuthenticationPrincipal UsuarioPrincipal principal) {
        return pedidoService.obtenerMisPedidos(requireClienteId(principal));
    }

    private Integer requireClienteId(UsuarioPrincipal principal) {
        // El pedido siempre se asigna al cliente contenido en el JWT.
        if (principal == null || principal.getUsuario().getCliente() == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acceso solo para clientes");
        }
        return principal.getUsuario().getCliente().getIdCliente();
    }
}
