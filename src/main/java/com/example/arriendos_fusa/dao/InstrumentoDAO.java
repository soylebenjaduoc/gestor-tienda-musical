package com.example.arriendos_fusa.dao;

import com.example.arriendos_fusa.model.Instrumento;
import java.sql.SQLException;
import java.util.List;

public interface InstrumentoDAO {

    boolean insertar(Instrumento instrumento) throws SQLException;

    boolean actualizar(Instrumento instrumento) throws SQLException;

    boolean eliminar(String codigo) throws SQLException;

    Instrumento buscarPorCodigo(String codigo) throws SQLException;

    List<Instrumento> listarTodos() throws SQLException;
}