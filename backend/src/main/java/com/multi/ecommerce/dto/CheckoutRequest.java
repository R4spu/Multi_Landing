package com.multi.ecommerce.dto;

import jakarta.validation.constraints.*;

public class CheckoutRequest {

    @NotBlank(message = "La direccion es obligatoria")
    @Size(max = 255)
    private String direccionEntrega;

    @Size(max = 2000)
    private String indicacionesEnvio;

    @NotBlank(message = "El metodo de pago es obligatorio")
    @Pattern(regexp = "^(Pago Directo|Contraentrega)$", message = "Metodo de pago invalido")
    private String metodoPago;

    public String getDireccionEntrega() { return direccionEntrega; }
    public void setDireccionEntrega(String direccionEntrega) { this.direccionEntrega = direccionEntrega; }
    public String getIndicacionesEnvio() { return indicacionesEnvio; }
    public void setIndicacionesEnvio(String indicacionesEnvio) { this.indicacionesEnvio = indicacionesEnvio; }
    public String getMetodoPago() { return metodoPago; }
    public void setMetodoPago(String metodoPago) { this.metodoPago = metodoPago; }
}
