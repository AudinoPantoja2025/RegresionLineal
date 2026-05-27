package com.regression.domain.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class Persona {
    private UUID id;
    private String nombre;
    private String email;
    private String rol;
    private String ciudad;
    private String barrio;
    private String genero;
    private Integer estrato;
    private LocalDateTime fechaCreacion;
    private Boolean activo;

    public Persona() {}

    public Persona(UUID id, String nombre, String email, String rol, String ciudad,
                   String barrio, String genero, Integer estrato,
                   LocalDateTime fechaCreacion, Boolean activo) {
        this.id = id;
        this.nombre = nombre;
        this.email = email;
        this.rol = rol;
        this.ciudad = ciudad;
        this.barrio = barrio;
        this.genero = genero;
        this.estrato = estrato;
        this.fechaCreacion = fechaCreacion;
        this.activo = activo;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }
    public String getCiudad() { return ciudad; }
    public void setCiudad(String ciudad) { this.ciudad = ciudad; }
    public String getBarrio() { return barrio; }
    public void setBarrio(String barrio) { this.barrio = barrio; }
    public String getGenero() { return genero; }
    public void setGenero(String genero) { this.genero = genero; }
    public Integer getEstrato() { return estrato; }
    public void setEstrato(Integer estrato) { this.estrato = estrato; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }
    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }
}
