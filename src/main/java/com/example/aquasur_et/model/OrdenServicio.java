package com.example.aquasur_et.model;

import java.time.LocalDate;

public abstract class OrdenServicio implements ICalculable {
    private String codigo;
    private Cliente cliente;
    private LocalDate fechaIngreso;
    private Modalidad modalidad;
    private EstadoOrden estado;

    public OrdenServicio() {
        this.fechaIngreso = LocalDate.now();
        this.estado = EstadoOrden.PENDIENTE;
    }

    public OrdenServicio(String codigo, Cliente cliente, LocalDate fechaIngreso,
                         Modalidad modalidad, EstadoOrden estado) {
        this.codigo = codigo;
        this.cliente = cliente;
        this.fechaIngreso = fechaIngreso != null ? fechaIngreso : LocalDate.now();
        this.modalidad = modalidad;
        this.estado = estado != null ? estado : EstadoOrden.PENDIENTE;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (this.estado == EstadoOrden.ENTREGADA) {
            throw new IllegalStateException("No se puede modificar una orden entregada.");
        }
        this.cliente = cliente;
    }

    public LocalDate getFechaIngreso() {
        return fechaIngreso;
    }

    public void setFechaIngreso(LocalDate fechaIngreso) {
        this.fechaIngreso = fechaIngreso;
    }

    public Modalidad getModalidad() {
        return modalidad;
    }

    public void setModalidad(Modalidad modalidad) {
        if (this.estado == EstadoOrden.ENTREGADA) {
            throw new IllegalStateException("No se puede modificar una orden entregada.");
        }
        this.modalidad = modalidad;
    }

    public EstadoOrden getEstado() {
        return estado;
    }

    public void setEstado(EstadoOrden estado) {
        if (this.estado == EstadoOrden.ENTREGADA && estado != EstadoOrden.ENTREGADA) {
            throw new IllegalStateException("Una orden entregada no puede volver a estado Pendiente.");
        }
        this.estado = estado;
    }

    public void marcarComoEntregada() {
        if (this.estado == EstadoOrden.ENTREGADA) {
            throw new IllegalStateException("La orden ya se encuentra entregada.");
        }
        this.estado = EstadoOrden.ENTREGADA;
    }

    public abstract double calcularValorBase();

    public double calcularDescuento() {
        double base = calcularValorBase();
        if (base >= 30000) {
            return base * 0.10;
        }
        return 0;
    }

    public double calcularRecargo() {
        double subtotal = calcularValorBase() - calcularDescuento();
        if (modalidad == Modalidad.EXPRES) {
            return subtotal * 0.20;
        }
        return 0;
    }

    @Override
    public int calcularTotal() {
        double subtotal = calcularValorBase() - calcularDescuento();
        double total = subtotal + calcularRecargo();
        return (int) Math.round(total);
    }

    public abstract String getTipoServicio();

    public abstract String getDetalleServicio();
}