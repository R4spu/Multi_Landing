package com.multi.ecommerce.mapper;

import com.multi.ecommerce.dto.ProductoResponse;
import com.multi.ecommerce.entity.Producto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Prueba unitaria del mapeo entidad Producto -> DTO de respuesta.
 */
class EntityMapperTest {

    private final EntityMapper mapper = new EntityMapper();

    @Test
    @DisplayName("toProductoResponse copia los campos principales del producto")
    void toProductoResponseCopiaCampos() {
        Producto p = new Producto();
        p.setIdProducto(7);
        p.setNombre("Camiseta One Piece");
        p.setDescripcion("Luffy Gear 5");
        p.setTalla("L");
        p.setColor("Blanco");
        p.setPrecio(new BigDecimal("48000.00"));
        p.setStock(15);
        p.setImagenUrl("https://placehold.co/400x400");

        ProductoResponse r = mapper.toProductoResponse(p);

        assertEquals(7, r.getIdProducto());
        assertEquals("Camiseta One Piece", r.getNombre());
        assertEquals("L", r.getTalla());
        assertEquals(new BigDecimal("48000.00"), r.getPrecio());
        assertEquals(15, r.getStock());
    }
}
