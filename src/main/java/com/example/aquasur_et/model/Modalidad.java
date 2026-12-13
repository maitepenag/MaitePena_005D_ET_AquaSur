package com.example.aquasur_et.model;

public enum Modalidad {
    NORMAL("Normal", 0.0),
    EXPRES("Exprés", 0.20);

    private final String etiqueta;
    private final double porcentajeRecargo;

    Modalidad(String etiqueta, double porcentajeRecargo) {
        this.etiqueta = etiqueta;
        this.porcentajeRecargo = porcentajeRecargo;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public double getPorcentajeRecargo() {
        return porcentajeRecargo;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}