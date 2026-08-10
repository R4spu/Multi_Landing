package com.multi.ecommerce.mapper;

import com.multi.ecommerce.dto.*;
import com.multi.ecommerce.entity.*;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Convierte entidades persistidas en contratos de API para no exponer el modelo JPA directamente. */
@Component
public class EntityMapper {

    public ProductoResponse toProductoResponse(Producto p) {
        ProductoResponse r = new ProductoResponse();
        r.setIdProducto(p.getIdProducto());
        r.setNombre(p.getNombre());
        r.setDescripcion(p.getDescripcion());
        r.setTalla(p.getTalla());
        r.setColor(p.getColor());
        r.setPrecio(p.getPrecio());
        r.setStock(p.getStock());
        r.setImagenUrl(p.getImagenUrl());
        r.setFechaCreacion(p.getFechaCreacion());
        return r;
    }

    public Producto toProducto(ProductoRequest req) {
        Producto p = new Producto();
        p.setNombre(req.getNombre());
        p.setDescripcion(req.getDescripcion());
        p.setTalla(req.getTalla());
        p.setColor(req.getColor());
        p.setPrecio(req.getPrecio());
        p.setStock(req.getStock());
        p.setImagenUrl(req.getImagenUrl());
        return p;
    }

    public void updateProducto(Producto p, ProductoRequest req) {
        p.setNombre(req.getNombre());
        p.setDescripcion(req.getDescripcion());
        p.setTalla(req.getTalla());
        p.setColor(req.getColor());
        p.setPrecio(req.getPrecio());
        p.setStock(req.getStock());
        p.setImagenUrl(req.getImagenUrl());
    }

    public CarritoResponse toCarritoResponse(CarritoCompra carrito) {
        CarritoResponse r = new CarritoResponse();
        r.setIdCarrito(carrito.getIdCarrito());
        List<CarritoResponse.CarritoItemResponse> items = new ArrayList<>();
        BigDecimal subtotal = BigDecimal.ZERO;
        // El total se recalcula desde precio y cantidad; nunca se confía en un total enviado por el navegador.
        for (CarritoItem item : carrito.getItems()) {
            CarritoResponse.CarritoItemResponse ir = new CarritoResponse.CarritoItemResponse();
            Producto prod = item.getProducto();
            BigDecimal line = prod.getPrecio().multiply(BigDecimal.valueOf(item.getCantidad()));
            ir.setIdItem(item.getIdItem());
            ir.setIdProducto(prod.getIdProducto());
            ir.setNombre(prod.getNombre());
            ir.setImagenUrl(prod.getImagenUrl());
            ir.setPrecio(prod.getPrecio());
            ir.setCantidad(item.getCantidad());
            ir.setLineTotal(line);
            subtotal = subtotal.add(line);
            items.add(ir);
        }
        r.setItems(items);
        r.setSubtotal(subtotal);
        r.setTotal(subtotal);
        return r;
    }

    public PedidoResponse toPedidoResponse(Pedido pedido) {
        PedidoResponse r = new PedidoResponse();
        r.setIdPedido(pedido.getIdPedido());
        r.setFechaPedido(pedido.getFechaPedido());
        r.setTotal(pedido.getTotal());
        r.setMetodoPago(pedido.getMetodoPago());
        r.setEstadoPedido(pedido.getEstadoPedido().name());
        r.setDireccionEntrega(pedido.getDireccionEntrega());
        r.setIndicacionesEnvio(pedido.getIndicacionesEnvio());
        List<PedidoResponse.DetalleResponse> detalles = new ArrayList<>();
        for (PedidoDetalle d : pedido.getDetalles()) {
            PedidoResponse.DetalleResponse dr = new PedidoResponse.DetalleResponse();
            dr.setIdProducto(d.getProducto().getIdProducto());
            dr.setNombreProducto(d.getProducto().getNombre());
            dr.setCantidad(d.getCantidad());
            dr.setPrecioUnitario(d.getPrecioUnitario());
            detalles.add(dr);
        }
        r.setDetalles(detalles);
        return r;
    }
}
