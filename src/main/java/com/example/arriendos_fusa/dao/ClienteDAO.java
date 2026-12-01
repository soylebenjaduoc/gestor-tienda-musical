package com.example.arriendos_fusa.dao;

import com.example.arriendos_fusa.model.Cliente;
import java.sql.SQLException;
import java.util.List;

public interface ClienteDAO {

    boolean insertar(Cliente cliente) throws SQLException;

    boolean actualizar(Cliente cliente) throws SQLException;

    boolean eliminar(String rut) throws SQLException;

    Cliente buscarPorRut(String rut) throws SQLException;

    List<Cliente> listarTodos() throws SQLException;
}