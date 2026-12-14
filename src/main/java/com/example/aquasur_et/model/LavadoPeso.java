package com.example.aquasur_et.model;

import java.time.LocalDate;

public class LavadoPeso extends OrdenServicio {
    private static final int TARIFA_POR_KG = 3500;
    private double pesoKg;

    public LavadoPeso() {
        super();
    }

    public LavadoPeso(String codigo, Cliente cliente, LocalDate fechaIngreso,
                      Modalidad modalidad, EstadoOrden estado, double pesoKg) {
        super(codigo, cliente, fechaIngreso, modalidad, estado);
        setPesoKg(pesoKg);
    }

    public double getPesoKg() {
        return pesoKg;
    }

    public void setPesoKg(double pesoKg) {
        if (getEstado() == EstadoOrden.ENTREGADA) {
            throw new IllegalStateException("No se puede modificar una orden entregada.");
        }
        if (pesoKg < 1.0) {
            throw new IllegalArgumentException("El peso mínimo para lavado por peso es 1 kg.");
        }
        this.pesoKg = pesoKg;
    }

    @Override
    public double calcularValorBase() {
        return pesoKg * TARIFA_POR_KG;
    }

    @Override
    public String getTipoServicio() {
        return "Lavado por peso";
    }

    @Override
    public String getDetalleServicio() {
        return pesoKg + " kg";
    }
}