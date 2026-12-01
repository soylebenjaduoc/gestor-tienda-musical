package com.example.arriendos_fusa.repository;

import com.example.arriendos_fusa.dao.ClienteDAO;
import com.example.arriendos_fusa.dao.InstrumentoDAO;
import com.example.arriendos_fusa.model.Cliente;
import com.example.arriendos_fusa.model.Instrumento;

import java.sql.SQLException;
import java.util.List;

public class ArriendoRepository {

    private static final int MINIMO_ARRIENDOS_DESCUENTO = 3;

    private final ClienteDAO clienteDAO;
    private final InstrumentoDAO instrumentoDAO;

    public ArriendoRepository(ClienteDAO clienteDAO, InstrumentoDAO instrumentoDAO) {
        this.clienteDAO = clienteDAO;
        this.instrumentoDAO = instrumentoDAO;
    }

    // ==================== CLIENTES ====================

    public boolean registrarCliente(Cliente cliente) throws SQLException {
        if (clienteDAO.buscarPorRut(cliente.getRut()) != null) {
            throw new IllegalArgumentException("Ya existe un cliente registrado con el RUT " + cliente.getRut() + ".");
        }
        return clienteDAO.insertar(cliente);
    }

    public boolean actualizarCliente(Cliente cliente) throws SQLException {
        if (clienteDAO.buscarPorRut(cliente.getRut()) == null) {
            throw new IllegalArgumentException("No se encontró un cliente con el RUT " + cliente.getRut() + ".");
        }
        return clienteDAO.actualizar(cliente);
    }

    public boolean eliminarCliente(String rut) throws SQLException {
        if (contarArriendosActivos(rut) > 0) {
            throw new IllegalStateException("No se puede eliminar el cliente porque mantiene instrumentos arrendados.");
        }
        return clienteDAO.eliminar(rut);
    }

    public Cliente buscarClientePorRut(String rut) throws SQLException {
        return clienteDAO.buscarPorRut(rut);
    }

    public List<Cliente> listarClientes() throws SQLException {
        return clienteDAO.listarTodos();
    }

    // ==================== INSTRUMENTOS ====================

    public boolean registrarInstrumento(Instrumento instrumento) throws SQLException {
        if (instrumentoDAO.buscarPorCodigo(instrumento.getCodigo()) != null) {
            throw new IllegalArgumentException("Ya existe un instrumento con el código " + instrumento.getCodigo() + ".");
        }
        return instrumentoDAO.insertar(instrumento);
    }

    public boolean actualizarInstrumento(Instrumento instrumento) throws SQLException {
        if (instrumentoDAO.buscarPorCodigo(instrumento.getCodigo()) == null) {
            throw new IllegalArgumentException("No se encontró un instrumento con el código " + instrumento.getCodigo() + ".");
        }
        return instrumentoDAO.actualizar(instrumento);
    }

    public boolean eliminarInstrumento(String codigo) throws SQLException {
        Instrumento instrumento = instrumentoDAO.buscarPorCodigo(codigo);
        if (instrumento == null) {
            return false;
        }
        if (Instrumento.ESTADO_ARRENDADO.equals(instrumento.getEstado())) {
            throw new IllegalStateException("No se puede eliminar un instrumento que está actualmente arrendado.");
        }
        return instrumentoDAO.eliminar(codigo);
    }

    public Instrumento buscarInstrumentoPorCodigo(String codigo) throws SQLException {
        return instrumentoDAO.buscarPorCodigo(codigo);
    }

    public List<Instrumento> listarInstrumentos() throws SQLException {
        return instrumentoDAO.listarTodos();
    }

    // ==================== OPERACIONES DE ARRIENDO ====================

    public boolean arrendarInstrumento(String codigoInstrumento, String rutCliente) throws SQLException {
        Instrumento instrumento = instrumentoDAO.buscarPorCodigo(codigoInstrumento);
        if (instrumento == null) {
            throw new IllegalArgumentException("No existe el instrumento " + codigoInstrumento + ".");
        }
        if (!Instrumento.ESTADO_DISPONIBLE.equals(instrumento.getEstado())) {
            throw new IllegalStateException("El instrumento no está disponible (estado actual: " + instrumento.getEstado() + ").");
        }

        Cliente cliente = clienteDAO.buscarPorRut(rutCliente);
        if (cliente == null) {
            throw new IllegalArgumentException("No existe un cliente registrado con el RUT " + rutCliente + ".");
        }

        instrumento.setEstado(Instrumento.ESTADO_ARRENDADO);
        instrumento.setCliente(cliente);
        return instrumentoDAO.actualizar(instrumento);
    }

    public boolean devolverInstrumento(String codigoInstrumento) throws SQLException {
        Instrumento instrumento = instrumentoDAO.buscarPorCodigo(codigoInstrumento);
        if (instrumento == null) {
            throw new IllegalArgumentException("No existe el instrumento " + codigoInstrumento + ".");
        }
        if (!Instrumento.ESTADO_ARRENDADO.equals(instrumento.getEstado())) {
            throw new IllegalStateException("El instrumento no se encuentra arrendado.");
        }

        // Importante: cambiar el estado antes de dejar cliente en null
        instrumento.setEstado(Instrumento.ESTADO_DISPONIBLE);
        instrumento.setCliente(null);
        return instrumentoDAO.actualizar(instrumento);
    }

    public boolean cambiarMantencion(String codigoInstrumento, boolean enMantencion) throws SQLException {
        Instrumento instrumento = instrumentoDAO.buscarPorCodigo(codigoInstrumento);
        if (instrumento == null) {
            throw new IllegalArgumentException("No existe el instrumento " + codigoInstrumento + ".");
        }
        if (Instrumento.ESTADO_ARRENDADO.equals(instrumento.getEstado())) {
            throw new IllegalStateException("Devuelva el instrumento antes de cambiar su estado de mantención.");
        }

        instrumento.setEstado(enMantencion ? Instrumento.ESTADO_MANTENCION : Instrumento.ESTADO_DISPONIBLE);
        instrumento.setCliente(null);
        return instrumentoDAO.actualizar(instrumento);
    }

    public int contarArriendosActivos(String rutCliente) throws SQLException {
        if (rutCliente == null || rutCliente.trim().isEmpty()) {
            return 0;
        }
        String rutNormalizado = rutCliente.trim().toUpperCase();
        int contador = 0;
        for (Instrumento inst : instrumentoDAO.listarTodos()) {
            if (Instrumento.ESTADO_ARRENDADO.equals(inst.getEstado())
                    && inst.getCliente() != null
                    && rutNormalizado.equals(inst.getCliente().getRut())) {
                contador++;
            }
        }
        return contador;
    }

    public boolean aplicaDescuentoVolumen(String rutCliente) throws SQLException {
        return contarArriendosActivos(rutCliente) >= MINIMO_ARRIENDOS_DESCUENTO;
    }

    public double calcularTarifaFinalDiaria(Instrumento instrumento) throws SQLException {
        if (instrumento.getCliente() == null) {
            return instrumento.calcularTarifaDiaria(false);
        }
        boolean conDescuento = aplicaDescuentoVolumen(instrumento.getCliente().getRut());
        return instrumento.calcularTarifaDiaria(conDescuento);
    }
}