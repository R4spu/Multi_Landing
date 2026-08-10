package com.multi.ecommerce.controller;

import com.multi.ecommerce.dto.ClienteUpdateRequest;
import com.multi.ecommerce.entity.Cliente;
import com.multi.ecommerce.security.UsuarioPrincipal;
import com.multi.ecommerce.service.ClienteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

/** Permite consultar y actualizar exclusivamente el perfil asociado al JWT actual. */
@RestController
@RequestMapping("/api/clientes")
public class ClienteController {

    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @GetMapping("/perfil")
    public Cliente perfil(@AuthenticationPrincipal UsuarioPrincipal principal) {
        return clienteService.obtenerPerfil(requireClienteId(principal));
    }

    @PutMapping("/perfil")
    public Cliente actualizar(@AuthenticationPrincipal UsuarioPrincipal principal,
                              @Valid @RequestBody ClienteUpdateRequest req) {
        return clienteService.actualizarPerfil(requireClienteId(principal), req);
    }

    private Integer requireClienteId(UsuarioPrincipal principal) {
        // Impide acceder a perfiles ajenos aunque se intente manipular la solicitud.
        if (principal == null || principal.getUsuario().getCliente() == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acceso solo para clientes");
        }
        return principal.getUsuario().getCliente().getIdCliente();
    }
}
