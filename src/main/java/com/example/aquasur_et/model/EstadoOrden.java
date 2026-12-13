package com.example.aquasur_et.model;

public enum EstadoOrden {
    PENDIENTE("Pendiente"),
    ENTREGADA("Entregada");

    private final String etiqueta;

    EstadoOrden(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}