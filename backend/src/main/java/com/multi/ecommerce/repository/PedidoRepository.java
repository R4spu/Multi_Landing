package com.multi.ecommerce.repository;

import com.multi.ecommerce.entity.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface PedidoRepository extends JpaRepository<Pedido, Integer> {

    @Query("SELECT p FROM Pedido p LEFT JOIN FETCH p.detalles d LEFT JOIN FETCH d.producto WHERE p.cliente.idCliente = :idCliente ORDER BY p.fechaPedido DESC")
    List<Pedido> findByClienteIdWithDetalles(Integer idCliente);

    List<Pedido> findAllByOrderByFechaPedidoDesc();
}
