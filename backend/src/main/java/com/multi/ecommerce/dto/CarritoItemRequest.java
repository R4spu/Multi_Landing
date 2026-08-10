package com.multi.ecommerce.dto;

import jakarta.validation.constraints.*;

public class CarritoItemRequest {

    @NotNull
    @Positive
    private Integer idProducto;

    @NotNull
    @Min(1)
    @Max(99)
    private Integer cantidad = 1;

    public Integer getIdProducto() { return idProducto; }
    public void setIdProducto(Integer idProducto) { this.idProducto = idProducto; }
    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }
}
