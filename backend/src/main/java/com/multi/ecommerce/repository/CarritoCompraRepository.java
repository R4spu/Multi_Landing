package com.multi.ecommerce.repository;

import com.multi.ecommerce.entity.CarritoCompra;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.Optional;

public interface CarritoCompraRepository extends JpaRepository<CarritoCompra, Integer> {

    @Query("SELECT c FROM CarritoCompra c LEFT JOIN FETCH c.items i LEFT JOIN FETCH i.producto WHERE c.cliente.idCliente = :idCliente")
    Optional<CarritoCompra> findByClienteIdWithItems(Integer idCliente);
}
