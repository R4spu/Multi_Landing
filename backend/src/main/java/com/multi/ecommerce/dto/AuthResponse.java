package com.multi.ecommerce.dto;

public class AuthResponse {

    private String token;
    private String tipo = "Bearer";
    private Long idUsuario;
    private String email;
    private String nombre;
    private String rol;
    private Integer idCliente;

    public AuthResponse() {}

    public AuthResponse(String token, Long idUsuario, String email, String nombre, String rol, Integer idCliente) {
        this.token = token;
        this.idUsuario = idUsuario;
        this.email = email;
        this.nombre = nombre;
        this.rol = rol;
        this.idCliente = idCliente;
    }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public Long getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Long idUsuario) { this.idUsuario = idUsuario; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }
    public Integer getIdCliente() { return idCliente; }
    public void setIdCliente(Integer idCliente) { this.idCliente = idCliente; }
}
