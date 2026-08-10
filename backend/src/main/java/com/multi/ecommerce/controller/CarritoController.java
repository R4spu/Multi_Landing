package com.multi.ecommerce.controller;

import com.multi.ecommerce.dto.CarritoItemRequest;
import com.multi.ecommerce.dto.CarritoResponse;
import com.multi.ecommerce.security.UsuarioPrincipal;
import com.multi.ecommerce.service.CarritoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

/** Gestiona el carrito del cliente autenticado; un administrador no tiene carrito propio. */
@RestController
@RequestMapping("/api/carrito")
public class CarritoController {

    private final CarritoService carritoService;

    public CarritoController(CarritoService carritoService) {
        this.carritoService = carritoService;
    }

    @GetMapping
    public CarritoResponse obtener(@AuthenticationPrincipal UsuarioPrincipal principal) {
        return carritoService.obtenerCarrito(requireClienteId(principal));
    }

    @PostMapping("/items")
    public CarritoResponse agregar(@AuthenticationPrincipal UsuarioPrincipal principal,
                                   @Valid @RequestBody CarritoItemRequest req) {
        return carritoService.agregarItem(requireClienteId(principal), req);
    }

    @PutMapping("/items/{idItem}")
    public CarritoResponse actualizar(@AuthenticationPrincipal UsuarioPrincipal principal,
                                        @PathVariable Integer idItem,
                                        @RequestParam int cantidad) {
        return carritoService.actualizarCantidad(requireClienteId(principal), idItem, cantidad);
    }

    @DeleteMapping("/items/{idItem}")
    public CarritoResponse eliminar(@AuthenticationPrincipal UsuarioPrincipal principal,
                                    @PathVariable Integer idItem) {
        return carritoService.eliminarItem(requireClienteId(principal), idItem);
    }

    private Integer requireClienteId(UsuarioPrincipal principal) {
        // El id se obtiene del contexto autenticado, nunca de parámetros controlados por el cliente.
        if (principal == null || principal.getUsuario().getCliente() == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solo clientes pueden usar el carrito");
        }
        return principal.getUsuario().getCliente().getIdCliente();
    }
}
