package com.multi.ecommerce.service;

import com.multi.ecommerce.dto.ClienteUpdateRequest;
import com.multi.ecommerce.entity.Cliente;
import com.multi.ecommerce.exception.ResourceNotFoundException;
import com.multi.ecommerce.repository.ClienteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Centraliza la consulta y edición de los datos de contacto y entrega del cliente. */
@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;

    public ClienteService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    public Cliente obtenerPerfil(Integer idCliente) {
        return clienteRepository.findById(idCliente)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado"));
    }

    @Transactional
    public Cliente actualizarPerfil(Integer idCliente, ClienteUpdateRequest req) {
        Cliente c = obtenerPerfil(idCliente);
        c.setNombre(req.getNombre());
        c.setApellido(req.getApellido());
        c.setTelefono(req.getTelefono());
        c.setDireccion(req.getDireccion());
        c.setBarrio(req.getBarrio());
        if (req.getCiudad() != null && !req.getCiudad().isBlank()) {
            c.setCiudad(req.getCiudad());
        }
        return clienteRepository.save(c);
    }

    public List<Cliente> listarClientes() {
        return clienteRepository.findAll();
    }
}
