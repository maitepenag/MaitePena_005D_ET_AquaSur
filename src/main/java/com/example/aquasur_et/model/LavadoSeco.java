package com.example.aquasur_et.model;

import java.time.LocalDate;

public class LavadoSeco extends OrdenServicio {
    private CategoriaPrenda categoriaPrenda;
    private int cantidadPrendas;

    public LavadoSeco() {
        super();
    }

    public LavadoSeco(String codigo, Cliente cliente, LocalDate fechaIngreso,
                      Modalidad modalidad, EstadoOrden estado,
                      CategoriaPrenda categoriaPrenda, int cantidadPrendas) {
        super(codigo, cliente, fechaIngreso, modalidad, estado);
        setCategoriaPrenda(categoriaPrenda);
        setCantidadPrendas(cantidadPrendas);
    }

    public CategoriaPrenda getCategoriaPrenda() {
        return categoriaPrenda;
    }

    public void setCategoriaPrenda(CategoriaPrenda categoriaPrenda) {
        if (getEstado() == EstadoOrden.ENTREGADA) {
            throw new IllegalStateException("No se puede modificar una orden entregada.");
        }
        if (categoriaPrenda == null) {
            throw new IllegalArgumentException("Debe seleccionar una categoría de prenda.");
        }
        this.categoriaPrenda = categoriaPrenda;
    }

    public int getCantidadPrendas() {
        return cantidadPrendas;
    }

    public void setCantidadPrendas(int cantidadPrendas) {
        if (getEstado() == EstadoOrden.ENTREGADA) {
            throw new IllegalStateException("No se puede modificar una orden entregada.");
        }
        if (cantidadPrendas <= 0) {
            throw new IllegalArgumentException("La cantidad de prendas debe ser mayor a 0.");
        }
        this.cantidadPrendas = cantidadPrendas;
    }

    public int obtenerTarifaCategoria() {
        switch (categoriaPrenda) {
            case CAMISA:
                return 2500;
            case PANTALON:
                return 3000;
            case CHAQUETA:
                return 5000;
            case ABRIGO:
                return 7000;
            default:
                return 0;
        }
    }

    @Override
    public double calcularValorBase() {
        return cantidadPrendas * obtenerTarifaCategoria();
    }

    @Override
    public String getTipoServicio() {
        return "Lavado en seco";
    }

    @Override
    public String getDetalleServicio() {
        return cantidadPrendas + " x " + categoriaPrenda;
    }
}