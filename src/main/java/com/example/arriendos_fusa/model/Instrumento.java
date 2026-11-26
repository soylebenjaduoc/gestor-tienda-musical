package com.example.arriendos_fusa.model;

import java.time.Year;

public abstract class Instrumento {

    // Constantes para la lista cerrada de estados (C6)
    public static final String ESTADO_DISPONIBLE = "Disponible";
    public static final String ESTADO_ARRENDADO = "Arrendado";
    public static final String ESTADO_MANTENCION = "En mantención";

    // Atributos privados tipados (IE 1.1.1, IE 1.3.1)
    private final String codigo; // No editable una vez registrado (C5)
    private String marca;
    private String modelo;
    private int anioFabricacion;
    private double tarifaBaseDiaria;
    private String estado;
    private Cliente cliente; // Colaboración 1:N (C4)

    // Constructor para registro nuevo (parte en "Disponible" según C6)
    public Instrumento(String codigo, String marca, String modelo, int anioFabricacion,
                       double tarifaBaseDiaria, Cliente cliente) {
        this(codigo, marca, modelo, anioFabricacion, tarifaBaseDiaria, ESTADO_DISPONIBLE, cliente);
    }

    // Constructor completo sobrecargado (para cargar registros desde MySQL)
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

    // Métodos abstractos (C1, C2)
    public abstract double calcularTarifaDiaria();
    public abstract String getTipo();

    // Método sobrecargado para aplicar el descuento del 10% (IE 1.2.1 y Regla R4)
    public double calcularTarifaDiaria(boolean aplicarDescuento) {
        double tarifa = calcularTarifaDiaria();
        if (aplicarDescuento) {
            return tarifa * 0.90;
        }
        return tarifa;
    }

    // Getters y Setters con validaciones (C7, IE 1.5.1)
    public String getCodigo() {
        return codigo;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        if (marca == null || marca.trim().isEmpty()) {
            throw new IllegalArgumentException("La marca es obligatoria.");
        }
        this.marca = marca.trim();
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        if (modelo == null || modelo.trim().isEmpty()) {
            throw new IllegalArgumentException("El modelo es obligatorio.");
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
        if (cliente == null) {
            throw new IllegalArgumentException("Debe asociar un cliente al instrumento.");
        }
        this.cliente = cliente;
    }
}