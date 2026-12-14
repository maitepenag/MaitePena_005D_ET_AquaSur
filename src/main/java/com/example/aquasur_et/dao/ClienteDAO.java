package com.example.aquasur_et.dao;

import com.example.aquasur_et.config.Conexion;
import com.example.aquasur_et.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class ClienteDAO implements ICrudable<Cliente> {

    @Override
    public void create(Cliente t) throws SQLException {
        try (Connection c = Conexion.getConnection()) {
            String sql = "INSERT INTO cliente(rut, nombres, apellidos, telefono, correo) VALUES(?,?,?,?,?)";
            PreparedStatement ps = c.prepareStatement(sql);
            ps.setString(1, t.getRut());
            ps.setString(2, t.getNombres());
            ps.setString(3, t.getApellidos());
            ps.setString(4, t.getTelefono());
            ps.setString(5, t.getCorreo());

            ps.executeUpdate();

            c.close();
        }
    }

    @Override
    public ArrayList<Cliente> read() throws SQLException {
        ArrayList<Cliente> clientes = new ArrayList<>();
        try (Connection c = Conexion.getConnection()) {
            String sql = "SELECT * FROM cliente;";
            PreparedStatement ps = c.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String rut = rs.getString("rut");
                String nombres = rs.getString("nombres");
                String apellidos = rs.getString("apellidos");
                String telefono = rs.getString("telefono");
                String correo = rs.getString("correo");

                Cliente cli = new Cliente(rut, nombres, apellidos, telefono, correo);
                clientes.add(cli);
            }
            c.close();
        }
        return clientes;
    }

    @Override
    public void update(Cliente t) throws SQLException {
        try (Connection c = Conexion.getConnection()) {
            String sql = "UPDATE cliente SET nombres = ?, apellidos = ?, telefono = ?, correo = ? WHERE rut = ?";
            PreparedStatement ps = c.prepareStatement(sql);
            ps.setString(1, t.getNombres());
            ps.setString(2, t.getApellidos());
            ps.setString(3, t.getTelefono());
            ps.setString(4, t.getCorreo());
            ps.setString(5, t.getRut());

            ps.executeUpdate();

            c.close();
        }
    }

    @Override
    public void delete(Cliente t) throws SQLException {
        try (Connection c = Conexion.getConnection()) {
            String sql = "DELETE FROM cliente WHERE rut = ?";
            PreparedStatement ps = c.prepareStatement(sql);
            ps.setString(1, t.getRut());

            ps.executeUpdate();

            c.close();
        }
    }

    public Cliente buscarPorRut(String rutBuscado) throws SQLException {
        Cliente cli = null;
        try (Connection c = Conexion.getConnection()) {
            String sql = "SELECT * FROM cliente WHERE rut = ?";
            PreparedStatement ps = c.prepareStatement(sql);
            ps.setString(1, rutBuscado);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String rut = rs.getString("rut");
                String nombres = rs.getString("nombres");
                String apellidos = rs.getString("apellidos");
                String telefono = rs.getString("telefono");
                String correo = rs.getString("correo");

                cli = new Cliente(rut, nombres, apellidos, telefono, correo);
            }
            c.close();
        }
        return cli;
    }
}