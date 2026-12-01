package com.example.arriendos_fusa.model;

public class InstrumentoTeclado extends Instrumento {

    private int cantidadTeclas;
    private boolean sensibilidadTacto;

    public InstrumentoTeclado(String codigo, String marca, String modelo, int anioFabricacion,
                              double tarifaBaseDiaria, int cantidadTeclas, boolean sensibilidadTacto) {
        super(codigo, marca, modelo, anioFabricacion, tarifaBaseDiaria);
        setCantidadTeclas(cantidadTeclas);
        this.sensibilidadTacto = sensibilidadTacto;
    }

    public InstrumentoTeclado(String codigo, String marca, String modelo, int anioFabricacion,
                              double tarifaBaseDiaria, String estado, Cliente cliente,
                              int cantidadTeclas, boolean sensibilidadTacto) {
        super(codigo, marca, modelo, anioFabricacion, tarifaBaseDiaria, estado, cliente);
        setCantidadTeclas(cantidadTeclas);
        this.sensibilidadTacto = sensibilidadTacto;
    }

    @Override
    public double calcularTarifaDiaria() {
        double tarifa = getTarifaBaseDiaria();
        if (sensibilidadTacto) {
            tarifa += getTarifaBaseDiaria() * 0.15;
        }
        if (cantidadTeclas >= 76) {
            tarifa += getTarifaBaseDiaria() * 0.10;
        }
        return tarifa;
    }

    @Override
    public double calcularDepositoGarantia() {
        return calcularTarifaDiaria() * 3;
    }

    @Override
    public String getTipo() {
        return "Teclado";
    }

    public int getCantidadTeclas() {
        return cantidadTeclas;
    }

    public void setCantidadTeclas(int cantidadTeclas) {
        if (cantidadTeclas < 25 || cantidadTeclas > 88) {
            throw new IllegalArgumentException("La cantidad de teclas debe estar entre 25 y 88.");
        }
        this.cantidadTeclas = cantidadTeclas;
    }

    public boolean isSensibilidadTacto() {
        return sensibilidadTacto;
    }
    public void setSensibilidadTacto(boolean sensibilidadTacto) {
        this.sensibilidadTacto = sensibilidadTacto;
    }
    }