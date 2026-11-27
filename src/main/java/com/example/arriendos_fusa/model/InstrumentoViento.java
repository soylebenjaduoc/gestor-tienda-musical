package com.example.arriendos_fusa.model;

public class InstrumentoViento {
    package cl.duoc.arriendosfusa.model;

    public class InstrumentoViento extends Instrumento {

        public static final String MATERIAL_LATON = "Latón";
        public static final String MATERIAL_MADERA = "Madera";
        public static final String MATERIAL_PLATA = "Plata";

        public static final String AFINACION_DO = "Do";
        public static final String AFINACION_SI_BEMOL = "Si bemol";
        public static final String AFINACION_MI_BEMOL = "Mi bemol";

        private String material;
        private String afinacion;

        public InstrumentoViento(String codigo, String marca, String modelo, int anioFabricacion,
                                 double tarifaBaseDiaria, String material, String afinacion) {
            super(codigo, marca, modelo, anioFabricacion, tarifaBaseDiaria);
            setMaterial(material);
            setAfinacion(afinacion);
        }

        public InstrumentoViento(String codigo, String marca, String modelo, int anioFabricacion,
                                 double tarifaBaseDiaria, String estado, Cliente cliente,
                                 String material, String afinacion) {
            super(codigo, marca, modelo, anioFabricacion, tarifaBaseDiaria, estado, cliente);
            setMaterial(material);
            setAfinacion(afinacion);
        }

        @Override
        public double calcularTarifaDiaria() {
            double tarifa = getTarifaBaseDiaria();
            if (MATERIAL_PLATA.equals(material)) {
                return tarifa * 1.25;
            }
            if (MATERIAL_MADERA.equals(material)) {
                return tarifa * 1.15;
            }
            return tarifa;
        }

        @Override
        public double calcularDepositoGarantia() {
            return calcularTarifaDiaria() * 4;
        }

        @Override
        public String getTipo() {
            return "Viento";
        }

        public String getMaterial() {
            return material;
        }

        public void setMaterial(String material) {
            if (material == null || (!material.equals(MATERIAL_LATON)
                    && !material.equals(MATERIAL_MADERA)
                    && !material.equals(MATERIAL_PLATA))) {
                throw new IllegalArgumentException("El material debe ser Latón, Madera o Plata.");
            }
            this.material = material;
        }

        public String getAfinacion() {
            return afinacion;
        }

        public void setAfinacion(String afinacion) {
            if (afinacion == null || (!afinacion.equals(AFINACION_DO)
                    && !afinacion.equals(AFINACION_SI_BEMOL)
                    && !afinacion.equals(AFINACION_MI_BEMOL))) {
                throw new IllegalArgumentException("La afinación debe ser Do, Si bemol o Mi bemol.");
            }
            this.afinacion = afinacion;
        }
    }

}
