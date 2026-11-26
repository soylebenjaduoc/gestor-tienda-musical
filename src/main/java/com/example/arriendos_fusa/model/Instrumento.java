package cl.acordesur.model;

import java.time.Year;

public abstract class Instrumento {

    // Atributos privados tipados (IE 1.1.1, IE 1.3.1)
    private final String codigo; // Inmutable una vez creado (C5)
    private String marca;
    private String modelo;
    private int anioFabricacion;
    private double tarifaBaseDiaria;
    private EstadoInstrumento estado;
    private Cliente cliente; // Colaboración entre objetos 1:N (C4)

    // Constructor para registro nuevo (estado inicia en DISPONIBLE según C6)
    public Instrumento(String codigo, String marca, String modelo, int anioFabricacion,
                       double tarifaBaseDiaria, Cliente cliente) {
        this(codigo, marca, modelo, anioFabricacion, tarifaBaseDiaria, EstadoInstrumento.DISPONIBLE, cliente);
    }

    // Constructor completo sobrecargado (útil al reconstruir objetos desde MySQL)
    public Instrumento(String codigo, String marca, String modelo, int anioFabricacion,
                       double tarifaBaseDiaria, EstadoInstrumento estado, Cliente cliente) {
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

    // Método abstracto polimórfico: cada subclase aplica su regla de cálculo (C2)
    public abstract double calcularTarifaDiaria();

    // Método abstracto para identificar el subtipo en la TableView (RF2)
    public abstract String getTipo();

    // Sobrecarga de método (IE 1.2.1): calcula tarifa aplicando o no el 10% de descuento (Regla R4)
    public double calcularTarifaDiaria(boolean aplicarDescuentoCantidad) {
        double tarifa = calcularTarifaDiaria();
        if (aplicarDescuentoCantidad) {
            return tarifa * 0.90;
        }
        return tarifa;
    }

    // Getters y Setters con validaciones descriptivas (C7, IE 1.5.1)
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

    public EstadoInstrumento getEstado() {
        return estado;
    }

    public void setEstado(EstadoInstrumento estado) {
        if (estado == null) {
            throw new IllegalArgumentException("Debe seleccionar un estado válido para el instrumento.");
        }
        this.estado = estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Todo instrumento debe estar asociado a un cliente.");
        }
        this.cliente = cliente;
    }
}