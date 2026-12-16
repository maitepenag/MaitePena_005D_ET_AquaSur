package com.example.aquasur_et.repository;

import com.example.aquasur_et.dao.ICrudable;
import com.example.aquasur_et.model.Cliente;
import com.example.aquasur_et.model.OrdenServicio;

import java.sql.SQLException;
import java.util.ArrayList;

public class AquaSurRepository {

    private final ICrudable<Cliente> clienteDAO;
    private final ICrudable<OrdenServicio> ordenDAO;

    public AquaSurRepository(ICrudable<Cliente> clienteDAO, ICrudable<OrdenServicio> ordenDAO) {
        this.clienteDAO = clienteDAO;
        this.ordenDAO = ordenDAO;
    }

    public void guardarCliente(Cliente cliente) throws SQLException {
        clienteDAO.create(cliente);
    }

    public ArrayList<Cliente> listarClientes() throws SQLException {
        return clienteDAO.read();
    }

    public void actualizarCliente(Cliente cliente) throws SQLException {
        clienteDAO.update(cliente);
    }

    public void eliminarCliente(Cliente cliente) throws SQLException {
        clienteDAO.delete(cliente);
    }

    public Cliente buscarPorRut(String rut) throws SQLException {
        for (Cliente c : clienteDAO.read()) {
            if (c.getRut().equalsIgnoreCase(rut)) {
                return c;
            }
        }
        return null;
    }

    public void guardarOrden(OrdenServicio orden) throws SQLException {
        ordenDAO.create(orden);
    }

    public ArrayList<OrdenServicio> listarOrdenes() throws SQLException {
        return ordenDAO.read();
    }

    public void actualizarOrden(OrdenServicio orden) throws SQLException {
        ordenDAO.update(orden);
    }

    public void eliminarOrden(OrdenServicio orden) throws SQLException {
        ordenDAO.delete(orden);
    }
}