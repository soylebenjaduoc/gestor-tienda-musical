package com.example.arriendos_fusa.model;

public class InstrumentoCuerda extends Instrumento {

    private int cantidadCuerdas;
    private boolean electroacustico;

    public InstrumentoCuerda(String codigo, String marca, String modelo, int anioFabricacion,
                             double tarifaBaseDiaria, int cantidadCuerdas, boolean electroacustico) {
        super(codigo, marca, modelo, anioFabricacion, tarifaBaseDiaria);
        setCantidadCuerdas(cantidadCuerdas);
        this.electroacustico = electroacustico;
    }

    public InstrumentoCuerda(String codigo, String marca, String modelo, int anioFabricacion,
                             double tarifaBaseDiaria, String estado, Cliente cliente,
                             int cantidadCuerdas, boolean electroacustico) {
        super(codigo, marca, modelo, anioFabricacion, tarifaBaseDiaria, estado, cliente);
        setCantidadCuerdas(cantidadCuerdas);
        this.electroacustico = electroacustico;
    }

    @Override
    public double calcularTarifaDiaria() {
        double tarifa = getTarifaBaseDiaria();
        if (electroacustico) {
            tarifa += getTarifaBaseDiaria() * 0.15;
        }
        if (cantidadCuerdas > 6) {
            tarifa += getTarifaBaseDiaria() * 0.05;
        }
        return tarifa;
    }

    @Override
    public double calcularDepositoGarantia() {
        return calcularTarifaDiaria() * 3;
    }

    @Override
    public String getTipo() {
        return "Cuerda";
    }

    public int getCantidadCuerdas() {
        return cantidadCuerdas;
    }

    public void setCantidadCuerdas(int cantidadCuerdas) {
        if (cantidadCuerdas < 4 || cantidadCuerdas > 12) {
            throw new IllegalArgumentException("La cantidad de cuerdas debe estar entre 4 y 12.");
        }
        this.cantidadCuerdas = cantidadCuerdas;
    }

    public boolean isElectroacustico() {
        return electroacustico;
    }

    public void setElectroacustico(boolean electroacustico) {
        this.electroacustico = electroacustico;
    }
}