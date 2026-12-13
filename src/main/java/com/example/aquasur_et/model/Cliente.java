package com.example.aquasur_et.model;

public class Cliente {
    private String rut;
    private String nombres;
    private String apellidos;
    private String telefono;
    private String correo;

    public Cliente() {
    }

    public Cliente(String rut, String nombres, String apellidos, String telefono, String correo) {
        this.rut = rut;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.telefono = telefono;
        this.correo = correo;
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || !rut.trim().toUpperCase().matches("^[0-9]{7,8}-[0-9K]$")) {
            throw new IllegalArgumentException("RUT inválido. Debe ser sin puntos ni espacios (ej: 12345678-K).");
        }
        this.rut = rut.trim().toUpperCase();
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        if (nombres == null || nombres.trim().isEmpty()) {
            throw new IllegalArgumentException("Los Nombres son obligatorios.");
        }
        this.nombres = nombres.trim();
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        if (apellidos == null || apellidos.trim().isEmpty()) {
            throw new IllegalArgumentException("Los Apellidos son obligatorios.");
        }
        this.apellidos = apellidos.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || telefono.trim().isEmpty()) {
            throw new IllegalArgumentException("El teléfono es obligatorio.");
        }
        this.telefono = telefono.trim();
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        if (correo == null || !correo.trim().matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            throw new IllegalArgumentException("Correo electrónico inválido.");
        }
        this.correo = correo.trim();
    }

    public String getNombreCompleto() {
        return nombres + " " + apellidos;
    }

    @Override
    public String toString() {
        return rut + " - " + getNombreCompleto();
    }
}
