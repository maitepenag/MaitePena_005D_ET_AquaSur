package com.example.aquasur_et.dao;

import com.example.aquasur_et.config.Conexion;
import com.example.aquasur_et.model.CategoriaPrenda;
import com.example.aquasur_et.model.Cliente;
import com.example.aquasur_et.model.EstadoOrden;
import com.example.aquasur_et.model.LavadoPeso;
import com.example.aquasur_et.model.LavadoSeco;
import com.example.aquasur_et.model.Modalidad;
import com.example.aquasur_et.model.OrdenServicio;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;

public class OrdenServicioDAO implements ICrudable<OrdenServicio> {

    @Override
    public void create(OrdenServicio t) throws SQLException {
        try (Connection c = Conexion.getConnection()) {
            String sql = "INSERT INTO orden_servicio(codigo, rut_cliente, fecha_ingreso, tipo_servicio, modalidad, estado, peso_kg, categoria_prenda, cantidad_prendas) VALUES(?,?,?,?,?,?,?,?,?)";
            PreparedStatement ps = c.prepareStatement(sql);
            ps.setString(1, t.getCodigo());
            ps.setString(2, t.getCliente().getRut());
            ps.setDate(3, Date.valueOf(t.getFechaIngreso()));
            ps.setString(5, t.getModalidad().name());
            ps.setString(6, t.getEstado().name());

            if (t instanceof LavadoPeso) {
                LavadoPeso lp = (LavadoPeso) t;
                ps.setString(4, "LAVADO_PESO");
                ps.setDouble(7, lp.getPesoKg());
                ps.setNull(8, Types.VARCHAR);
                ps.setNull(9, Types.INTEGER);
            } else if (t instanceof LavadoSeco) {
                LavadoSeco ls = (LavadoSeco) t;
                ps.setString(4, "LAVADO_SECO");
                ps.setNull(7, Types.DOUBLE);
                ps.setString(8, ls.getCategoriaPrenda().name());
                ps.setInt(9, ls.getCantidadPrendas());
            }

            ps.executeUpdate();

            c.close();
        }
    }

    @Override
    public ArrayList<OrdenServicio> read() throws SQLException {
        ArrayList<OrdenServicio> ordenes = new ArrayList<>();
        try (Connection c = Conexion.getConnection()) {
            String sql = "SELECT o.*, c.nombres, c.apellidos, c.telefono, c.correo " +
                    "FROM orden_servicio o INNER JOIN cliente c ON o.rut_cliente = c.rut;";
            PreparedStatement ps = c.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String rut = rs.getString("rut_cliente");
                String nombres = rs.getString("nombres");
                String apellidos = rs.getString("apellidos");
                String telefono = rs.getString("telefono");
                String correo = rs.getString("correo");
                Cliente cli = new Cliente(rut, nombres, apellidos, telefono, correo);

                String codigo = rs.getString("codigo");
                LocalDate fechaIngreso = rs.getDate("fecha_ingreso").toLocalDate();
                String tipoServicio = rs.getString("tipo_servicio");
                Modalidad modalidad = Modalidad.valueOf(rs.getString("modalidad"));
                EstadoOrden estadoReal = EstadoOrden.valueOf(rs.getString("estado"));

                OrdenServicio orden;
                if (tipoServicio.equals("LAVADO_PESO")) {
                    double pesoKg = rs.getDouble("peso_kg");
                    orden = new LavadoPeso(codigo, cli, fechaIngreso, modalidad, EstadoOrden.PENDIENTE, pesoKg);
                } else {
                    CategoriaPrenda categoria = CategoriaPrenda.valueOf(rs.getString("categoria_prenda"));
                    int cantidad = rs.getInt("cantidad_prendas");
                    orden = new LavadoSeco(codigo, cli, fechaIngreso, modalidad, EstadoOrden.PENDIENTE, categoria, cantidad);
                }
                orden.setEstado(estadoReal);

                ordenes.add(orden);
            }
            c.close();
        }
        return ordenes;
    }

    @Override
    public void update(OrdenServicio t) throws SQLException {
        try (Connection c = Conexion.getConnection()) {
            String sql = "UPDATE orden_servicio SET rut_cliente = ?, fecha_ingreso = ?, tipo_servicio = ?, modalidad = ?, estado = ?, peso_kg = ?, categoria_prenda = ?, cantidad_prendas = ? WHERE codigo = ?";
            PreparedStatement ps = c.prepareStatement(sql);
            ps.setString(1, t.getCliente().getRut());
            ps.setDate(2, Date.valueOf(t.getFechaIngreso()));
            ps.setString(4, t.getModalidad().name());
            ps.setString(5, t.getEstado().name());

            if (t instanceof LavadoPeso) {
                LavadoPeso lp = (LavadoPeso) t;
                ps.setString(3, "LAVADO_PESO");
                ps.setDouble(6, lp.getPesoKg());
                ps.setNull(7, Types.VARCHAR);
                ps.setNull(8, Types.INTEGER);
            } else if (t instanceof LavadoSeco) {
                LavadoSeco ls = (LavadoSeco) t;
                ps.setString(3, "LAVADO_SECO");
                ps.setNull(6, Types.DOUBLE);
                ps.setString(7, ls.getCategoriaPrenda().name());
                ps.setInt(8, ls.getCantidadPrendas());
            }

            ps.setString(9, t.getCodigo());

            ps.executeUpdate();

            c.close();
        }
    }

    @Override
    public void delete(OrdenServicio t) throws SQLException {
        try (Connection c = Conexion.getConnection()) {
            String sql = "DELETE FROM orden_servicio WHERE codigo = ?";
            PreparedStatement ps = c.prepareStatement(sql);
            ps.setString(1, t.getCodigo());

            ps.executeUpdate();

            c.close();
        }
    }
}