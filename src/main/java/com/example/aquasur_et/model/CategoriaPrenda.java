package com.example.aquasur_et.model;

public enum CategoriaPrenda {
    CAMISA("Camisa", 2500),
    PANTALON("Pantalón", 3000),
    CHAQUETA("Chaqueta", 5000),
    ABRIGO("Abrigo", 7000);

    private final String etiqueta;
    private final int tarifaUnitaria;

    CategoriaPrenda(String etiqueta, int tarifaUnitaria) {
        this.etiqueta = etiqueta;
        this.tarifaUnitaria = tarifaUnitaria;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public int getTarifaUnitaria() {
        return tarifaUnitaria;
    }

    @Override
    public String toString() {
        return etiqueta + " ($" + tarifaUnitaria + ")";
    }
}
