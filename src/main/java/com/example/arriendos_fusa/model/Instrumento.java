package com.example.arriendos_fusa.model;

import java.time.Year;

public abstract class Instrumento implements Asegurable {

    public static final String ESTADO_DISPONIBLE = "Disponible";
    public static final String ESTADO_ARRENDADO = "Arrendado";
    public static final String ESTADO_MANTENCION = "En mantención";

    private final String codigo;
    private String marca;
    private String modelo;
    private int anioFabricacion;
    private double tarifaBaseDiaria;
    private String estado;
    private Cliente cliente;

    public Instrumento(String codigo, String marca, String modelo, int anioFabricacion, double tarifaBaseDiaria) {
        this(codigo, marca, modelo, anioFabricacion, tarifaBaseDiaria, ESTADO_DISPONIBLE, null);
    }

    public Instrumento(String codigo, String marca, String modelo, int anioFabricacion,
                       double tarifaBaseDiaria, String estado, Cliente cliente) {
        if (codigo == null || !codigo.trim().matches("^INS-\\d{4}$")) {
            throw new IllegalArgumentException("El código debe tener el formato INS-0000 (ej: INS-1024).");
        }
        this.codigo = codigo.trim().toUpperCase();
        setMarca(marca);
        setModelo(modelo);
        setAnioFabricacion(anioFabricacion);
        setTarifaBaseDiaria(tarifaBaseDiaria);
        setEstado(estado);
        setCliente(cliente);
    }

    public abstract double calcularTarifaDiaria();
    public abstract String getTipo();

    public double calcularTarifaDiaria(boolean aplicarDescuentoVolumen) {
        double tarifa = calcularTarifaDiaria();
        if (aplicarDescuentoVolumen) {
            return tarifa * 0.90;
        }
        return tarifa;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        if (marca == null || marca.trim().isEmpty()) {
            throw new IllegalArgumentException("La marca del instrumento es obligatoria.");
        }
        this.marca = marca.trim();
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        if (modelo == null || modelo.trim().isEmpty()) {
            throw new IllegalArgumentException("El modelo del instrumento es obligatorio.");
        }
        this.modelo = modelo.trim();
    }

    public int getAnioFabricacion() {
        return anioFabricacion;
    }

    public void setAnioFabricacion(int anioFabricacion) {
        int anioActual = Year.now().getValue();
        if (anioFabricacion < 1970 || anioFabricacion > anioActual) {
            throw new IllegalArgumentException("El año de fabricación debe estar entre 1970 y " + anioActual + ".");
        }
        this.anioFabricacion = anioFabricacion;
    }

    public double getTarifaBaseDiaria() {
        return tarifaBaseDiaria;
    }

    public void setTarifaBaseDiaria(double tarifaBaseDiaria) {
        if (tarifaBaseDiaria <= 0) {
            throw new IllegalArgumentException("La tarifa base diaria debe ser mayor a $0.");
        }
        this.tarifaBaseDiaria = tarifaBaseDiaria;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado == null || (!estado.equals(ESTADO_DISPONIBLE)
                && !estado.equals(ESTADO_ARRENDADO)
                && !estado.equals(ESTADO_MANTENCION))) {
            throw new IllegalArgumentException("El estado debe ser Disponible, Arrendado o En mantención.");
        }
        this.estado = estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (ESTADO_ARRENDADO.equals(this.estado) && cliente == null) {
            throw new IllegalArgumentException("Un instrumento arrendado debe tener un cliente asignado.");
        }
        this.cliente = cliente;
    }
}