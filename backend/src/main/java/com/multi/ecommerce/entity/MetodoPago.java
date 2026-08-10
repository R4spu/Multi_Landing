package com.multi.ecommerce.entity;

public enum MetodoPago {
    Pago_Directo("Pago Directo"),
    Contraentrega("Contraentrega");

    private final String dbValue;

    MetodoPago(String dbValue) {
        this.dbValue = dbValue;
    }

    public String getDbValue() {
        return dbValue;
    }

    public static MetodoPago fromDbValue(String value) {
        for (MetodoPago m : values()) {
            if (m.dbValue.equals(value)) {
                return m;
            }
        }
        throw new IllegalArgumentException("Metodo de pago invalido: " + value);
    }
}
