package com.example.arriendos_fusa.dao;

import com.example.arriendos_fusa.conexion.ConexionBD;
import com.example.arriendos_fusa.model.Cliente;
import com.example.arriendos_fusa.model.Instrumento;
import com.example.arriendos_fusa.model.InstrumentoCuerda;
import com.example.arriendos_fusa.model.InstrumentoTeclado;
import com.example.arriendos_fusa.model.InstrumentoViento;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class InstrumentoDAOImpl implements InstrumentoDAO {

    private static final String SELECT_BASE =
            "SELECT i.codigo, i.tipo, i.marca, i.modelo, i.anio_fabricacion, " +
                    "i.tarifa_base_diaria, i.estado, i.rut_cliente, " +
                    "c.rut AS c_rut, c.nombre_completo, c.telefono, c.correo, " +
                    "ic.cantidad_cuerdas, ic.electroacustico, " +
                    "iv.material, iv.afinacion, " +
                    "it.cantidad_teclas, it.sensibilidad_tacto " +
                    "FROM instrumento i " +
                    "LEFT JOIN cliente c ON i.rut_cliente = c.rut " +
                    "LEFT JOIN instrumento_cuerda ic ON i.codigo = ic.codigo_instrumento " +
                    "LEFT JOIN instrumento_viento iv ON i.codigo = iv.codigo_instrumento " +
                    "LEFT JOIN instrumento_teclado it ON i.codigo = it.codigo_instrumento";

    @Override
    public boolean insertar(Instrumento instrumento) throws SQLException {
        String sqlBase =
                "INSERT INTO instrumento " +
                        "(codigo, tipo, marca, modelo, anio_fabricacion, tarifa_base_diaria, estado, rut_cliente) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = ConexionBD.getConnection();
            conn.setAutoCommit(false);

            int filasBase;
            try (PreparedStatement ps = conn.prepareStatement(sqlBase)) {
                ps.setString(1, instrumento.getCodigo());
                ps.setString(2, instrumento.getTipo());
                ps.setString(3, instrumento.getMarca());
                ps.setString(4, instrumento.getModelo());
                ps.setInt(5, instrumento.getAnioFabricacion());
                ps.setDouble(6, instrumento.getTarifaBaseDiaria());
                ps.setString(7, instrumento.getEstado());
                if (instrumento.getCliente() != null) {
                    ps.setString(8, instrumento.getCliente().getRut());
                } else {
                    ps.setNull(8, Types.VARCHAR);
                }
                filasBase = ps.executeUpdate();
            }

            int filasHija = insertarSubtipo(conn, instrumento);

            if (filasBase > 0 && filasHija > 0) {
                conn.commit();
                return true;
            } else {
                conn.rollback();
                return false;
            }
        } catch (SQLException e) {
            hacerRollbackSeguro(conn, e);
            throw e;
        } finally {
            restaurarYCerrar(conn);
        }
    }

    @Override
    public boolean actualizar(Instrumento instrumento) throws SQLException {
        String sqlBase =
                "UPDATE instrumento " +
                        "SET marca = ?, modelo = ?, anio_fabricacion = ?, " +
                        "tarifa_base_diaria = ?, estado = ?, rut_cliente = ? " +
                        "WHERE codigo = ?";

        Connection conn = null;
        try {
            conn = ConexionBD.getConnection();
            conn.setAutoCommit(false);

            int filasBase;
            try (PreparedStatement ps = conn.prepareStatement(sqlBase)) {
                ps.setString(1, instrumento.getMarca());
                ps.setString(2, instrumento.getModelo());
                ps.setInt(3, instrumento.getAnioFabricacion());
                ps.setDouble(4, instrumento.getTarifaBaseDiaria());
                ps.setString(5, instrumento.getEstado());
                if (instrumento.getCliente() != null) {
                    ps.setString(6, instrumento.getCliente().getRut());
                } else {
                    ps.setNull(6, Types.VARCHAR);
                }
                ps.setString(7, instrumento.getCodigo());
                filasBase = ps.executeUpdate();
            }

            int filasHija = actualizarSubtipo(conn, instrumento);

            if (filasBase > 0 && filasHija > 0) {
                conn.commit();
                return true;
            } else {
                conn.rollback();
                return false;
            }
        } catch (SQLException e) {
            hacerRollbackSeguro(conn, e);
            throw e;
        } finally {
            restaurarYCerrar(conn);
        }
    }

    @Override
    public boolean eliminar(String codigo) throws SQLException {
        if (codigo == null || codigo.trim().isEmpty()) {
            return false;
        }
        String sql = "DELETE FROM instrumento WHERE codigo = ?";
        Connection conn = null;
        try {
            conn = ConexionBD.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, codigo.trim().toUpperCase());
                return ps.executeUpdate() > 0;
            }
        } finally {
            ConexionBD.cerrarConexion(conn);
        }
    }

    @Override
    public Instrumento buscarPorCodigo(String codigo) throws SQLException {
        if (codigo == null || codigo.trim().isEmpty()) {
            return null;
        }
        String sql = SELECT_BASE + " WHERE i.codigo = ?";
        Connection conn = null;
        try {
            conn = ConexionBD.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, codigo.trim().toUpperCase());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapearInstrumento(rs);
                    }
                }
            }
        } finally {
            ConexionBD.cerrarConexion(conn);
        }
        return null;
    }

    @Override
    public List<Instrumento> listarTodos() throws SQLException {
        String sql = SELECT_BASE + " ORDER BY i.codigo ASC";
        List<Instrumento> instrumentos = new ArrayList<>();
        Connection conn = null;
        try {
            conn = ConexionBD.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    instrumentos.add(mapearInstrumento(rs));
                }
            }
        } finally {
            ConexionBD.cerrarConexion(conn);
        }
        return instrumentos;
    }

    private int insertarSubtipo(Connection conn, Instrumento instrumento) throws SQLException {
        if (instrumento instanceof InstrumentoCuerda) {
            InstrumentoCuerda cuerda = (InstrumentoCuerda) instrumento;
            String sql = "INSERT INTO instrumento_cuerda (codigo_instrumento, cantidad_cuerdas, electroacustico) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, cuerda.getCodigo());
                ps.setInt(2, cuerda.getCantidadCuerdas());
                ps.setBoolean(3, cuerda.isElectroacustico());
                return ps.executeUpdate();
            }
        } else if (instrumento instanceof InstrumentoViento) {
            InstrumentoViento viento = (InstrumentoViento) instrumento;
            String sql = "INSERT INTO instrumento_viento (codigo_instrumento, material, afinacion) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, viento.getCodigo());
                ps.setString(2, viento.getMaterial());
                ps.setString(3, viento.getAfinacion());
                return ps.executeUpdate();
            }
        } else if (instrumento instanceof InstrumentoTeclado) {
            InstrumentoTeclado teclado = (InstrumentoTeclado) instrumento;
            String sql = "INSERT INTO instrumento_teclado (codigo_instrumento, cantidad_teclas, sensibilidad_tacto) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, teclado.getCodigo());
                ps.setInt(2, teclado.getCantidadTeclas());
                ps.setBoolean(3, teclado.isSensibilidadTacto());
                return ps.executeUpdate();
            }
        }
        throw new IllegalArgumentException("Tipo de instrumento no soportado: " + instrumento.getClass().getSimpleName());
    }

    private int actualizarSubtipo(Connection conn, Instrumento instrumento) throws SQLException {
        if (instrumento instanceof InstrumentoCuerda) {
            InstrumentoCuerda cuerda = (InstrumentoCuerda) instrumento;
            String sql = "UPDATE instrumento_cuerda SET cantidad_cuerdas = ?, electroacustico = ? WHERE codigo_instrumento = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, cuerda.getCantidadCuerdas());
                ps.setBoolean(2, cuerda.isElectroacustico());
                ps.setString(3, cuerda.getCodigo());
                return ps.executeUpdate();
            }
        } else if (instrumento instanceof InstrumentoViento) {
            InstrumentoViento viento = (InstrumentoViento) instrumento;
            String sql = "UPDATE instrumento_viento SET material = ?, afinacion = ? WHERE codigo_instrumento = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, viento.getMaterial());
                ps.setString(2, viento.getAfinacion());
                ps.setString(3, viento.getCodigo());
                return ps.executeUpdate();
            }
        } else if (instrumento instanceof InstrumentoTeclado) {
            InstrumentoTeclado teclado = (InstrumentoTeclado) instrumento;
            String sql = "UPDATE instrumento_teclado SET cantidad_teclas = ?, sensibilidad_tacto = ? WHERE codigo_instrumento = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, teclado.getCantidadTeclas());
                ps.setBoolean(2, teclado.isSensibilidadTacto());
                ps.setString(3, teclado.getCodigo());
                return ps.executeUpdate();
            }
        }
        throw new IllegalArgumentException("Tipo de instrumento no soportado: " + instrumento.getClass().getSimpleName());
    }

    private Instrumento mapearInstrumento(ResultSet rs) throws SQLException {
        Cliente cliente = null;
        String rutCliente = rs.getString("c_rut");
        if (rutCliente != null) {
            cliente = new Cliente(
                    rutCliente,
                    rs.getString("nombre_completo"),
                    rs.getString("telefono"),
                    rs.getString("correo")
            );
        }

        String codigo = rs.getString("codigo");
        String tipo = rs.getString("tipo");
        String marca = rs.getString("marca");
        String modelo = rs.getString("modelo");
        int anio = rs.getInt("anio_fabricacion");
        double tarifaBase = rs.getDouble("tarifa_base_diaria");
        String estado = rs.getString("estado");

        if ("Cuerda".equalsIgnoreCase(tipo)) {
            return new InstrumentoCuerda(
                    codigo, marca, modelo, anio, tarifaBase, estado, cliente,
                    rs.getInt("cantidad_cuerdas"),
                    rs.getBoolean("electroacustico")
            );
        } else if ("Viento".equalsIgnoreCase(tipo)) {
            return new InstrumentoViento(
                    codigo, marca, modelo, anio, tarifaBase, estado, cliente,
                    rs.getString("material"),
                    rs.getString("afinacion")
            );
        } else if ("Teclado".equalsIgnoreCase(tipo)) {
            return new InstrumentoTeclado(
                    codigo, marca, modelo, anio, tarifaBase, estado, cliente,
                    rs.getInt("cantidad_teclas"),
                    rs.getBoolean("sensibilidad_tacto")
            );
        }
        throw new SQLException("Tipo de instrumento desconocido en base de datos: " + tipo);
    }

    private void hacerRollbackSeguro(Connection conn, SQLException original) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException ex) {
                original.addSuppressed(ex);
            }
        }
    }

    private void restaurarYCerrar(Connection conn) {
        if (conn != null) {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException ignored) {
            }
        }
        ConexionBD.cerrarConexion(conn);
    }
}