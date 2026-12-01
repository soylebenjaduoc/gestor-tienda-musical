package com.example.arriendos_fusa.dao;

import com.example.arriendos_fusa.conexion.ConexionBD;
import com.example.arriendos_fusa.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAOImpl implements ClienteDAO {

    @Override
    public boolean insertar(Cliente cliente) throws SQLException {
        String sql = "INSERT INTO cliente (rut, nombre_completo, telefono, correo) VALUES (?, ?, ?, ?)";
        Connection conn = null;
        try {
            conn = ConexionBD.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, cliente.getRut());
                ps.setString(2, cliente.getNombreCompleto());
                ps.setString(3, cliente.getTelefono());
                ps.setString(4, cliente.getCorreo());
                return ps.executeUpdate() > 0;
            }
        } finally {
            ConexionBD.cerrarConexion(conn);
        }
    }

    @Override
    public boolean actualizar(Cliente cliente) throws SQLException {
        String sql = "UPDATE cliente SET nombre_completo = ?, telefono = ?, correo = ? WHERE rut = ?";
        Connection conn = null;
        try {
            conn = ConexionBD.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, cliente.getNombreCompleto());
                ps.setString(2, cliente.getTelefono());
                ps.setString(3, cliente.getCorreo());
                ps.setString(4, cliente.getRut());
                return ps.executeUpdate() > 0;
            }
        } finally {
            ConexionBD.cerrarConexion(conn);
        }
    }

    @Override
    public boolean eliminar(String rut) throws SQLException {
        if (rut == null || rut.trim().isEmpty()) {
            return false;
        }
        String sql = "DELETE FROM cliente WHERE rut = ?";
        Connection conn = null;
        try {
            conn = ConexionBD.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, rut.trim().toUpperCase());
                return ps.executeUpdate() > 0;
            }
        } finally {
            ConexionBD.cerrarConexion(conn);
        }
    }

    @Override
    public Cliente buscarPorRut(String rut) throws SQLException {
        if (rut == null || rut.trim().isEmpty()) {
            return null;
        }
        String sql = "SELECT rut, nombre_completo, telefono, correo FROM cliente WHERE rut = ?";
        Connection conn = null;
        try {
            conn = ConexionBD.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, rut.trim().toUpperCase());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapearCliente(rs);
                    }
                }
            }
        } finally {
            ConexionBD.cerrarConexion(conn);
        }
        return null;
    }

    @Override
    public List<Cliente> listarTodos() throws SQLException {
        String sql = "SELECT rut, nombre_completo, telefono, correo FROM cliente ORDER BY nombre_completo ASC";
        List<Cliente> clientes = new ArrayList<>();
        Connection conn = null;
        try {
            conn = ConexionBD.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    clientes.add(mapearCliente(rs));
                }
            }
        } finally {
            ConexionBD.cerrarConexion(conn);
        }
        return clientes;
    }

    private Cliente mapearCliente(ResultSet rs) throws SQLException {
        return new Cliente(
                rs.getString("rut"),
                rs.getString("nombre_completo"),
                rs.getString("telefono"),
                rs.getString("correo")
        );
    }
}